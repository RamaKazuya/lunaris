package id.antasari.lunaris.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import kotlin.math.sin
import kotlin.math.PI

@Composable
fun RainbowFooter(words: List<String>, speed: Float = 1f) {
    // gunakan animasi waktu untuk gradien RGB
    val infiniteTransition = rememberInfiniteTransition()

    val t by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2 * PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(5000, easing = LinearEasing) // 5 detik satu siklus penuh
        )
    )

    Row {
        words.forEachIndexed { index, word ->
            // setiap kata punya fase berbeda untuk efek "bergantian"
            val phase = index * 2 * PI.toFloat() / words.size
            val r = ((sin(t + phase) * 0.5f + 0.5f) * 255).toInt()
            val g = ((sin(t + phase + 2f) * 0.5f + 0.5f) * 255).toInt()
            val b = ((sin(t + phase + 4f) * 0.5f + 0.5f) * 255).toInt()

            Text(
                text = "$word ",
                color = Color(r, g, b),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
