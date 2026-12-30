package com.example.spotdifference

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.sqrt

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SpotDifferenceApp() }
    }
}

private val targets = listOf(
    Offset(.18f, .23f),
    Offset(.77f, .20f),
    Offset(.50f, .53f),
    Offset(.22f, .79f),
    Offset(.82f, .78f)
)

@Composable
fun SpotDifferenceApp() {
    var found by remember { mutableStateOf(setOf<Int>()) }
    var message by remember { mutableStateOf("Знайди 5 відмінностей на малюнках.") }
    val done = found.size == targets.size

    MaterialTheme(colorScheme = lightColorScheme(
        primary = Color(0xFF286B53),
        secondary = Color(0xFFFFB84D),
        background = Color(0xFFF4F7F3)
    )) {
        Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFFF4F7F3)) {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("ЗНАЙДИ ВІДМІННОСТІ", fontSize = 23.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF205640))
                Spacer(Modifier.height(6.dp))
                Text("Уважно порівняй два малюнки", color = Color(0xFF52645A), fontSize = 14.sp)
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Знайдено:", fontWeight = FontWeight.SemiBold)
                    repeat(5) { i ->
                        Box(
                            Modifier.size(28.dp).background(
                                if (i in found) Color(0xFF2F8B65) else Color(0xFFDCE5DE),
                                RoundedCornerShape(50)
                            ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(if (i in found) "✓" else "${i + 1}", color = if (i in found) Color.White else Color(0xFF627267), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SceneCard("МАЛЮНОК А", false, found, Modifier.weight(1f)) { x, y -> handleTap(x, y, found) { found = it; message = if (it.size == 5) "Чудово! Ти знайшов усі відмінності!" else "Правильно! Так тримати." } }
                    SceneCard("МАЛЮНОК Б", true, found, Modifier.weight(1f)) { x, y -> handleTap(x, y, found) { found = it; message = if (it.size == 5) "Чудово! Ти знайшов усі відмінності!" else "Правильно! Так тримати." } }
                }
                Spacer(Modifier.height(14.dp))
                Text(message, color = if (done) Color(0xFF1D7650) else Color(0xFF42564A), fontWeight = FontWeight.SemiBold)
                if (done) {
                    Spacer(Modifier.height(6.dp))
                    Text("Рівень пройдено 🎉", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1D7650))
                }
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = { found = emptySet(); message = "Знайди 5 відмінностей на малюнках." },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF286B53)),
                    shape = RoundedCornerShape(14.dp)
                ) { Text("Почати заново") }
                Spacer(Modifier.height(12.dp))
                Text("Підказка: натискай на місце, де малюнки відрізняються.", fontSize = 12.sp, color = Color.Gray)
            }
        }
    }
}

private fun handleTap(
    x: Float,
    y: Float,
    current: Set<Int>,
    update: (Set<Int>) -> Unit
) {
    val hit = targets.indices.firstOrNull { i ->
        val dx = x - targets[i].x
        val dy = y - targets[i].y
        sqrt(dx * dx + dy * dy) < .105f
    }
    if (hit != null && hit !in current) update(current + hit)
}

@Composable
private fun SceneCard(
    title: String,
    isRight: Boolean,
    found: Set<Int>,
    modifier: Modifier = Modifier,
    onTap: (Float, Float) -> Unit
) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF52645A))
        Spacer(Modifier.height(6.dp))
        Canvas(
            Modifier.fillMaxWidth().aspectRatio(.78f)
                .border(2.dp, Color(0xFFD5E0D7), RoundedCornerShape(12.dp))
                .pointerInput(found) {
                    detectTapGestures { p ->
                        onTap((p.x / size.width).coerceIn(0f, 1f), (p.y / size.height).coerceIn(0f, 1f))
                    }
                }
        ) {
            val w = size.width
            val h = size.height
            fun pt(x: Float, y: Float) = Offset(x * w, y * h)
            drawRect(Color(0xFFBFE5F2))
            drawRect(Color(0xFF8BCB7B), topLeft = Offset(0f, h * .62f), size = Size(w, h * .38f))
            // Sun: one picture has a small cloud over it.
            drawCircle(Color(0xFFFFD45C), w * .095f, pt(if (isRight) .79f else .77f, .17f))
            if (isRight) {
                drawCircle(Color(0xFFF7FBFC), w * .07f, pt(.78f, .12f))
                drawCircle(Color(0xFFF7FBFC), w * .055f, pt(.84f, .14f))
            }
            // Clouds
            drawCircle(Color.White, w * .055f, pt(.18f, .13f))
            drawCircle(Color.White, w * .07f, pt(.24f, .13f))
            drawCircle(Color.White, w * .05f, pt(.29f, .14f))
            // Distant hills
            drawCircle(Color(0xFF78B978), w * .22f, pt(.05f, .63f))
            drawCircle(Color(0xFF6EAD70), w * .25f, pt(.94f, .64f))
            // House
            drawRect(Color(0xFFFFE6B8), topLeft = pt(.34f, .40f), size = Size(w * .34f, h * .28f))
            val roof = Path().apply {
                moveTo(w * .29f, h * .42f); lineTo(w * .51f, h * (if (isRight) .28f else .33f)); lineTo(w * .73f, h * .42f); close()
            }
            drawPath(roof, Color(0xFFB85D4C))
            drawRect(Color(0xFF8B5A3C), topLeft = pt(.47f, .53f), size = Size(w * .09f, h * .15f))
            drawRect(Color(0xFF8FD0E8), topLeft = pt(.37f, .47f), size = Size(w * .075f, h * .075f))
            drawRect(Color(0xFF8FD0E8), topLeft = pt(.59f, .47f), size = Size(w * .075f, h * .075f))
            // Tree on left
            drawRect(Color(0xFF805437), topLeft = pt(.10f, .43f), size = Size(w * .055f, h * .23f))
            drawCircle(Color(0xFF2F8B57), w * .13f, pt(.13f, .39f))
            drawCircle(Color(0xFF3C9A5E), w * .105f, pt(.07f, .44f))
            // Fence: missing one section in picture B
            for (i in 0..4) {
                if (!(isRight && i == 2)) {
                    drawRect(Color(0xFFE8D3A2), topLeft = pt(.08f + i * .18f, .72f), size = Size(w * .025f, h * .13f))
                }
            }
            drawRect(Color(0xFFE8D3A2), topLeft = pt(.07f, .75f), size = Size(w * .76f, h * .025f))
            // Flowers; one flower is a different color in B
            val flowerColor = if (isRight) Color(0xFF9B5CC7) else Color(0xFFE85D75)
            drawCircle(flowerColor, w * .035f, pt(.22f, .83f))
            drawCircle(Color(0xFFFFE36E), w * .018f, pt(.22f, .83f))
            drawRect(Color(0xFF367D43), topLeft = pt(.21f, .84f), size = Size(w * .018f, h * .10f))
            // Small pond appears only in B
            if (isRight) drawOval(Color(0xFF63B9D5), topLeft = pt(.70f, .84f), size = Size(w * .23f, h * .09f))
            // Mark found spots in both panels.
            found.forEach { i ->
                val t = targets[i]
                drawCircle(Color(0xFF168B58), radius = w * .055f, center = pt(t.x, t.y), style = Stroke(width = w * .012f))
                drawCircle(Color(0xFF168B58).copy(alpha = .18f), radius = w * .055f, center = pt(t.x, t.y))
            }
        }
    }
}
