package com.water.reminder

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MaterialTheme {
                    Surface(modifier = Modifier.fillMaxSize()) {
                        WaterAppScreen()
                    }
                }
            }
        }
    }
}

@Composable
fun WaterAppScreen() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("water_prefs", Context.MODE_PRIVATE) }
    
    var currentIntake by remember { mutableIntStateOf(prefs.getInt("intake", 0)) }
    val dailyGoal = 2500

    fun addWater(amount: Int) {
        currentIntake += amount
        prefs.edit().putInt("intake", currentIntake).apply()
    }

    fun resetWater() {
        currentIntake = 0
        prefs.edit().putInt("intake", 0).apply()
    }

    val progress = (currentIntake.toFloat() / dailyGoal).coerceIn(0f, 1f)

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "متتبع شرب الماء",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Box(contentAlignment = Alignment.Center) {
            CircularProgressIndicator(
                progress = { progress },
                modifier = Modifier.size(220.dp),
                strokeWidth = 16.dp,
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = "$currentIntake / $dailyGoal مل", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text(text = "${(progress * 100).toInt()}%", fontSize = 18.sp)
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(text = "أضف كمية الماء التي شربتها:", fontSize = 16.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = { addWater(250) }) { Text("كوب (250 مل)") }
                Button(onClick = { addWater(500) }) { Text("قنينة (500 مل)") }
            }
            OutlinedButton(onClick = { resetWater() }) {
                Text("تصفير العداد اليومي")
            }
        }
    }
}
