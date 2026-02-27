package com.magicbump

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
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
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.magicbump.ui.theme.MagicBumpTheme

class TransferActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MagicBumpTheme {
                TransferScreen(intent.getStringExtra("peerName") ?: "Nearby Device")
            }
        }
    }
}

@Composable
private fun TransferScreen(peerName: String) {
    val bridgeAnim = remember { Animatable(0f) }
    var progress by remember { mutableStateOf(0.2f) }

    LaunchedEffect(Unit) {
        bridgeAnim.animateTo(
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(1400, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    listOf(Color(0xFF161D3D), Color(0xFF0A0F1F), Color.Black)
                )
            )
            .padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text("Connected to $peerName", color = Color.White, style = MaterialTheme.typography.headlineSmall)

        Box(modifier = Modifier.fillMaxWidth().height(280.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize().blur(8.dp)) {
                val y = size.height / 2
                val start = Offset(size.width * 0.2f, y)
                val end = Offset(size.width * 0.8f, y)
                drawLine(
                    brush = Brush.horizontalGradient(
                        listOf(Color.Cyan.copy(alpha = 0.2f), Color(0xFF8E7CFF), Color.Cyan.copy(alpha = 0.2f))
                    ),
                    start = start,
                    end = end,
                    strokeWidth = 18f + (bridgeAnim.value * 12f)
                )
            }
            GlowingOrb(Modifier.align(Alignment.CenterStart))
            GlowingOrb(Modifier.align(Alignment.CenterEnd))
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("Transfer", style = MaterialTheme.typography.titleLarge)
                Text("Drag files, contacts, or photos to the orb")
                ProgressRing(progress)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = { progress = (progress + 0.2f).coerceAtMost(1f) }) { Text("Send file") }
                    Button(onClick = { progress = 1f }) { Text("Send contact") }
                }
            }
        }
    }
}

@Composable
private fun GlowingOrb(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(
                Brush.radialGradient(listOf(Color(0xFF7AA8FF), Color(0xFF5E39FF), Color.Transparent))
            )
            .height(88.dp)
            .fillMaxWidth(0.26f)
    )
}

@Composable
private fun ProgressRing(progress: Float) {
    Canvas(Modifier.padding(vertical = 16.dp).height(80.dp).fillMaxWidth()) {
        val radius = size.minDimension * 0.3f
        val center = Offset(size.width / 2f, size.height / 2f)
        drawCircle(Color.DarkGray, radius, center, style = Stroke(10f))
        drawArc(
            color = Color(0xFF67E8F9),
            startAngle = -90f,
            sweepAngle = progress * 360f,
            useCenter = false,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2),
            style = Stroke(width = 12f)
        )
    }
}
