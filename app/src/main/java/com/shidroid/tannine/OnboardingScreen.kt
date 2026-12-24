package com.shidroid.tannine

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect

/** Opens the system settings page where the user grants the permission for [this] method. */
fun DetectionMethod.settingsIntent(context: Context): Intent = when (this) {
    DetectionMethod.ACCESSIBILITY -> Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
    else -> Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
}

/**
 * First-launch guide. Step 1: pick a detection method. Step 2: grant its permission
 * in system settings. The user comes back here, and continues only when the permission is on.
 */
@Composable
fun OnboardingScreen(
    initialMethod: DetectionMethod,
    onDone: (DetectionMethod) -> Unit,
    onLater: () -> Unit,
) {
    val context = LocalContext.current
    val prefs = remember { Prefs(context) }
    var method by remember {
        mutableStateOf(if (initialMethod == DetectionMethod.NONE) null else initialMethod)
    }
    var granted by remember { mutableStateOf(method?.isReady(context) == true) }

    fun check() {
        granted = method?.isReady(context) == true
    }

    val settingsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { check() }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { check() }

    fun openSettings(m: DetectionMethod) {
        prefs.detectionMethod = m
        granted = m.isReady(context)
        if (!granted) {
            runCatching { settingsLauncher.launch(m.settingsIntent(context)) }
        }
    }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        Column(
            Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                stringResource(R.string.app_name),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            val current = method
            if (current == null) {
                Text(
                    stringResource(R.string.onboarding_step_method),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(stringResource(R.string.onboarding_title), style = MaterialTheme.typography.headlineSmall)
                Text(
                    stringResource(R.string.onboarding_intro),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                MethodCard(
                    title = stringResource(R.string.method_usage_title),
                    body = stringResource(R.string.method_usage_body),
                    onChoose = {
                        method = DetectionMethod.USAGE_ACCESS
                        openSettings(DetectionMethod.USAGE_ACCESS)
                    }
                )
                MethodCard(
                    title = stringResource(R.string.method_accessibility_title),
                    body = stringResource(R.string.method_accessibility_body),
                    onChoose = {
                        method = DetectionMethod.ACCESSIBILITY
                        openSettings(DetectionMethod.ACCESSIBILITY)
                    }
                )
                TextButton(onLater, Modifier.align(Alignment.CenterHorizontally)) {
                    Text(stringResource(R.string.set_up_later))
                }
            } else {
                Text(
                    stringResource(R.string.onboarding_step_grant),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    stringResource(
                        if (current == DetectionMethod.ACCESSIBILITY) R.string.method_accessibility_title
                        else R.string.method_usage_title
                    ),
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    stringResource(
                        if (current == DetectionMethod.ACCESSIBILITY) R.string.onboarding_grant_accessibility
                        else R.string.onboarding_grant_usage
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Card(
                    Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    )
                ) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = 64.dp)
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            if (granted) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                            null,
                            tint = if (granted) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            stringResource(
                                if (granted) R.string.permission_granted else R.string.permission_not_granted
                            ),
                            Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                if (!granted) {
                    FilledTonalButton(
                        { openSettings(current) },
                        Modifier.fillMaxWidth()
                    ) { Text(stringResource(R.string.open_settings)) }
                }
                Button(
                    { onDone(current) },
                    Modifier.fillMaxWidth(),
                    enabled = granted
                ) { Text(stringResource(R.string.continue_label)) }
                TextButton(onClick = {
                    method = null
                    granted = false
                }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                    Text(stringResource(R.string.choose_another))
                }
                TextButton(onLater, Modifier.align(Alignment.CenterHorizontally)) {
                    Text(stringResource(R.string.set_up_later))
                }
            }
        }
    }
}

@Composable
private fun MethodCard(title: String, body: String, onChoose: () -> Unit) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(body, style = MaterialTheme.typography.bodyMedium)
            Button(onChoose) { Text(stringResource(R.string.choose)) }
        }
    }
}
