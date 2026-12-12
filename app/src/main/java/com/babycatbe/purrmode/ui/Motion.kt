package com.babycatbe.purrmode.ui

import android.provider.Settings
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

/**
 * Motion tokens for PurrMode.
 *
 * Decisions, in the order they were taken:
 * - Frequency: opening the app and tapping a card happen a few times a day, so press feedback and
 *   screen changes get motion; scrolling and typing get none.
 * - Purpose named per animation: feedback (press), state indication (playing bars),
 *   spatial consistency (screen enters in the direction it leaves).
 * - Tools: Compose springs and tweens, animating scale/alpha/translation only — never size — so a
 *   running animation is retargetable and starts from the current on-screen value.
 * - Curves: critically damped spring (no overshoot) for layout-level motion; ease-out for entrances.
 * - Reduced motion ships with it: when the system animation scale is off, movement is replaced by a
 *   quick cross-fade instead of being removed outright.
 */
object Motion {

    /** Button press and small state changes: fast enough to feel instant. */
    const val PRESS_MS = 110

    /** Cross-fades between screens. */
    const val SCREEN_IN_MS = 190
    const val SCREEN_OUT_MS = 120

    /** Critically damped, response ≈ 0.36 s: stiffness is (2π / response)² for mass 1. */
    val Standard: SpringSpec<Float> = spring(dampingRatio = 1f, stiffness = 420f)

    /** Same damping, slower settle, for surfaces rather than content. */
    val Gentle: SpringSpec<Float> = spring(dampingRatio = 1f, stiffness = 260f)
}

/**
 * True when the system asks for less motion (Accessibility → Remove animations, or animator scale 0).
 * The app keeps colour and opacity changes and drops movement.
 */
@Composable
fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        runCatching {
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
        }.getOrDefault(1f) == 0f
    }
}

/**
 * Press feedback like the platform: the surface answers on touch-down, not on release.
 * Returns the modifier and the interaction source the clickable must use to share the press state.
 */
@Composable
fun rememberPressFeedback(
    pressedScale: Float = 0.97f,
    enabled: Boolean = true,
): Pair<Modifier, MutableInteractionSource> {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val reduced = rememberReducedMotion()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled && !reduced) pressedScale else 1f,
        animationSpec = tween(durationMillis = Motion.PRESS_MS, easing = LinearOutSlowInEasing),
        label = "press-scale",
    )
    val modifier = Modifier.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
    return modifier to interaction
}

/** Shared indication so press-state sharing stays consistent across cards and rows. */
@Composable
fun globalIndication() = LocalIndication.current

/**
 * Three bars that grow and settle while audio plays: state indication, low amplitude, no movement
 * in the layout (transform only). Nothing animates when audio is stopped.
 */
@Composable
fun PlayingBars(color: Color, modifier: Modifier = Modifier) {
    val reduced = rememberReducedMotion()
    if (reduced) {
        Box(modifier.size(width = 12.dp, height = 14.dp))
        return
    }
    val transition = rememberInfiniteTransition(label = "playing")
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.Bottom) {
        listOf(0.55f to 520, 1f to 640, 0.75f to 580).forEachIndexed { index, pair ->
            val factor by transition.animateFloat(
                initialValue = 0.35f,
                targetValue = pair.first,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = pair.second, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse,
                ),
                label = "bar-$index",
            )
            Box(
                Modifier
                    .size(width = 3.dp, height = 14.dp)
                    .graphicsLayer {
                        scaleY = factor
                        transformOrigin = TransformOrigin(0.5f, 1f)
                    }
                    .background(color),
            )
        }
    }
}
