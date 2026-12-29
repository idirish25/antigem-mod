package ai.antigem.ui.onboarding

import ai.antigem.analytics.AnalyticsManager
import ai.antigem.data.analytics.AndroidAnalytics
import ai.antigem.i18n.L
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

/** The same disclosure for a fresh install and the one-time upgrade notice. */
@Composable
internal fun AnalyticsStep(manager: AnalyticsManager) {
    val state by manager.state.collectAsState()
    val t = L.analytics
    val context = LocalContext.current
    SetupPage(Icons.Outlined.Shield, t.prompt, t.purpose, bottom = {
        Text(if (manager.localOnly) t.preview else t.decline, fontSize = 14.sp, lineHeight = 20.sp,
            color = MaterialTheme.colorScheme.onSurface)
        SetupPrimaryButton(t.agree, { manager.choose(true, initial = true) }, enabled = !state.loading)
        SetupTextButton(t.noThanks, { manager.choose(false, initial = true) })
    }) {
        SetupCard {
            SetupSectionTitle(t.data)
            Spacer(Modifier.height(6.dp))
            Text(t.checkIn, fontSize = 14.sp, lineHeight = 20.sp)
            Spacer(Modifier.height(10.dp))
            Text(t.excluded, fontSize = 14.sp, lineHeight = 20.sp)
        }
        Spacer(Modifier.height(16.dp))
        Text(t.choice, fontSize = 14.sp, lineHeight = 20.sp)
        TextButton(onClick = {
            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(AndroidAnalytics.SOURCE))) }
                .onFailure { Toast.makeText(context, t.openError, Toast.LENGTH_SHORT).show() }
        }) { Text(t.source) }
    }
}

@Composable
internal fun AnalyticsNotice(manager: AnalyticsManager) {
    // The startup queue advances when either button changes the consent state.
    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = false,
            dismissOnClickOutside = false
        )
    ) {
        Surface(Modifier.fillMaxSize()) { AnalyticsStep(manager) }
    }
}
