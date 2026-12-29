package ai.antigem.data.analytics

import ai.antigem.BuildConfig
import ai.antigem.analytics.AnalyticsManager
import ai.antigem.analytics.AnalyticsRecord
import ai.antigem.analytics.AnalyticsStore
import ai.antigem.analytics.Consent
import ai.antigem.analytics.WorkerClient
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import android.util.AtomicFile
import java.io.File
import java.security.MessageDigest
import java.security.SecureRandom
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.json.JSONObject

internal enum class AnalyticsMode {
    HIDDEN, PREVIEW, LIVE;

    companion object {
        // SHA-256 of the DER signing certificate in official v2.0.9 and v3.0.0-beta.7 APKs.
        // Never derive this pin from the keystore supplied by the person building the APK.
        private const val OFFICIAL_SIGNER = "ccf2c681063ba941641519e4eac7f024e92880ccd06eed5070daa9717380f315"

        fun resolve(alpha: Boolean, debug: Boolean, packageName: String, signer: () -> String?): AnalyticsMode {
            if (alpha) return HIDDEN
            if (debug) return PREVIEW
            if (packageName != "ai.antigem") return HIDDEN
            return if (runCatching(signer).getOrNull() == OFFICIAL_SIGNER) LIVE else HIDDEN
        }
    }
}

/** The displaying app owns consent, irrespective of agent, profile and connection mode. */
internal object AndroidAnalytics {
    const val ORIGIN = "https://antigem-analytics.xantosh121.workers.dev"
    const val SOURCE = "https://github.com/antigem/analytics/blob/main/docs/protocol.md"
    private var cachedMode: AnalyticsMode? = null

    fun available(context: Context) = mode(context) != AnalyticsMode.HIDDEN

    @Synchronized
    private fun mode(context: Context): AnalyticsMode {
        cachedMode?.let { return it }
        val app = context.applicationContext
        return AnalyticsMode.resolve(BuildConfig.IS_ALPHA, BuildConfig.DEBUG, app.packageName) {
            // Only the current signer counts. Reject missing metadata and multiple signers.
            val signers = if (Build.VERSION.SDK_INT >= 28) {
                app.packageManager.getPackageInfo(app.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
                    .signingInfo?.apkContentsSigners
            } else {
                @Suppress("DEPRECATION")
                app.packageManager.getPackageInfo(app.packageName, PackageManager.GET_SIGNATURES).signatures
            }
            signers?.singleOrNull()?.let {
                MessageDigest.getInstance("SHA-256").digest(it.toByteArray()).toHexString()
            }
        }.also { cachedMode = it }
    }

    private var instance: AnalyticsManager? = null

    @Synchronized
    fun get(context: Context): AnalyticsManager? {
        instance?.let { return it }
        val client = when (mode(context)) {
            AnalyticsMode.HIDDEN -> return null
            AnalyticsMode.PREVIEW -> null
            AnalyticsMode.LIVE -> WorkerClient(ORIGIN, BuildConfig.VERSION_NAME, "android")
        }
        return AnalyticsManager(
            CoroutineScope(SupervisorJob() + Dispatchers.IO),
            InstallationStore(context.applicationContext, preview = client == null),
            client,
            BuildConfig.VERSION_NAME
        ).also { instance = it }
    }
}

private class InstallationStore(private val app: Context, private val preview: Boolean) : AnalyticsStore {
    private val consent by lazy {
        val name = if (preview) "analytics-preview-v1.json" else "analytics-v1.json"
        AtomicFile(File(app.noBackupFilesDir, name))
    }

    override fun read(): AnalyticsRecord {
        if (!consent.baseFile.exists()) return AnalyticsRecord()
        val json = JSONObject(consent.readFully().decodeToString())
        return AnalyticsRecord(
            Consent.valueOf(json.getString("choice")),
            json.optLong("day", -1).takeIf { it >= 0 && it <= Long.MAX_VALUE / AnalyticsManager.DAY_MS },
            json.optLong("retryAfter"),
            if (json.has("rejected")) json.getString("rejected") else null
        )
    }

    override fun write(record: AnalyticsRecord) {
        val data = JSONObject().put("choice", record.consent.name).put("day", record.lastDay)
            .put("retryAfter", record.retryAfter).put("rejected", record.rejectedVersion)
        try {
            consent.replace(data.toString())
        } catch (failure: Exception) {
            // AtomicFile can restore the old opt-in after a failed opt-out. Discard an uncertain
            // grant so a restart defaults to off. Keep the separate Android 7 deletion token.
            consent.delete()
            throw failure
        }
    }

    override fun identity(create: Boolean): String? {
        if (preview) return null
        // Keep Android 7's random identity even if this installation later upgrades its OS.
        val legacy = AtomicFile(File(app.noBackupFilesDir, "analytics-install-v1"))
        if (legacy.baseFile.exists()) return legacy.readFully().decodeToString()
        if (Build.VERSION.SDK_INT < 26) {
            if (!create) return null
            return ByteArray(32).also { SecureRandom().nextBytes(it) }.toHexString().also { legacy.replace(it) }
        }
        val scoped = Settings.Secure.getString(app.contentResolver, Settings.Secure.ANDROID_ID)
            ?.lowercase()?.takeIf { it.matches(Regex("[0-9a-f]{1,16}")) && it.any { c -> c != '0' } }
            ?: return null
        val input = "antigem.analytics.v1\u0000${app.packageName}\u0000$scoped"
        return MessageDigest.getInstance("SHA-256").digest(input.encodeToByteArray()).toHexString()
    }

    private fun AtomicFile.replace(value: String) {
        val stream = startWrite()
        try {
            stream.write(value.encodeToByteArray())
            finishWrite(stream)
        } catch (e: Exception) {
            failWrite(stream)
            throw e
        }
        check(readFully().decodeToString() == value)
    }
}
