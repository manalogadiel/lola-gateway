package dev.lolagateway.ui.loading

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import dev.lolagateway.R
import dev.lolagateway.ui.theme.LocalLolaColors
import dev.lolagateway.ui.theme.LocalReducedMotion
import dev.lolagateway.ui.theme.LolaMotion

private val LavenderStage = Color(0xFFE9EAFC)

@Composable
fun LoadingScreen() {
    val lola = LocalLolaColors.current
    val reduced = LocalReducedMotion.current
    val bg = if (lola.dark) Color(0xFF110F1B) else LavenderStage
    val titleColor = if (lola.dark) Color(0xFFF5F3FA) else Color(0xFF1A1826)
    val subColor = if (lola.dark) Color(0xFFABA5C2) else Color(0xFF565273)

    var peeked by remember { mutableStateOf(reduced) }
    LaunchedEffect(Unit) { peeked = true }
    val peekProgress by animateFloatAsState(
        targetValue = if (peeked) 1f else 0f,
        animationSpec = if (reduced) snap() else LolaMotion.easeOutTween(260),
        label = "lolaPeek",
    )

    Column(
        Modifier.fillMaxSize().background(bg),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(
            Modifier.padding(top = 96.dp, start = 24.dp, end = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(42.dp),
                strokeWidth = 4.dp,
                color = lola.periwinkle,
                trackColor = lola.periwinkle.copy(alpha = 0.22f),
            )
            Spacer(Modifier.height(4.dp))
            Text("Connecting to family", style = MaterialTheme.typography.headlineMedium, color = titleColor)
            Text("Checking for new texts from Lola...", style = MaterialTheme.typography.bodyMedium, color = subColor)
        }

        Box(
            modifier = Modifier.fillMaxWidth()
                .clip(if (lola.dark) RoundedCornerShape(topStart = 120.dp, topEnd = 120.dp) else RoundedCornerShape(0.dp))
                .background(LavenderStage),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Image(
                painter = painterResource(R.drawable.lola_peeking),
                contentDescription = "Cute Lola peeking up",
                modifier = Modifier.fillMaxWidth().height(290.dp).graphicsLayer {
                    alpha = 0.6f + 0.4f * peekProgress
                    translationY = (1f - peekProgress) * 20.dp.toPx()
                },
                contentScale = ContentScale.Crop,
                alignment = Alignment.BottomCenter,
            )
        }
    }
}
