package com.lechixy.kick.components

import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

internal val LocalDialogBackProgress = staticCompositionLocalOf { 0f }

@Composable
internal fun Modifier.predictiveDialogTransform(): Modifier {
    val progress = LocalDialogBackProgress.current
    return graphicsLayer {
        scaleX = 1f - .09f * progress; scaleY = scaleX
        translationX = size.width * .06f * progress
        alpha = 1f - .15f * progress
        transformOrigin = TransformOrigin(.8f, .5f)
    }
}

@Composable
internal fun rememberPredictiveBackProgress(enabled: Boolean = true, onBack: () -> Unit): State<Float> {
    val onCommit by rememberUpdatedState(onBack)
    val progress = remember { Animatable(0f) }
    PredictiveBackHandler(enabled = enabled) { events ->
        try {
            events.collect { progress.snapTo(it.progress.coerceIn(0f, 1f)) }
            progress.animateTo(1f, tween(120))
            onCommit()
        } catch (cancelled: CancellationException) {
            withContext(NonCancellable) { progress.animateTo(0f, tween(180)) }
        }
    }
    return progress.asState()
}

/** The handler belongs to the dialog's ComponentDialog dispatcher, not its underlying Activity. */
@Composable
internal fun PredictiveDialog(
    onDismissRequest: () -> Unit,
    properties: DialogProperties = DialogProperties(),
    transformContent: Boolean = true,
    content: @Composable () -> Unit
) {
    val dismiss by rememberUpdatedState(onDismissRequest)
    // Keep native keyboard/Escape fallback; our later callback owns predictive progress.
    Dialog(onDismissRequest = onDismissRequest, properties = properties) {
        val progress = rememberPredictiveBackProgress(properties.dismissOnBackPress, dismiss)
        CompositionLocalProvider(LocalDialogBackProgress provides progress.value) {
            Box(if (transformContent) Modifier.predictiveDialogTransform() else Modifier) { content() }
        }
    }
}

/** Pure black on the AMOLED theme, whose surface is the only one that is; [color] on the others. */
@Composable
internal fun dialogColor(color: Color = AlertDialogDefaults.containerColor): Color =
    if (MaterialTheme.colorScheme.surface == Color.Black) Color.Black else color

/** On the AMOLED theme an outline tells a dialog from the black page behind it; the others need none. */
@Composable
internal fun dialogOutline(): BorderStroke? =
    if (MaterialTheme.colorScheme.surface == Color.Black) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant) else null

/** What every dialog stands on. One that fills the screen is not [outlined]. */
@Composable
internal fun DialogSurface(
    modifier: Modifier = Modifier,
    shape: Shape = AlertDialogDefaults.shape,
    color: Color = AlertDialogDefaults.containerColor,
    outlined: Boolean = true,
    content: @Composable () -> Unit,
) = Surface(modifier, shape, dialogColor(color), MaterialTheme.colorScheme.onSurface, border = if (outlined) dialogOutline() else null, content = content)

@Composable
internal fun PredictiveAlertDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    title: @Composable () -> Unit,
    text: @Composable () -> Unit,
    dismissButton: (@Composable () -> Unit)? = null,
    icon: (@Composable () -> Unit)? = null,
) {
    PredictiveDialog(onDismissRequest, DialogProperties(usePlatformDefaultWidth = false)) {
        DialogSurface(Modifier.padding(24.dp).widthIn(min = 280.dp, max = 560.dp).fillMaxWidth()) {
            Column(Modifier.padding(24.dp)) {
                if (icon != null) {
                    Box(Modifier.align(Alignment.CenterHorizontally).padding(bottom = 16.dp)) { icon() }
                }
                Box(Modifier.align(if (icon == null) Alignment.Start else Alignment.CenterHorizontally)) {
                    ProvideTextStyle(MaterialTheme.typography.headlineSmall) { title() }
                }
                Box(Modifier.weight(1f, fill = false).padding(top = 16.dp, bottom = if (icon == null) 20.dp else 24.dp)) {
                    ProvideTextStyle(MaterialTheme.typography.bodyMedium) { text() }
                }
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(if (icon == null) 0.dp else 8.dp, Alignment.End),
                ) {
                    dismissButton?.invoke()
                    confirmButton()
                }
            }
        }
    }
}
