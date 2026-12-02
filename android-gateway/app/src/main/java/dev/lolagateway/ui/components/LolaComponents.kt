package dev.lolagateway.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.lolagateway.ui.theme.LocalLolaColors
import dev.lolagateway.ui.theme.LocalReducedMotion
import dev.lolagateway.ui.theme.LolaMotion
import dev.lolagateway.ui.theme.pressScale
import dev.lolagateway.ui.theme.rememberCopyFeedback
import dev.lolagateway.ui.theme.rememberLightHaptic

@Composable
fun ScreenHeading(title: String, context: String? = null) {
    val lola = LocalLolaColors.current
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(title, style = MaterialTheme.typography.headlineLarge, color = lola.ink)
        if (context != null) Text(context, style = MaterialTheme.typography.bodyMedium, color = lola.inkSecondary)
    }
}

@Composable
fun StatusDot(color: Color, size: Dp = 7.dp) {
    val animatedColor by animateColorAsState(
        targetValue = color,
        animationSpec = LolaMotion.easeOutTween(LolaMotion.ColorMs),
        label = "statusDotColor",
    )
    Box(Modifier.size(size).background(animatedColor, CircleShape))
}

@Composable
fun StatusInline(dotColor: Color, label: String) {
    val lola = LocalLolaColors.current
    val reduced = LocalReducedMotion.current
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        StatusDot(dotColor)
        AnimatedContent(
            targetState = label,
            transitionSpec = {
                (if (reduced) {
                    fadeIn(LolaMotion.easeOutTween(LolaMotion.ReducedFadeMs)) togetherWith
                        fadeOut(LolaMotion.easeOutTween(LolaMotion.ReducedFadeMs))
                } else {
                    (fadeIn(LolaMotion.easeOutTween(160)) + scaleIn(LolaMotion.easeOutTween(160), initialScale = 0.97f)) togetherWith
                        fadeOut(LolaMotion.easeOutTween(110))
                }).using(null)
            },
            label = "statusInlineLabel",
        ) { text ->
            Text(text, style = MaterialTheme.typography.labelMedium, color = lola.inkSecondary)
        }
    }
}

@Composable
fun SoftTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else 4,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    containerColor: Color = LocalLolaColors.current.surface,
    leading: (@Composable () -> Unit)? = null,
) {
    val lola = LocalLolaColors.current
    Surface(
        modifier = modifier.defaultMinSize(minHeight = 46.dp),
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        shadowElevation = if (containerColor == lola.surface && !lola.dark) 1.dp else 0.dp,
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (leading != null) leading()
            Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (value.isEmpty()) {
                    Text(placeholder, style = MaterialTheme.typography.bodyLarge, color = lola.inkMuted)
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = singleLine,
                    maxLines = maxLines,
                    keyboardOptions = keyboardOptions,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = lola.ink),
                    cursorBrush = SolidColor(lola.periwinkle),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
fun CopyCodeButton(onCopy: () -> Unit, label: String = "Copy Code") {
    val lola = LocalLolaColors.current
    val reduced = LocalReducedMotion.current
    val (copied, triggerCopy) = rememberCopyFeedback(onCopy = onCopy)
    val interaction = remember { MutableInteractionSource() }
    val bg by animateColorAsState(
        targetValue = if (copied) lola.mint else lola.periwinkle,
        animationSpec = LolaMotion.easeOutTween(LolaMotion.ColorMs),
        label = "copyButtonBg",
    )
    Button(
        onClick = triggerCopy,
        interactionSource = interaction,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(containerColor = bg, contentColor = Color.White),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        modifier = Modifier.pressScale(interaction, pressedScale = 0.96f),
    ) {
        AnimatedContent(
            targetState = copied,
            transitionSpec = {
                (if (reduced) {
                    fadeIn(LolaMotion.easeOutTween(LolaMotion.ReducedFadeMs)) togetherWith
                        fadeOut(LolaMotion.easeOutTween(LolaMotion.ReducedFadeMs))
                } else {
                    (fadeIn(LolaMotion.easeOutTween(150)) + scaleIn(LolaMotion.easeOutTween(150), initialScale = 0.95f)) togetherWith
                        fadeOut(LolaMotion.easeOutTween(100))
                }).using(null)
            },
            label = "copyButtonLabel",
        ) { isCopied ->
            Text(if (isCopied) "Copied" else label, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
fun BridgeStatusStrip(paused: Boolean, network: String, permission: Boolean, toggle: () -> Unit) {
    val lola = LocalLolaColors.current
    val reduced = LocalReducedMotion.current
    val visual = when {
        paused -> BridgeVisual(lola.coralSoft, lola.coral, "SMS Bridge Paused", "Incoming texts held locally", "Resume")
        !permission -> BridgeVisual(lola.coralSoft, lola.coral, "SMS Permission Needed", "Grant access to relay SMS", "Fix")
        network == "NONE" -> BridgeVisual(lola.marigoldBubble, lola.marigold, "Waiting for Network", "Messages stay queued safely", "Pause")
        network == "CELLULAR" -> BridgeVisual(lola.marigoldBubble, lola.marigold, "Bridge on 4G Backup", "4G LTE · Relay active", "Pause")
        else -> BridgeVisual(lola.mintSoft, lola.mint, "SMS Bridge Active", "Wi-Fi · Relay ready", "Pause")
    }
    val animatedBg by animateColorAsState(
        targetValue = visual.bg,
        animationSpec = LolaMotion.easeOutTween(LolaMotion.ColorMs),
        label = "bridgeBg",
    )
    val interaction = remember { MutableInteractionSource() }
    val tick = rememberLightHaptic()
    Surface(
        onClick = {
            tick()
            toggle()
        },
        interactionSource = interaction,
        color = animatedBg,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth().pressScale(interaction, pressedScale = 0.975f),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StatusDot(visual.dot, size = 8.dp)
                AnimatedContent(
                    targetState = visual.title to visual.sub,
                    transitionSpec = {
                        val ms = if (reduced) LolaMotion.ReducedFadeMs else 160
                        (fadeIn(LolaMotion.easeOutTween(ms)) togetherWith fadeOut(LolaMotion.easeOutTween(110))).using(null)
                    },
                    label = "bridgeCopy",
                ) { (title, sub) ->
                    Column {
                        Text(title, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = lola.ink)
                        Text(sub, style = MaterialTheme.typography.labelSmall, color = lola.inkSecondary)
                    }
                }
            }
            AnimatedContent(
                targetState = visual.action,
                transitionSpec = {
                    val ms = if (reduced) LolaMotion.ReducedFadeMs else 150
                    (fadeIn(LolaMotion.easeOutTween(ms)) togetherWith fadeOut(LolaMotion.easeOutTween(100))).using(null)
                },
                label = "bridgeAction",
            ) { actionLabel ->
                Text(actionLabel, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = lola.ink.copy(alpha = 0.82f))
            }
        }
    }
}

private data class BridgeVisual(val bg: Color, val dot: Color, val title: String, val sub: String, val action: String)

@Composable
fun PastelInitialAvatar(name: String, index: Int, size: Dp = 50.dp, online: Boolean = false, ringColor: Color = LocalLolaColors.current.canvas) {
    val lola = LocalLolaColors.current
    val (bg, fg) = when (index % 4) {
        0 -> lola.periwinkleSoft to lola.periwinkle
        1 -> lola.coralSoft to lola.coralInk
        2 -> lola.mintSoft to lola.mintInk
        else -> lola.marigoldBubble to lola.marigoldInk
    }
    Box(Modifier.size(size)) {
        Box(Modifier.fillMaxSize().background(bg, CircleShape), contentAlignment = Alignment.Center) {
            Text(
                name.firstOrNull()?.uppercase().orEmpty().ifEmpty { "?" },
                fontSize = (size.value * 0.34f).sp,
                fontWeight = FontWeight.Bold,
                color = fg,
            )
        }
        if (online) {
            Box(
                Modifier.align(Alignment.BottomEnd).size(13.dp)
                    .background(ringColor, CircleShape)
                    .padding(2.dp)
                    .background(lola.mint, CircleShape),
            )
        }
    }
}

enum class GatewayTab(val label: String) {
    HOME("Chats"), CHAT("Compose"), PEOPLE("People"), SETTINGS("Settings")
}

@Composable
fun IconBottomDock(selected: GatewayTab, select: (GatewayTab) -> Unit) {
    val lola = LocalLolaColors.current
    val reduced = LocalReducedMotion.current
    val tick = rememberLightHaptic()
    val slotIndex = LolaMotion.dockSlotIndex(selected)
    val composeInteraction = remember { MutableInteractionSource() }

    Row(
        Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 18.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            modifier = Modifier.weight(1f).height(56.dp)
                .shadow(elevation = if (lola.dark) 10.dp else 6.dp, shape = CircleShape, ambientColor = Color.Black.copy(alpha = 0.12f)),
            shape = CircleShape,
            color = lola.surface.copy(alpha = 0.94f),
        ) {
            BoxWithConstraints(Modifier.fillMaxSize().padding(6.dp)) {
                val slotWidth = maxWidth / 3
                val indicatorOffset by animateDpAsState(
                    targetValue = slotWidth * slotIndex,
                    animationSpec = if (reduced) snap() else LolaMotion.PillSpring,
                    label = "dockPillOffset",
                )
                Box(
                    Modifier.width(slotWidth).fillMaxHeight()
                        .graphicsLayer { translationX = indicatorOffset.toPx() }
                        .background(lola.periwinkleSoft, CircleShape),
                )
                Row(
                    Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    DockIcon(GatewayTab.HOME, Icons.Default.Email, slotIndex == 0) {
                        if (selected != GatewayTab.HOME) tick()
                        select(GatewayTab.HOME)
                    }
                    DockIcon(GatewayTab.PEOPLE, Icons.Default.Person, slotIndex == 1) {
                        if (selected != GatewayTab.PEOPLE) tick()
                        select(GatewayTab.PEOPLE)
                    }
                    DockIcon(GatewayTab.SETTINGS, Icons.Default.Settings, slotIndex == 2) {
                        if (selected != GatewayTab.SETTINGS) tick()
                        select(GatewayTab.SETTINGS)
                    }
                }
            }
        }
        Surface(
            onClick = {
                tick()
                select(GatewayTab.CHAT)
            },
            interactionSource = composeInteraction,
            modifier = Modifier.size(56.dp)
                .pressScale(composeInteraction, pressedScale = 0.95f)
                .shadow(elevation = if (lola.dark) 10.dp else 6.dp, shape = CircleShape, ambientColor = lola.periwinkle.copy(alpha = 0.35f)),
            shape = CircleShape,
            color = lola.periwinkle,
            contentColor = Color.White,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Edit, contentDescription = "Compose message", modifier = Modifier.size(21.dp))
            }
        }
    }
}

@Composable
private fun RowScope.DockIcon(tab: GatewayTab, image: ImageVector, selected: Boolean, onClick: () -> Unit) {
    val lola = LocalLolaColors.current
    val reduced = LocalReducedMotion.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val tint by animateColorAsState(
        targetValue = if (selected) lola.periwinkle else lola.inkMuted,
        animationSpec = LolaMotion.easeOutTween(LolaMotion.ColorMs),
        label = "dockIconTint",
    )
    val iconScale by animateFloatAsState(
        targetValue = when {
            reduced -> 1f
            pressed -> 0.95f
            selected -> 1.04f
            else -> 1f
        },
        animationSpec = if (reduced) snap() else LolaMotion.PressSpring,
        label = "dockIconScale",
    )
    Box(
        modifier = Modifier.weight(1f).fillMaxHeight()
            .clip(CircleShape)
            .clickable(
                interactionSource = interaction,
                indication = if (reduced) LocalIndication.current else null,
                role = Role.Tab,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            image,
            contentDescription = tab.label,
            tint = tint,
            modifier = Modifier.size(22.dp).graphicsLayer {
                scaleX = iconScale
                scaleY = iconScale
            },
        )
    }
}
