package ai.antigem.ui.settings

import ai.antigem.analytics.Consent
import ai.antigem.data.analytics.AndroidAnalytics
import ai.antigem.i18n.L
import ai.antigem.ui.settings.components.*
import ai.antigem.ui.settings.connections.ConnectionCard
import ai.antigem.ui.settings.connections.ConnectionColumn
import ai.antigem.ui.settings.search.SearchableSetting
import ai.antigem.ui.settings.search.searchableSetting
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate

@Composable
internal fun PrivacyAnalyticsPage() {
    val context = LocalContext.current
    val manager = remember { AndroidAnalytics.get(context) } ?: return
    val state by manager.state.collectAsState()
    val consent = state.record.consent
    val pending = consent == Consent.DELETE_PENDING
    val t = L.analytics
    var confirmDelete by remember { mutableStateOf(false) }
    var confirmShare by remember { mutableStateOf(false) }
    val scheme = MaterialTheme.colorScheme
    fun open(url: String) {
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
            .onFailure { Toast.makeText(context, t.openError, Toast.LENGTH_SHORT).show() }
    }
    ConnectionColumn {
        SettingsCardRow {
            SearchableSetting(SettingsSection.ANALYTICS, L.analytics.share, hint = L.analytics.hint,
                keywords = "analytics telemetry opt in out consent tracking privacy stop statistics") {
                SettingsSwitch(t.share, consent == Consent.ENABLED, { on ->
                    if (on) confirmShare = true else manager.choose(false)
                }, enabled = !state.loading && !pending && !state.deleting,
                    hint = if (manager.localOnly) t.preview else t.shareHint)
            }
            SettingsRule()
            SettingsDetailRow(t.last, state.record.lastDay?.let { LocalDate.ofEpochDay(it).toString() } ?: L.common.never,
                Modifier.searchableSetting(SettingsSection.ANALYTICS, L.analytics.last).padding(16.dp))
            if (state.saveFailed) Text(t.failure, Modifier.padding(16.dp), color = scheme.error)
        }
        ConnectionCard {
            Text(t.data, Modifier.searchableSetting(SettingsSection.ANALYTICS, L.analytics.data,
                keywords = "id country IP version retention sponsor"), fontWeight = FontWeight.SemiBold)
            for (line in listOf(t.purpose, t.checkIn, t.excluded, t.retention)) {
                Text(line, fontSize = 14.sp, lineHeight = 20.sp, color = scheme.onSurfaceVariant)
            }
        }
        ConnectionCard {
            TextButton(onClick = { confirmDelete = true }, enabled = !state.loading && !state.deleting,
                modifier = Modifier.searchableSetting(SettingsSection.ANALYTICS, L.analytics.erase,
                    keywords = "forget erase remove record history retry"),
                colors = ButtonDefaults.textButtonColors(contentColor = scheme.error)) {
                Text(t.erase)
            }
            when {
                state.deleting -> Text(t.deleting)
                state.missingIdentity -> Text(t.missing, color = scheme.error)
                pending -> Text(t.pending, color = scheme.error)
                consent == Consent.DELETED -> Text(if (manager.localOnly) t.previewDeleted else t.deleted)
            }
        }
        Column {
            SearchableSetting(SettingsSection.ANALYTICS, L.analytics.dashboard, keywords = "audience reports") {
                SettingsRow(SettingsRowItem(Icons.Outlined.BarChart, scheme.onSurface, t.dashboard) {
                    if (manager.localOnly) Toast.makeText(context, t.previewDashboard, Toast.LENGTH_SHORT).show()
                    else open(AndroidAnalytics.ORIGIN)
                }, 0, 2, settingsCardColor())
            }
            SearchableSetting(SettingsSection.ANALYTICS, L.analytics.source, keywords = "GitHub protocol") {
                SettingsRow(SettingsRowItem(Icons.Outlined.Code, scheme.onSurface, t.source) {
                    open(AndroidAnalytics.SOURCE)
                }, 1, 2, settingsCardColor())
            }
        }
    }
    if (confirmShare) AlertDialog(
        onDismissRequest = { confirmShare = false },
        title = { Text(t.share) },
        text = { SettingsDialogText(if (manager.localOnly) t.preview else listOf(t.purpose, t.checkIn, t.excluded).joinToString("\n\n")) },
        confirmButton = { TextButton(onClick = {
            confirmShare = false
            manager.choose(true)
        }) { Text(t.agree) } },
        dismissButton = { TextButton(onClick = { confirmShare = false }) { Text(L.common.cancel) } }
    )
    if (confirmDelete) AlertDialog(
        onDismissRequest = { confirmDelete = false },
        title = { Text(t.erase) },
        text = { SettingsDialogText(if (manager.localOnly) t.previewConfirm else t.confirm) },
        confirmButton = { TextButton(onClick = {
            confirmDelete = false
            manager.forget()
        }) { Text(if (pending) t.retry else L.common.delete, color = scheme.error) } },
        dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text(L.common.cancel) } }
    )
}
