package dev.lolagateway.ui.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.lolagateway.R
import dev.lolagateway.ui.components.SoftTextField
import dev.lolagateway.ui.theme.LocalLolaColors
import dev.lolagateway.ui.theme.LocalReducedMotion
import dev.lolagateway.ui.theme.LolaMotion
import dev.lolagateway.ui.theme.pressScale
import dev.lolagateway.ui.theme.rememberLightHaptic

private val CanopyPeriwinkle = Color(0xFF5E69DC)

@Composable
fun OnboardingScreen(
    signedIn: Boolean, configured: Boolean, busy: Boolean, error: String?,
    signIn: () -> Unit, createFamily: (String, String, String) -> Unit,
) {
    val lola = LocalLolaColors.current
    val reduced = LocalReducedMotion.current
    val tick = rememberLightHaptic()
    var familyName by rememberSaveable { mutableStateOf("") }
    var seniorName by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var lastError by remember { mutableStateOf(error.orEmpty()) }
    val displayError = error ?: lastError
    SideEffect { if (error != null) lastError = error }

    var revealed by remember { mutableStateOf(reduced) }
    LaunchedEffect(Unit) { revealed = true }

    val heroProgress by animateFloatAsState(
        targetValue = if (revealed) 1f else 0f,
        animationSpec = if (reduced) snap() else tween(240, delayMillis = 0, easing = LolaMotion.EaseOutStrong),
        label = "onboardHero",
    )
    val copyProgress by animateFloatAsState(
        targetValue = if (revealed) 1f else 0f,
        animationSpec = if (reduced) snap() else tween(240, delayMillis = 45, easing = LolaMotion.EaseOutStrong),
        label = "onboardCopy",
    )
    val actionProgress by animateFloatAsState(
        targetValue = if (revealed) 1f else 0f,
        animationSpec = if (reduced) snap() else tween(240, delayMillis = 90, easing = LolaMotion.EaseOutStrong),
        label = "onboardAction",
    )

    Column(
        Modifier.fillMaxSize().background(lola.canvas).verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Curved #5E69DC canopy seamlessly matching lola_welcome.jpg
        Column(
            modifier = Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 44.dp, bottomEnd = 44.dp))
                .background(CanopyPeriwinkle)
                .statusBarsPadding()
                .padding(top = 18.dp, start = 24.dp, end = 24.dp, bottom = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                "lola gateway",
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.9).sp,
                color = Color.White,
                modifier = Modifier.graphicsLayer {
                    alpha = heroProgress
                    translationY = (1f - heroProgress) * 8.dp.toPx()
                },
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Keep Lola in the family chat",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.90f),
                modifier = Modifier.graphicsLayer {
                    alpha = heroProgress
                    translationY = (1f - heroProgress) * 8.dp.toPx()
                },
            )
            Spacer(Modifier.height(8.dp))
            Image(
                painter = painterResource(R.drawable.lola_welcome),
                contentDescription = "Smiling Lola mascot waving hello",
                modifier = Modifier.size(width = 196.dp, height = 168.dp).graphicsLayer {
                    alpha = heroProgress
                    val s = 0.96f + 0.04f * heroProgress
                    scaleX = s
                    scaleY = s
                    translationY = (1f - heroProgress) * 10.dp.toPx()
                },
                contentScale = ContentScale.Crop,
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AnimatedContent(
                targetState = signedIn,
                transitionSpec = {
                    if (reduced) {
                        fadeIn(LolaMotion.easeOutTween(LolaMotion.ReducedFadeMs)) togetherWith
                            fadeOut(LolaMotion.easeOutTween(LolaMotion.ReducedFadeMs))
                    } else {
                        val dir = if (targetState) 1 else -1
                        (slideInHorizontally(LolaMotion.drawerTween(220)) { (it * 0.08f * dir).toInt() } +
                            fadeIn(LolaMotion.easeOutTween(200))) togetherWith
                            (slideOutHorizontally(LolaMotion.drawerTween(180)) { -(it * 0.06f * dir).toInt() } +
                                fadeOut(LolaMotion.easeOutTween(140)))
                    }.using(null)
                },
                label = "onboardingStep",
            ) { isSignedIn ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.graphicsLayer {
                            alpha = copyProgress
                            translationY = (1f - copyProgress) * 10.dp.toPx()
                        },
                    ) {
                        Text(
                            if (isSignedIn) "Set up Gateway" else "Welcome home",
                            style = MaterialTheme.typography.headlineMedium,
                            color = lola.ink,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            if (isSignedIn) "Link Lola's keypad number to create your family bridge."
                            else "Sign in with Google to set up this phone as your family SMS bridge.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = lola.inkSecondary,
                            textAlign = TextAlign.Center,
                        )
                    }

                    AnimatedVisibility(
                        visible = error != null,
                        enter = fadeIn(LolaMotion.easeOutTween(if (reduced) LolaMotion.ReducedFadeMs else 150)),
                        exit = fadeOut(LolaMotion.easeOutTween(if (reduced) LolaMotion.ReducedFadeMs else 110)),
                    ) {
                        Surface(color = lola.coralSoft, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                            Text(
                                displayError,
                                color = lola.coralInk,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            )
                        }
                    }

                    Spacer(Modifier.height(4.dp))

                    Column(
                        modifier = Modifier.fillMaxWidth().graphicsLayer {
                            alpha = actionProgress
                            translationY = (1f - actionProgress) * 10.dp.toPx()
                        },
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        if (!isSignedIn) {
                            if (!configured) {
                                Surface(color = lola.marigoldBubble, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        "Add google-services.json with your Firebase project config to enable Google Sign-In.",
                                        color = lola.marigoldInk,
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    )
                                }
                            }
                            val signInInteraction = remember { MutableInteractionSource() }
                            val canSignIn = configured && !busy
                            Button(
                                onClick = {
                                    tick()
                                    signIn()
                                },
                                enabled = canSignIn,
                                interactionSource = signInInteraction,
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = lola.periwinkle,
                                    contentColor = Color.White,
                                ),
                                modifier = Modifier.fillMaxWidth().height(52.dp)
                                    .pressScale(signInInteraction, pressedScale = 0.97f, enabled = canSignIn),
                            ) {
                                Text(if (busy) "Signing in..." else "Continue with Google", style = MaterialTheme.typography.titleMedium)
                            }
                        } else {
                            SoftTextField(familyName, { familyName = it }, "Family name (e.g. Manalo Family)", Modifier.fillMaxWidth())
                            SoftTextField(seniorName, { seniorName = it }, "Lola's name (e.g. Lola Elena)", Modifier.fillMaxWidth())
                            SoftTextField(
                                value = phone,
                                onValueChange = { phone = it },
                                placeholder = "Lola's mobile number (e.g. 0917 123 4567)",
                                modifier = Modifier.fillMaxWidth(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            )
                            Spacer(Modifier.height(4.dp))
                            val createInteraction = remember { MutableInteractionSource() }
                            val canCreate = !busy && familyName.isNotBlank() && seniorName.isNotBlank() && phone.isNotBlank()
                            Button(
                                onClick = {
                                    tick()
                                    createFamily(familyName, seniorName, phone)
                                },
                                enabled = canCreate,
                                interactionSource = createInteraction,
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = lola.periwinkle,
                                    contentColor = Color.White,
                                ),
                                modifier = Modifier.fillMaxWidth().height(52.dp)
                                    .pressScale(createInteraction, pressedScale = 0.97f, enabled = canCreate),
                            ) {
                                Text(if (busy) "Creating bridge..." else "Create Family Bridge", style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
            Text(
                "No app needed on Lola's keypad phone",
                style = MaterialTheme.typography.labelMedium,
                color = lola.inkSecondary,
                textAlign = TextAlign.Center,
            )
        }
    }
}
