package com.silentvoix.app.ui.speak

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.silentvoix.app.R
import com.silentvoix.app.speech.ListenError
import com.silentvoix.app.speech.ListenSession
import com.silentvoix.app.speech.ListenStatus
import com.silentvoix.app.ui.common.FullscreenCaptionDialog
import com.silentvoix.app.ui.common.ScreenHeader
import com.silentvoix.app.ui.common.rememberHapticTap
import com.silentvoix.app.ui.scene.skyWash

/**
 * The Speak tab's "Nghe" mode: the other person talks, their words appear as text. Owns the
 * microphone permission and stops listening whenever the mode, the tab or the app is left.
 * [onStopSpeaking] silences the phone's own voice before the microphone opens.
 */
@Composable
internal fun ListenScreen(
    viewModel: ListenViewModel,
    onStopSpeaking: () -> Unit,
    hapticsEnabled: Boolean,
    modeSwitch: @Composable () -> Unit,
    contentPadding: PaddingValues,
) {
    val session by viewModel.session.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val tap = rememberHapticTap(hapticsEnabled)
    var showing by rememberSaveable { mutableStateOf<String?>(null) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted -> viewModel.onPermissionResult(granted) }

    DisposableEffect(viewModel) {
        onDispose { viewModel.cancel() }
    }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { viewModel.cancel() }

    showing?.let { text ->
        FullscreenCaptionDialog(text = text, onDismiss = { showing = null })
    }

    ListenContent(
        session = session,
        onToggleListening = {
            tap()
            if (session.isListening) {
                viewModel.stop()
            } else {
                onStopSpeaking()
                val granted = context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) ==
                    PackageManager.PERMISSION_GRANTED
                viewModel.start(granted)
                if (viewModel.session.value.status == ListenStatus.AwaitingPermission) {
                    permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }
            }
        },
        onClear = {
            tap()
            viewModel.clear()
        },
        onShowLine = {
            tap()
            showing = it
        },
        onOpenSettings = {
            context.startActivity(
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                    .setData(Uri.fromParts("package", context.packageName, null)),
            )
        },
        modeSwitch = modeSwitch,
        contentPadding = contentPadding,
    )
}

/** Stateless "Nghe" mode: what was heard, newest at the bottom, and the microphone button. */
@Composable
internal fun ListenContent(
    session: ListenSession,
    onToggleListening: () -> Unit,
    onClear: () -> Unit,
    onShowLine: (String) -> Unit,
    onOpenSettings: () -> Unit,
    modeSwitch: @Composable () -> Unit,
    contentPadding: PaddingValues,
) {
    val listState = rememberLazyListState()
    val hasWords = session.lines.isNotEmpty() || session.partial.isNotEmpty()
    // Follow the conversation: the newest words stay in view.
    LaunchedEffect(session.lines.size, session.partial.isNotEmpty()) {
        if (hasWords) listState.animateScrollToItem(listState.layoutInfo.totalItemsCount.coerceAtLeast(1) - 1)
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .skyWash()
            .padding(contentPadding),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(Modifier.widthIn(max = 720.dp).fillMaxSize()) {
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item {
                    ScreenHeader(
                        title = stringResource(R.string.title_speak),
                        supporting = stringResource(R.string.listen_supporting),
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                }
                item { modeSwitch() }
                item { StatusNotice(session.status, onOpenSettings) }
                if (!hasWords) {
                    item { EmptyListen() }
                }
                itemsIndexed(session.lines, key = { index, _ -> "line-$index" }) { index, line ->
                    HeardLine(
                        text = line,
                        latest = index == session.lines.lastIndex && session.partial.isEmpty(),
                        onClick = { onShowLine(line) },
                    )
                }
                if (session.partial.isNotEmpty()) {
                    item(key = "partial") {
                        Text(
                            text = session.partial,
                            style = MaterialTheme.typography.headlineSmall,
                            fontStyle = FontStyle.Italic,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                                .semantics { liveRegion = LiveRegionMode.Polite },
                        )
                    }
                }
                item {
                    Text(
                        text = stringResource(R.string.listen_privacy),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }
            ListenControls(
                listening = session.isListening,
                canClear = session.lines.isNotEmpty(),
                onToggleListening = onToggleListening,
                onClear = onClear,
            )
        }
    }
}

@Composable
private fun StatusNotice(status: ListenStatus, onOpenSettings: () -> Unit) {
    val (titleRes, bodyRes) = when (status) {
        ListenStatus.Listening -> R.string.listen_status_listening to null
        is ListenStatus.Idle -> if (status.stoppedForSilence) {
            R.string.listen_status_idle to R.string.listen_stopped_silence
        } else {
            return
        }
        ListenStatus.AwaitingPermission -> R.string.listen_permission_title to R.string.listen_permission_body
        ListenStatus.PermissionDenied -> R.string.listen_permission_denied_title to R.string.listen_permission_denied_body
        is ListenStatus.Unavailable -> null to errorRes(status.error)
    }
    val isError = status == ListenStatus.PermissionDenied || status is ListenStatus.Unavailable
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .semantics { liveRegion = LiveRegionMode.Polite },
        shape = RoundedCornerShape(18.dp),
        color = if (isError) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = if (isError) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurface,
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (titleRes != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (status == ListenStatus.Listening) {
                        Box(
                            Modifier
                                .size(10.dp)
                                .background(MaterialTheme.colorScheme.tertiary, CircleShape),
                        )
                        Spacer(Modifier.width(10.dp))
                    }
                    Text(
                        text = stringResource(titleRes),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.semantics { heading() },
                    )
                }
            }
            if (bodyRes != null) {
                Text(text = stringResource(bodyRes), style = MaterialTheme.typography.bodyMedium)
            }
            if (status == ListenStatus.PermissionDenied) {
                TextButton(onClick = onOpenSettings, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text(stringResource(R.string.action_open_settings))
                }
            }
        }
    }
}

private fun errorRes(error: ListenError): Int = when (error) {
    ListenError.NO_SERVICE -> R.string.listen_error_no_service
    ListenError.PERMISSION -> R.string.listen_permission_denied_body
    ListenError.NETWORK -> R.string.listen_error_network
    ListenError.BUSY -> R.string.listen_error_busy
    ListenError.LANGUAGE -> R.string.listen_error_language
    ListenError.OTHER -> R.string.listen_error_other
}

/** One finished sentence; the latest is the biggest. Tapping it shows it full-screen. */
@Composable
private fun HeardLine(text: String, latest: Boolean, onClick: () -> Unit) {
    val description = stringResource(R.string.listen_line_description, text)
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = description },
        shape = RoundedCornerShape(20.dp),
        color = if (latest) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = if (latest) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
    ) {
        Text(
            text = text,
            style = if (latest) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
        )
    }
}

@Composable
private fun EmptyListen() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(R.string.listen_empty_title),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            text = stringResource(R.string.listen_empty_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 360.dp),
        )
    }
}

/** The microphone button, and clearing what was heard. */
@Composable
private fun ListenControls(listening: Boolean, canClear: Boolean, onToggleListening: () -> Unit, onClear: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (canClear) {
            OutlinedButton(onClick = onClear, modifier = Modifier.heightIn(min = 52.dp)) {
                Text(stringResource(R.string.listen_clear))
            }
        }
        Button(
            onClick = onToggleListening,
            modifier = Modifier.heightIn(min = 56.dp),
            shape = CircleShape,
            colors = if (listening) {
                ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.tertiary,
                    contentColor = MaterialTheme.colorScheme.onTertiary,
                )
            } else {
                ButtonDefaults.buttonColors()
            },
            contentPadding = PaddingValues(start = 20.dp, end = 24.dp),
        ) {
            val icon = if (listening) R.drawable.ic_stop else R.drawable.ic_mic
            Icon(ImageVector.vectorResource(icon), contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(if (listening) R.string.listen_action_stop else R.string.listen_action_start))
        }
    }
}
