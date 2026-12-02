package dev.lolagateway.ui.theme

import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import dev.lolagateway.ui.components.GatewayTab
import kotlinx.coroutines.delay

object LolaMotion {
    val EaseOutStrong = CubicBezierEasing(0.23f, 1f, 0.32f, 1f)
    val EaseDrawer = CubicBezierEasing(0.32f, 0.72f, 0f, 1f)
    val EaseInOutStrong = CubicBezierEasing(0.77f, 0f, 0.175f, 1f)

    const val PressMs = 130
    const val ColorMs = 170
    const val TabMs = 190
    const val PushMs = 240
    const val PopMs = 200
    const val RevealMs = 200
    const val ReducedFadeMs = 140

    val PressSpring = spring<Float>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = 700f,
    )

    val PillSpring = spring<Dp>(
        dampingRatio = 0.86f,
        stiffness = 520f,
    )

    val FloatPillSpring = spring<Float>(
        dampingRatio = 0.86f,
        stiffness = 520f,
    )

    fun <T> easeOutTween(durationMs: Int = RevealMs) =
        tween<T>(durationMillis = durationMs, easing = EaseOutStrong)

    fun <T> drawerTween(durationMs: Int = PushMs) =
        tween<T>(durationMillis = durationMs, easing = EaseDrawer)

    fun dockSlotIndex(tab: GatewayTab): Int = when (tab) {
        GatewayTab.HOME, GatewayTab.CHAT -> 0
        GatewayTab.PEOPLE -> 1
        GatewayTab.SETTINGS -> 2
    }

    fun tabDirection(from: GatewayTab, to: GatewayTab): Int {
        val delta = dockSlotIndex(to) - dockSlotIndex(from)
        return when {
            delta > 0 -> 1
            delta < 0 -> -1
            else -> 0
        }
    }

    fun themeSlotIndex(mode: String): Int = when (mode) {
        "LIGHT" -> 1
        "DARK" -> 2
        else -> 0
    }

    fun isReducedMotion(animatorDurationScale: Float): Boolean = animatorDurationScale <= 0f
}

val LocalReducedMotion = staticCompositionLocalOf { false }

fun Modifier.pressScale(
    interactionSource: InteractionSource,
    pressedScale: Float = 0.97f,
    enabled: Boolean = true,
): Modifier = composed {
    val reduced = LocalReducedMotion.current
    val pressed by interactionSource.collectIsPressedAsState()
    val target = if (enabled && pressed && !reduced) pressedScale else 1f
    val scale by animateFloatAsState(
        targetValue = target,
        animationSpec = if (reduced) snap() else LolaMotion.PressSpring,
        label = "pressScale",
    )
    graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

fun Modifier.tactileClickable(
    pressedScale: Float = 0.97f,
    enabled: Boolean = true,
    haptic: Boolean = false,
    showRipple: Boolean = true,
    role: Role? = null,
    onClickLabel: String? = null,
    onClick: () -> Unit,
): Modifier = composed {
    val reduced = LocalReducedMotion.current
    val interaction = remember { MutableInteractionSource() }
    val tick = rememberLightHaptic()
    // Keep visible press indication when reduced motion disables scale transforms.
    val indication = if (showRipple || reduced) LocalIndication.current else null
    pressScale(interaction, pressedScale = pressedScale, enabled = enabled)
        .clickable(
            interactionSource = interaction,
            indication = indication,
            enabled = enabled,
            onClickLabel = onClickLabel,
            role = role,
            onClick = {
                if (haptic) tick()
                onClick()
            },
        )
}

@Composable
fun rememberLightHaptic(): () -> Unit {
    val view = LocalView.current
    return remember(view) {
        {
            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
            Unit
        }
    }
}

@Composable
fun rememberCopyFeedback(resetMs: Long = 1800L, onCopy: () -> Unit): Pair<Boolean, () -> Unit> {
    var copied by remember { mutableStateOf(false) }
    var epoch by remember { mutableIntStateOf(0) }
    val tick = rememberLightHaptic()

    LaunchedEffect(epoch) {
        if (epoch > 0) {
            delay(resetMs)
            copied = false
        }
    }

    val trigger = remember(onCopy, tick) {
        {
            onCopy()
            tick()
            copied = true
            epoch++
            Unit
        }
    }
    return copied to trigger
}
