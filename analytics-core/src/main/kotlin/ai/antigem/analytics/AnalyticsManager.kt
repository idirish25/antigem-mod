package ai.antigem.analytics

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class Consent { UNDECIDED, ENABLED, OFF, DELETE_PENDING, DELETED }

data class AnalyticsRecord(
    val consent: Consent = Consent.UNDECIDED,
    val lastDay: Long? = null,
    val retryAfter: Long = 0,
    val rejectedVersion: String? = null
)

interface AnalyticsStore {
    fun read(): AnalyticsRecord
    fun write(record: AnalyticsRecord)
    /** Only called after opt-in or an explicit deletion request. Never part of the consent file. */
    fun identity(create: Boolean): String?
}

data class AnalyticsState(
    val record: AnalyticsRecord = AnalyticsRecord(),
    val loading: Boolean = true,
    val deleting: Boolean = false,
    val missingIdentity: Boolean = false,
    val saveFailed: Boolean = false
)

/**
 * One instance per installation process. The supplied worker scope must support blocking IO.
 * The mailbox owns all writes. Network calls run separately so stop can be persisted immediately.
 * There are no timers or persistent jobs. Only an active client or an explicit choice initiates work.
 */
class AnalyticsManager(
    private val scope: CoroutineScope,
    private val store: AnalyticsStore,
    private val client: AnalyticsClient?,
    private val version: String,
    private val now: () -> Long = System::currentTimeMillis
) {
    /** Local previews persist the choice without a transport, device identity or synthetic check-in. */
    val localOnly: Boolean get() = client == null
    private val events = Channel<suspend () -> Unit>(Channel.UNLIMITED)
    private val current = MutableStateFlow(AnalyticsState())
    val state = current.asStateFlow()
    private val record get() = current.value.record
    private var check: Job? = null
    private var generation = 0L
    @Volatile private var visible = false

    init {
        scope.launch {
            current.value = try {
                AnalyticsState(store.read(), loading = false)
            } catch (_: Exception) {
                AnalyticsState(AnalyticsRecord(Consent.OFF), loading = false, saveFailed = true)
            }
            for (event in events) event()
        }
    }

    fun foreground(active: Boolean) {
        visible = active
        if (active) submit { reportIfDue() }
    }

    /** Only the initial two-button prompt can increment the decline counter. */
    fun choose(agree: Boolean, initial: Boolean = false) = submit {
        if (current.value.deleting || record.consent == Consent.DELETE_PENDING) return@submit
        if (initial && record.consent != Consent.UNDECIDED) return@submit
        val consent = if (agree) Consent.ENABLED else Consent.OFF
        if (!save(record.copy(consent = consent))) return@submit
        if (agree) {
            reportIfDue()
        } else {
            stop()
            val transport = client ?: return@submit
            if (initial && visible) scope.launch {
                if (visible) try {
                    transport.decline()
                } catch (_: Exception) {
                    // The local decision is final even when the one attempt fails.
                }
            }
        }
    }

    fun forget() = submit {
        if (current.value.deleting) return@submit
        val transport = client ?: run {
            save(AnalyticsRecord(Consent.DELETED))
            return@submit
        }
        if (record.consent == Consent.DELETE_PENDING && now() < record.retryAfter) return@submit
        if (!save(record.copy(consent = Consent.DELETE_PENDING, retryAfter = 0))) return@submit
        current.value = current.value.copy(deleting = true)
        // A late check-in must not recreate a deleted record. Wait for blocking IO to return.
        stop()
        val id = runCatching { store.identity(create = false) }.getOrNull()
        val result = id?.let { runCatching { transport.forget(it) }.getOrDefault(0) }
        val next = when (result) {
            // Android 7 may have no token. Do not claim deletion or lock the user out of opting in.
            null -> record.copy(consent = Consent.OFF)
            204 -> AnalyticsRecord(Consent.DELETED)
            429 -> record.copy(retryAfter = now() + 60_000L)
            else -> record
        }
        save(next)
        current.value = current.value.copy(deleting = false, missingIdentity = id == null)
    }

    private suspend fun stop() {
        generation++
        check?.cancelAndJoin()
        check = null
    }

    private fun reportIfDue() {
        val transport = client ?: return
        val time = now()
        val day = time / DAY_MS
        if (!visible || check != null || record.consent != Consent.ENABLED ||
            record.lastDay == day || record.retryAfter > time || record.rejectedVersion == version) return
        val attempt = ++generation
        check = scope.launch {
            val status = runCatching {
                val id = store.identity(create = true)
                if (visible && isActive && id != null) transport.checkIn(id) else null
            }.getOrDefault(0)
            submit {
                if (attempt != generation) return@submit
                check = null
                if (record.consent != Consent.ENABLED) return@submit
                when (status) {
                    null -> Unit
                    204 -> save(record.copy(lastDay = day, retryAfter = 0, rejectedVersion = null))
                    400 -> save(record.copy(rejectedVersion = version))
                    else -> save(record.copy(retryAfter = now() + 15 * 60_000L))
                }
            }
        }
    }

    private suspend fun save(next: AnalyticsRecord): Boolean {
        return try {
            store.write(next)
            current.value = current.value.copy(record = next, saveFailed = false, missingIdentity = false)
            true
        } catch (_: Exception) {
            // Never start or keep sending on an uncertain write.
            current.value = current.value.copy(record = record.copy(consent = Consent.OFF), saveFailed = true)
            stop()
            false
        }
    }

    private fun submit(event: suspend () -> Unit) { events.trySend(event) }

    companion object {
        const val DAY_MS = 86_400_000L
    }
}
