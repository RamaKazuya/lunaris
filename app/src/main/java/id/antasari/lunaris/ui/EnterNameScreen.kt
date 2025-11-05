package id.antasari.lunaris.ui

import android.widget.Toast
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import id.antasari.lunaris.R

@Composable
fun EnterNameScreen(navController: NavController) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }

    // Warna gradasi "Selamat Datang"
    val colors = listOf(Color.Red, Color.Yellow, Color(0xFFFFD700), Color.Black)
    val infiniteTransition = rememberInfiniteTransition()
    val colorProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = colors.size.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4000, easing = LinearEasing)
        )
    )
    val topTextColor = lerpColorSequence(colors, colorProgress)

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {

                // Selamat Datang di atas kiri, tanpa background dan shadow
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Selamat Datang",
                        color = topTextColor,
                        style = MaterialTheme.typography.headlineMedium
                    )
                }

                // Logo aplikasi
                Image(
                    painter = painterResource(id = R.drawable.a),
                    contentDescription = "Logo App",
                    modifier = Modifier.size(200.dp)
                )

                Spacer(modifier = Modifier.height(40.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Masukkan nama Anda") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            navController.navigate("$ROUTE_LIST?user=$name") {
                                popUpTo("enter_name") { inclusive = true }
                            }
                        } else {
                            Toast.makeText(context, "Nama tidak boleh kosong", Toast.LENGTH_SHORT)
                                .show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text("Lanjut")
                }
            }

            // Footer animasi RGB halus di paling bawah
            RainbowFooter(words = listOf("Powered", "by", "Lunaris", "✨"))
        }
    }
}

// Fungsi interpolasi warna antar list
fun lerpColorSequence(colors: List<Color>, fraction: Float): Color {
    val count = colors.size
    val startIndex = fraction.toInt() % count
    val endIndex = (startIndex + 1) % count
    val localFraction = fraction - fraction.toInt()
    return lerp(colors[startIndex], colors[endIndex], localFraction)
}

// Fungsi interpolasi linear antar dua warna
fun lerp(start: Color, end: Color, fraction: Float): Color {
    val r = start.red + (end.red - start.red) * fraction
    val g = start.green + (end.green - start.green) * fraction
    val b = start.blue + (end.blue - start.blue) * fraction
    val a = start.alpha + (end.alpha - start.alpha) * fraction
    return Color(r, g, b, a)
}
