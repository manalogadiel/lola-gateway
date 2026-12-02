package dev.lolagateway.ui.settings

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.lolagateway.data.local.GatewayPrefs
import dev.lolagateway.data.local.GatewayProfile
import dev.lolagateway.ui.components.PastelInitialAvatar
import dev.lolagateway.ui.components.SoftTextField
import dev.lolagateway.ui.components.StatusInline
import dev.lolagateway.ui.theme.LocalLolaColors
import dev.lolagateway.ui.theme.LocalReducedMotion
import dev.lolagateway.ui.theme.LolaMotion
import dev.lolagateway.ui.theme.pressScale
import dev.lolagateway.ui.theme.rememberCopyFeedback
import dev.lolagateway.ui.theme.rememberLightHaptic
import dev.lolagateway.ui.theme.tactileClickable

data class SimChoice(val id: Int, val label: String)

@Composable
fun SettingsScreen(
    profile: GatewayProfile,
    prefs: GatewayPrefs,
    sims: List<SimChoice>,
    maySend: Boolean,
    setPaused: (Boolean) -> Unit,
    setTheme: (String) -> Unit,
    selectSim: (Int?) -> Unit,
    grant: () -> Unit,
    battery: () -> Unit,
    diagnostics: () -> Unit,
    signOut: () -> Unit,
    copyCode: () -> Unit,
    saving: Boolean,
    error: String?,
    save: (String, String, String) -> Unit,
) {
    val lola = LocalLolaColors.current
    val reduced = LocalReducedMotion.current
    val tick = rememberLightHaptic()
    val (codeCopied, triggerCodeCopy) = rememberCopyFeedback(onCopy = copyCode)
    val copyActionColor by animateColorAsState(
        targetValue = if (codeCopied) lola.mintInk else lola.periwinkle,
        animationSpec = LolaMotion.easeOutTween(LolaMotion.ColorMs),
        label = "settingsCopyColor",
    )

    var versionTaps by rememberSaveable { mutableIntStateOf(0) }
    var editingFamily by rememberSaveable { mutableStateOf(false) }
    var nickname by rememberSaveable(profile.smsNickname) { mutableStateOf(profile.smsNickname) }
    var seniorPhone by rememberSaveable(profile.seniorPhoneE164) { mutableStateOf(profile.seniorPhoneE164) }
    val savedAllowList = profile.allowListE164.filterNot { it == profile.seniorPhoneE164 }.sorted().joinToString(", ")
    var allowList by rememberSaveable(savedAllowList) { mutableStateOf(savedAllowList) }
    var lastError by remember { mutableStateOf(error.orEmpty()) }
    val displayError = error ?: lastError
    SideEffect { if (error != null) lastError = error }

    Column(
        Modifier.fillMaxSize().background(lola.canvas).verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineLarge, color = lola.ink)

        // Profile Banner
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = lola.surface,
            shadowElevation = if (lola.dark) 0.dp else 1.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                Modifier.fillMaxWidth().padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PastelInitialAvatar(profile.displayName, 0, size = 46.dp, ringColor = lola.surface)
                Column(Modifier.weight(1f)) {
                    Text(profile.displayName, style = MaterialTheme.typography.titleMedium, color = lola.ink)
                    val shown = profile.smsNickname.ifBlank { profile.displayName.substringBefore(' ') }
                    Text("Shown to Lola as \"$shown\"", style = MaterialTheme.typography.labelMedium, color = lola.inkSecondary)
                }
                Box(
                    Modifier.tactileClickable(pressedScale = 0.96f, haptic = true, showRipple = false) {
                        editingFamily = !editingFamily
                    }.padding(4.dp),
                ) {
                    AnimatedContent(
                        targetState = editingFamily,
                        transitionSpec = {
                            if (reduced) {
                                fadeIn(LolaMotion.easeOutTween(LolaMotion.ReducedFadeMs)) togetherWith
                                    fadeOut(LolaMotion.easeOutTween(LolaMotion.ReducedFadeMs))
                            } else {
                                fadeIn(LolaMotion.easeOutTween(150)) togetherWith fadeOut(LolaMotion.easeOutTween(100))
                            }.using(null)
                        },
                        label = "editToggleLabel",
                    ) { isEditing ->
                        Text(
                            if (isEditing) "Done" else "Edit",
                            style = MaterialTheme.typography.labelLarge,
                            color = lola.periwinkle,
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = editingFamily,
            enter = if (reduced) {
                fadeIn(LolaMotion.easeOutTween(LolaMotion.ReducedFadeMs))
            } else {
                expandVertically(LolaMotion.easeOutTween(LolaMotion.RevealMs)) + fadeIn(LolaMotion.easeOutTween(180))
            },
            exit = if (reduced) {
                fadeOut(LolaMotion.easeOutTween(LolaMotion.ReducedFadeMs))
            } else {
                shrinkVertically(LolaMotion.easeOutTween(160)) + fadeOut(LolaMotion.easeOutTween(130))
            },
        ) {
            val saveInteraction = remember { MutableInteractionSource() }
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = lola.surface,
                shadowElevation = if (lola.dark) 0.dp else 1.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Edit Family & Lola", style = MaterialTheme.typography.titleMedium, color = lola.ink)
                    SoftTextField(nickname, { nickname = it }, "SMS nickname", containerColor = lola.surfaceSoft)
                    SoftTextField(seniorPhone, { seniorPhone = it }, "Lola's mobile number", containerColor = lola.surfaceSoft)
                    SoftTextField(allowList, { allowList = it }, "Additional allowed numbers (comma-separated)", containerColor = lola.surfaceSoft, singleLine = false)
                    AnimatedVisibility(
                        visible = error != null,
                        enter = fadeIn(LolaMotion.easeOutTween(if (reduced) LolaMotion.ReducedFadeMs else 150)),
                        exit = fadeOut(LolaMotion.easeOutTween(if (reduced) LolaMotion.ReducedFadeMs else 110)),
                    ) {
                        Text(displayError, color = lola.coralInk, style = MaterialTheme.typography.labelMedium)
                    }
                    val changed = seniorPhone != profile.seniorPhoneE164 || allowList != savedAllowList || nickname != profile.smsNickname
                    val canSave = !saving && changed
                    Button(
                        onClick = {
                            tick()
                            save(seniorPhone, allowList, nickname)
                        },
                        enabled = canSave,
                        interactionSource = saveInteraction,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = lola.periwinkle, contentColor = Color.White),
                        modifier = Modifier.fillMaxWidth().height(46.dp)
                            .pressScale(saveInteraction, pressedScale = 0.97f, enabled = canSave),
                    ) {
                        Text(if (saving) "Saving..." else "Save Changes", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        Text("Family & Lola", style = MaterialTheme.typography.labelLarge, color = lola.inkSecondary)
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = lola.surface,
            shadowElevation = if (lola.dark) 0.dp else 1.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)) {
                SettingRow(
                    title = profile.seniorName,
                    subtitle = "${profile.seniorPhoneE164} · Allowed sender",
                    trailing = {
                        Text(
                            "Edit",
                            style = MaterialTheme.typography.labelLarge,
                            color = lola.periwinkle,
                            modifier = Modifier.tactileClickable(pressedScale = 0.96f, haptic = true, showRipple = false) {
                                editingFamily = true
                            }.padding(4.dp),
                        )
                    },
                )
                HorizontalDivider(color = lola.divider)
                SettingRow(
                    title = "Family Join Code",
                    subtitle = profile.joinCode,
                    trailing = {
                        Box(
                            Modifier.tactileClickable(pressedScale = 0.96f, showRipple = false, onClick = triggerCodeCopy)
                                .padding(4.dp),
                        ) {
                            AnimatedContent(
                                targetState = codeCopied,
                                transitionSpec = {
                                    if (reduced) {
                                        fadeIn(LolaMotion.easeOutTween(LolaMotion.ReducedFadeMs)) togetherWith
                                            fadeOut(LolaMotion.easeOutTween(LolaMotion.ReducedFadeMs))
                                    } else {
                                        (fadeIn(LolaMotion.easeOutTween(150)) + scaleIn(LolaMotion.easeOutTween(150), initialScale = 0.95f)) togetherWith
                                            fadeOut(LolaMotion.easeOutTween(100))
                                    }.using(null)
                                },
                                label = "settingsCopyLabel",
                            ) { isCopied ->
                                Text(
                                    if (isCopied) "Copied" else "Copy",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = copyActionColor,
                                )
                            }
                        }
                    },
                )
            }
        }

        Text("Gateway Phone", style = MaterialTheme.typography.labelLarge, color = lola.inkSecondary)
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = lola.surface,
            shadowElevation = if (lola.dark) 0.dp else 1.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)) {
                SettingRow(
                    title = "SMS Bridge",
                    subtitle = if (prefs.paused) "Paused · messages will queue" else "Active · relaying family SMS",
                    trailing = {
                        Switch(
                            checked = !prefs.paused,
                            onCheckedChange = {
                                tick()
                                setPaused(!it)
                            },
                            colors = SwitchDefaults.colors(checkedTrackColor = lola.mint, checkedThumbColor = Color.White),
                        )
                    },
                )
                HorizontalDivider(color = lola.divider)
                SettingRow(
                    title = "SMS Permissions",
                    subtitle = if (maySend) "SMS & phone access granted" else "Tap to grant SMS permissions",
                    onClick = grant,
                    trailing = { StatusInline(if (maySend) lola.mint else lola.coral, if (maySend) "Ready" else "Grant") },
                )
                HorizontalDivider(color = lola.divider)
                SettingRow(
                    title = "Background Reliability",
                    subtitle = "Exempt gateway from battery limits",
                    onClick = battery,
                    trailing = { Text("Configure", style = MaterialTheme.typography.labelLarge, color = lola.periwinkle) },
                )
                if (sims.size > 1 || prefs.selectedSubId != null) {
                    HorizontalDivider(color = lola.divider)
                    Column(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Send SMS using", style = MaterialTheme.typography.labelLarge, color = lola.ink)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SimChip("Default", prefs.selectedSubId == null) { selectSim(null) }
                            sims.forEach { sim -> SimChip(sim.label, prefs.selectedSubId == sim.id) { selectSim(sim.id) } }
                        }
                    }
                }
            }
        }

        Text("Preferences", style = MaterialTheme.typography.labelLarge, color = lola.inkSecondary)
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = lola.surface,
            shadowElevation = if (lola.dark) 0.dp else 1.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                Modifier.fillMaxWidth().padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("Appearance", style = MaterialTheme.typography.titleMedium, color = lola.ink)
                    Text("Theme mode", style = MaterialTheme.typography.labelMedium, color = lola.inkSecondary)
                }
                ThemeSegmentedControl(selectedMode = prefs.themeMode, onSelect = setTheme)
            }
        }

        val signOutInteraction = remember { MutableInteractionSource() }
        Surface(
            onClick = {
                tick()
                signOut()
            },
            interactionSource = signOutInteraction,
            shape = RoundedCornerShape(18.dp),
            color = lola.coralSoft,
            modifier = Modifier.fillMaxWidth().height(48.dp)
                .pressScale(signOutInteraction, pressedScale = 0.975f),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text("Sign Out", style = MaterialTheme.typography.titleMedium, color = lola.coralInk)
            }
        }

        Box(
            Modifier.fillMaxWidth().clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) {
                versionTaps++
                if (versionTaps == 5) {
                    versionTaps = 0
                    tick()
                    diagnostics()
                }
            }.padding(vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text("Lola Gateway 1.0", style = MaterialTheme.typography.labelSmall, color = lola.inkMuted)
        }
        Spacer(Modifier.navigationBarsPadding().height(84.dp))
    }
}

@Composable
private fun ThemeSegmentedControl(selectedMode: String, onSelect: (String) -> Unit) {
    val lola = LocalLolaColors.current
    val reduced = LocalReducedMotion.current
    val tick = rememberLightHaptic()
    val options = remember { listOf("SYSTEM" to "Auto", "LIGHT" to "Light", "DARK" to "Dark") }
    val slotIndex = LolaMotion.themeSlotIndex(selectedMode)

    BoxWithConstraints(
        Modifier.width(168.dp).height(34.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(lola.surfaceSoft)
            .padding(3.dp),
    ) {
        val slotWidth = maxWidth / 3
        val pillOffset by animateDpAsState(
            targetValue = slotWidth * slotIndex,
            animationSpec = if (reduced) snap() else LolaMotion.PillSpring,
            label = "themePillOffset",
        )
        Box(
            Modifier.width(slotWidth).fillMaxHeight()
                .graphicsLayer { translationX = pillOffset.toPx() }
                .background(lola.surface, RoundedCornerShape(9.dp)),
        )
        Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            options.forEach { (mode, label) ->
                val active = selectedMode == mode
                val textColor by animateColorAsState(
                    targetValue = if (active) lola.ink else lola.inkSecondary,
                    animationSpec = LolaMotion.easeOutTween(LolaMotion.ColorMs),
                    label = "themeLabelColor",
                )
                Box(
                    Modifier.weight(1f).fillMaxHeight()
                        .clip(RoundedCornerShape(9.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.RadioButton,
                        ) {
                            if (!active) {
                                tick()
                                onSelect(mode)
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        label,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
                        ),
                        color = textColor,
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingRow(
    title: String,
    subtitle: String,
    onClick: (() -> Unit)? = null,
    trailing: @Composable () -> Unit,
) {
    val lola = LocalLolaColors.current
    Row(
        Modifier.fillMaxWidth()
            .let {
                if (onClick != null) {
                    it.tactileClickable(pressedScale = 0.985f, haptic = true, showRipple = false, onClick = onClick)
                } else {
                    it
                }
            }
            .padding(vertical = 13.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).padding(end = 10.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = lola.ink)
            Text(subtitle, style = MaterialTheme.typography.labelMedium, color = lola.inkSecondary)
        }
        trailing()
    }
}

@Composable
private fun SimChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val lola = LocalLolaColors.current
    val bg by animateColorAsState(
        targetValue = if (selected) lola.periwinkleSoft else lola.surfaceSoft,
        animationSpec = LolaMotion.easeOutTween(LolaMotion.ColorMs),
        label = "simChipBg",
    )
    val fg by animateColorAsState(
        targetValue = if (selected) lola.periwinkle else lola.inkSecondary,
        animationSpec = LolaMotion.easeOutTween(LolaMotion.ColorMs),
        label = "simChipFg",
    )
    Box(
        Modifier.tactileClickable(pressedScale = 0.96f, haptic = true, showRipple = false, onClick = onClick)
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 6.dp),
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = fg)
    }
}
