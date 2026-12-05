package com.example.twentydimensions

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                WorldClockApp()
            }
        }
    }
}

private data class CityZone(
    val city: String,
    val country: String,
    val zoneId: String,
    val emoji: String
)

private val popularZones = listOf(
    CityZone("New York", "United States", "America/New_York", "🇺🇸"),
    CityZone("Los Angeles", "United States", "America/Los_Angeles", "🇺🇸"),
    CityZone("Chicago", "United States", "America/Chicago", "🇺🇸"),
    CityZone("Toronto", "Canada", "America/Toronto", "🇨🇦"),
    CityZone("Mexico City", "Mexico", "America/Mexico_City", "🇲🇽"),
    CityZone("São Paulo", "Brazil", "America/Sao_Paulo", "🇧🇷"),
    CityZone("London", "United Kingdom", "Europe/London", "🇬🇧"),
    CityZone("Paris", "France", "Europe/Paris", "🇫🇷"),
    CityZone("Berlin", "Germany", "Europe/Berlin", "🇩🇪"),
    CityZone("Istanbul", "Türkiye", "Europe/Istanbul", "🇹🇷"),
    CityZone("Dubai", "United Arab Emirates", "Asia/Dubai", "🇦🇪"),
    CityZone("Mumbai", "India", "Asia/Kolkata", "🇮🇳"),
    CityZone("Bangkok", "Thailand", "Asia/Bangkok", "🇹🇭"),
    CityZone("Singapore", "Singapore", "Asia/Singapore", "🇸🇬"),
    CityZone("Hong Kong", "China", "Asia/Hong_Kong", "🇭🇰"),
    CityZone("Tokyo", "Japan", "Asia/Tokyo", "🇯🇵"),
    CityZone("Seoul", "South Korea", "Asia/Seoul", "🇰🇷"),
    CityZone("Sydney", "Australia", "Australia/Sydney", "🇦🇺"),
    CityZone("Auckland", "New Zealand", "Pacific/Auckland", "🇳🇿"),
    CityZone("UTC", "Coordinated Universal Time", "UTC", "🌐")
)

@Composable
private fun WorldClockApp() {
    var now by remember { mutableStateOf(ZonedDateTime.now()) }
    var is24Hour by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }
    val selectedZones = remember {
        mutableStateListOf("America/New_York", "Europe/London", "Asia/Tokyo", "Australia/Sydney")
    }

    LaunchedEffect(Unit) {
        while (true) {
            now = ZonedDateTime.now()
            delay(1_000)
        }
    }

    val timePattern = if (is24Hour) "HH:mm:ss" else "h:mm:ss a"
    val timeFormatter = remember(timePattern) { DateTimeFormatter.ofPattern(timePattern, Locale.getDefault()) }
    val dateFormatter = remember { DateTimeFormatter.ofPattern("EEEE, MMMM d", Locale.getDefault()) }
    val localTime = now.withZoneSameInstant(ZoneId.systemDefault())

    Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF0B1020)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF152044), Color(0xFF0B1020), Color(0xFF101729))
                    )
                )
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            Text("WORLD CLOCK", color = Color(0xFF9CAFD8), fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Spacer(Modifier.height(8.dp))
            Text("Time, everywhere.", color = Color.White, fontSize = 29.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(22.dp))

            LocalClockCard(localTime, timeFormatter, dateFormatter)

            Spacer(Modifier.height(26.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Your cities", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("All updating live", color = Color(0xFF9CAFD8), fontSize = 13.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("24h", color = if (is24Hour) Color.White else Color(0xFF9CAFD8), fontSize = 13.sp)
                    Switch(checked = is24Hour, onCheckedChange = { is24Hour = it }, modifier = Modifier.padding(start = 4.dp))
                }
            }
            Spacer(Modifier.height(12.dp))

            selectedZones.toList().forEach { zoneId ->
                val cityZone = popularZones.firstOrNull { it.zoneId == zoneId }
                    ?: CityZone(zoneId.substringAfterLast('/').replace('_', ' '), zoneId, zoneId, "🌐")
                val cityTime = now.withZoneSameInstant(ZoneId.of(zoneId))
                CityClockCard(
                    city = cityZone,
                    time = cityTime,
                    timeFormatter = timeFormatter,
                    dateFormatter = dateFormatter,
                    onRemove = { selectedZones.remove(zoneId) }
                )
                Spacer(Modifier.height(10.dp))
            }

            Button(
                onClick = { showAddDialog = true },
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF93B5FF), contentColor = Color(0xFF101729))
            ) {
                Text("＋   Add a city", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            Spacer(Modifier.height(18.dp))
            Text(
                "Time zones update automatically, including daylight-saving changes.",
                color = Color(0xFF8391B1), fontSize = 12.sp, modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }

    if (showAddDialog) {
        val available = popularZones.filterNot { it.zoneId in selectedZones }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = Color(0xFF19233D),
            title = { Text("Add a city", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                if (available.isEmpty()) {
                    Text("All suggested cities are already on your clock.", color = Color(0xFFB7C3DD))
                } else {
                    LazyColumn(modifier = Modifier.height(360.dp)) {
                        items(available, key = { it.zoneId }) { city ->
                            TextButton(
                                onClick = {
                                    selectedZones.add(city.zoneId)
                                    showAddDialog = false
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(city.emoji, fontSize = 20.sp)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.Start) {
                                    Text(city.city, color = Color.White, fontWeight = FontWeight.SemiBold)
                                    Text(city.country, color = Color(0xFF9CAFD8), fontSize = 12.sp)
                                }
                                Text("＋", color = Color(0xFF93B5FF), fontSize = 20.sp)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Done", color = Color(0xFF93B5FF)) }
            }
        )
    }
}

@Composable
private fun LocalClockCard(
    time: ZonedDateTime,
    timeFormatter: DateTimeFormatter,
    dateFormatter: DateTimeFormatter
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF6D8FFF))
    ) {
        Column(modifier = Modifier.padding(22.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("📍", fontSize = 18.sp)
                Spacer(Modifier.width(8.dp))
                Column {
                    Text("YOUR LOCAL TIME", color = Color(0xFFE6ECFF), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                    Text(ZoneId.systemDefault().id.replace('_', ' '), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.weight(1f))
                Text("LOCAL", color = Color(0xFFE6ECFF), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            }
            Spacer(Modifier.height(22.dp))
            Text(time.format(timeFormatter), color = Color.White, fontSize = 42.sp, fontWeight = FontWeight.Light, letterSpacing = (-1).sp, maxLines = 1)
            Spacer(Modifier.height(4.dp))
            Text(time.format(dateFormatter), color = Color(0xFFE6ECFF), fontSize = 14.sp)
        }
    }
}

@Composable
private fun CityClockCard(
    city: CityZone,
    time: ZonedDateTime,
    timeFormatter: DateTimeFormatter,
    dateFormatter: DateTimeFormatter,
    onRemove: () -> Unit
) {
    val offset = time.zone.rules.getOffset(time.toInstant()).id.let { if (it == "Z") "UTC" else "UTC$it" }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF17213A))
    ) {
        Column(modifier = Modifier.padding(horizontal = 17.dp, vertical = 15.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(modifier = Modifier.size(42.dp), shape = CircleShape, color = Color(0xFF263657)) {
                    androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                        Text(city.emoji, fontSize = 20.sp)
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(city.city, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text(city.country, color = Color(0xFF9CAFD8), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(time.format(timeFormatter), color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Medium, maxLines = 1)
                    Text(offset, color = Color(0xFF9CAFD8), fontSize = 11.sp)
                }
            }
            Spacer(Modifier.height(12.dp))
            Divider(color = Color(0xFF2A3651), thickness = 1.dp)
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(time.format(dateFormatter), color = Color(0xFFB7C3DD), fontSize = 12.sp)
                TextButton(onClick = onRemove) {
                    Text("Remove", color = Color(0xFFFF9EAA), fontSize = 12.sp)
                }
            }
        }
    }
}
