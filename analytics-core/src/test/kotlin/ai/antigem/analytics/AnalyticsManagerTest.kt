package ai.antigem.analytics

import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.*
import org.junit.Assert.*
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AnalyticsManagerTest {
    private class Device : AnalyticsStore, AnalyticsClient {
        var saved = AnalyticsRecord()
        var reads = 0
        var sends = 0
        var declines = 0
        var forgets = 0
        var result = 204
        var time = 100L * AnalyticsManager.DAY_MS
        var failWrite = false
        var available = true
        var onSend: () -> Unit = {}
        override fun read() = saved
        override fun write(record: AnalyticsRecord) {
            check(!failWrite)
            saved = record
        }
        override fun identity(create: Boolean): String? {
            reads++
            return if (available) "d".repeat(64) else null
        }
        override fun checkIn(id: String): Int {
            sends++
            onSend()
            return result
        }
        override fun decline() {
            check(saved.consent == Consent.OFF)
            declines++
            error("Ambiguous failure")
        }
        override fun forget(id: String): Int {
            forgets++
            return result
        }
        fun start(scope: CoroutineScope) = AnalyticsManager(scope, this, this, "3.0.0-beta.8") { time }
    }

    @Test fun previewPersistsChoicesWithoutAnIdentifierOrCheckIn() = runTest {
        for (agree in listOf(false, true)) {
            val d = Device()
            fun preview() = AnalyticsManager(backgroundScope, d, null, "3.0.0-beta.8") { d.time }
            val app = preview()
            app.foreground(true)
            app.choose(agree, initial = true)
            runCurrent()
            val restarted = preview()
            restarted.foreground(true)
            runCurrent()
            assertTrue(restarted.localOnly)
            assertEquals(if (agree) Consent.ENABLED else Consent.OFF, restarted.state.value.record.consent)
            restarted.choose(true)
            runCurrent()
            assertNull(d.saved.lastDay)
            restarted.forget()
            runCurrent()
            assertEquals(Consent.DELETED, d.saved.consent)
            assertEquals(0, d.reads + d.sends + d.declines + d.forgets)
        }
    }

    @Test fun declineIsDurableBeforeOneAttemptAndNeverTouchesIdentity() = runTest {
        val d = Device()
        val app = d.start(backgroundScope)
        app.foreground(true)
        app.choose(false, initial = true)
        app.choose(false, initial = true)
        runCurrent()
        val next = d.start(backgroundScope)
        next.foreground(true)
        next.choose(false, initial = true)
        runCurrent()
        assertEquals(1, d.declines)
        assertEquals(0, d.reads)
        assertEquals(0, d.sends)
    }

    @Test fun unansweredPromptStaysUndecidedAcrossRestart() = runTest {
        val d = Device()
        val app = d.start(backgroundScope)
        app.foreground(true)
        runCurrent()
        app.foreground(false)
        val next = d.start(backgroundScope)
        next.foreground(true)
        runCurrent()
        assertFalse(next.state.value.loading)
        assertEquals(Consent.UNDECIDED, next.state.value.record.consent)
        assertEquals(0, d.declines + d.reads + d.sends)
    }

    @Test fun failedConsentNeverSends() = runTest {
        val d = Device()
        val app = d.start(backgroundScope)
        d.failWrite = true
        app.choose(true, initial = true)
        app.foreground(true)
        runCurrent()
        assertTrue(app.state.value.saveFailed)
        assertEquals(0, d.declines + d.reads)
    }

    @Test fun deduplicateAcrossRestartAndNeverBackfill() = runTest {
        val d = Device()
        val app = d.start(backgroundScope)
        app.choose(true, initial = true)
        runCurrent()
        assertEquals(0, d.sends)
        repeat(5) { app.foreground(true) }
        runCurrent()
        app.choose(false)
        app.choose(true)
        runCurrent()
        val next = d.start(backgroundScope)
        next.foreground(true)
        runCurrent()
        assertEquals(1, d.sends)
        next.foreground(false)
        d.time += 8 * AnalyticsManager.DAY_MS
        runCurrent()
        assertEquals(1, d.sends)
        next.foreground(true)
        runCurrent()
        assertEquals(2, d.sends)
        assertEquals(0, d.declines)
    }

    @Test fun offlineAndBadRequestsRespectBackoff() = runTest {
        val d = Device()
        d.result = 503
        val app = d.start(backgroundScope)
        app.foreground(true)
        app.choose(true)
        runCurrent()
        app.foreground(true)
        runCurrent()
        assertEquals(1, d.sends)
        d.time += AnalyticsManager.DAY_MS
        d.result = 400
        app.foreground(true)
        runCurrent()
        d.time += AnalyticsManager.DAY_MS
        app.foreground(true)
        runCurrent()
        assertEquals(2, d.sends)
    }

    @Test fun missingIdentifierAndPendingDeletionFailClosed() = runTest {
        val d = Device()
        d.available = false
        val app = d.start(backgroundScope)
        app.foreground(true)
        app.choose(true)
        runCurrent()
        assertEquals(0, d.sends)
        d.available = true
        d.result = 503
        app.forget()
        runCurrent()
        assertEquals(Consent.DELETE_PENDING, d.saved.consent)
        val next = d.start(backgroundScope)
        next.foreground(true)
        next.choose(true)
        runCurrent()
        assertEquals(0, d.sends)
        d.result = 204
        next.forget()
        runCurrent()
        assertEquals(Consent.DELETED, d.saved.consent)
        assertEquals(2, d.forgets)
        next.choose(true)
        runCurrent()
        assertEquals(1, d.sends)
    }

    @Test fun noDeleteCredentialDoesNotPretendToHaveErasedOrCreateOne() = runTest {
        val d = Device()
        d.available = false
        val app = d.start(backgroundScope)
        app.forget()
        runCurrent()
        assertEquals(0, d.forgets)
        assertTrue(app.state.value.missingIdentity)
        assertEquals(Consent.OFF, d.saved.consent)
        d.available = true
        app.choose(true)
        runCurrent()
        assertEquals(Consent.ENABLED, d.saved.consent)
        assertFalse(app.state.value.missingIdentity)
    }

    @Test fun rateLimitedDeletionRequiresExplicitRetryAndFreshConsent() = runTest {
        val d = Device()
        val app = d.start(backgroundScope)
        app.foreground(true)
        app.choose(true)
        runCurrent()
        d.result = 429
        app.forget()
        runCurrent()
        app.forget()
        runCurrent()
        assertEquals(1, d.forgets)
        d.time += AnalyticsManager.DAY_MS
        d.result = 204
        app.foreground(true)
        runCurrent()
        assertEquals(1, d.sends)
        assertEquals(1, d.forgets)
        app.forget()
        runCurrent()
        assertEquals(2, d.forgets)
        assertEquals(Consent.DELETED, d.saved.consent)
        app.foreground(true)
        runCurrent()
        assertEquals(1, d.sends)
        assertEquals(0, d.declines)
    }

    @Test fun deletionWaitsForActiveNetworkCall() = runBlocking {
        val d = Device()
        val started = CountDownLatch(1)
        val release = CountDownLatch(1)
        d.onSend = { started.countDown(); release.await(5, TimeUnit.SECONDS) }
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val app = d.start(scope)
            app.foreground(true)
            app.choose(true)
            assertTrue(started.await(5, TimeUnit.SECONDS))
            app.forget()
            withTimeout(5000) { app.state.first { it.deleting } }
            assertEquals(0, d.forgets)
            release.countDown()
            withTimeout(5000) { app.state.first { it.record.consent == Consent.DELETED } }
            assertEquals(1, d.forgets)
        } finally {
            release.countDown()
            scope.cancel()
        }
    }
}
