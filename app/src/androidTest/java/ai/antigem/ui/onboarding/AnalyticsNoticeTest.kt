package ai.antigem.ui.onboarding

import ai.antigem.analytics.AnalyticsManager
import ai.antigem.analytics.AnalyticsRecord
import ai.antigem.analytics.AnalyticsStore
import ai.antigem.analytics.Consent
import ai.antigem.i18n.L
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.espresso.Espresso.pressBack
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class AnalyticsNoticeTest {
    @get:Rule val compose = createComposeRule()

    @Test fun backKeepsBothOptionsAvailableBeforeAgreeing() = chooseAfterBack(true)
    @Test fun backKeepsBothOptionsAvailableBeforeDeclining() = chooseAfterBack(false)

    private fun chooseAfterBack(agree: Boolean) {
        val writes = mutableListOf<Consent>()
        val store = object : AnalyticsStore {
            override fun read() = AnalyticsRecord()
            override fun write(record: AnalyticsRecord) { writes += record.consent }
            override fun identity(create: Boolean): String? = error("Preview cannot read identity")
        }
        compose.setContent {
            val scope = rememberCoroutineScope()
            val manager = remember { AnalyticsManager(scope, store, client = null, version = "preview") }
            val state by manager.state.collectAsState()
            if (!state.loading && state.record.consent == Consent.UNDECIDED) {
                MaterialTheme { AnalyticsNotice(manager) }
            }
        }

        val t = L.analytics
        compose.onNodeWithText(t.prompt).assertExists()
        pressBack()
        compose.onNodeWithText(t.agree).assertExists()
        compose.onNodeWithText(t.noThanks).assertExists()
        compose.runOnIdle { assertEquals(emptyList<Consent>(), writes) }
        compose.onNodeWithText(if (agree) t.agree else t.noThanks).performClick()
        compose.onNodeWithText(t.prompt).assertDoesNotExist()
        compose.runOnIdle { assertEquals(listOf(if (agree) Consent.ENABLED else Consent.OFF), writes) }
    }
}
