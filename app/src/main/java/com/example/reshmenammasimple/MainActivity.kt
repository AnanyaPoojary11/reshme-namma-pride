package com.example.reshmenammasimple

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            SericultureApp()
        }
    }
}

data class Batch(
    val name: String,
    val breed: String,
    val date: String
)

@Composable
fun SericultureApp() {

    var temp by remember { mutableStateOf("") }
    var humidity by remember { mutableStateOf("") }
    var stage by remember { mutableStateOf(0) }
    var result by remember { mutableStateOf("Advice will appear here") }

    var batchName by remember { mutableStateOf("") }
    var breed by remember { mutableStateOf("") }

    val batches = remember { mutableStateListOf<Batch>() }

    val stages = listOf(
        "Instar 1",
        "Instar 2",
        "Instar 3",
        "Instar 4",
        "Instar 5"
    )

    val (color, statusText) = getClimateStatus(temp, humidity)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF1F8E9))
            .padding(8.dp),

        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {

        // ================= HEADER =================

        item {

            Card(
                modifier = Modifier.fillMaxWidth(),

                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF2E7D32)
                ),

                shape = RoundedCornerShape(12.dp)
            ) {

                Column(
                    modifier = Modifier.padding(10.dp)
                ) {

                    Text(
                        text = "🌿 Reshme-Namma Pride",
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge
                    )

                    Text(
                        text = "Smart Sericulture Monitoring",
                        color = Color.White,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        // ================= BATCH TRACKER =================

        item {

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(3.dp)
            ) {

                Column(
                    modifier = Modifier.padding(8.dp)
                ) {

                    Text(
                        text = "📦 Batch Tracker",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    OutlinedTextField(
                        value = batchName,
                        onValueChange = { batchName = it },
                        label = { Text("Batch Name") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    OutlinedTextField(
                        value = breed,
                        onValueChange = { breed = it },
                        label = { Text("Breed") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = {

                            val date = SimpleDateFormat(
                                "dd/MM/yyyy",
                                Locale.getDefault()
                            ).format(Date())

                            if (batchName.isNotBlank() &&
                                breed.isNotBlank()
                            ) {

                                batches.add(
                                    Batch(
                                        batchName,
                                        breed,
                                        date
                                    )
                                )

                                batchName = ""
                                breed = ""
                            }
                        },

                        modifier = Modifier.fillMaxWidth(),

                        shape = RoundedCornerShape(10.dp)

                    ) {

                        Text("Start Batch")
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // ================= SHOW SAVED BATCH =================

                    if (batches.isNotEmpty()) {

                        batches.takeLast(1).forEach { batch ->

                            Card(
                                modifier = Modifier.fillMaxWidth(),

                                colors = CardDefaults.cardColors(
                                    containerColor = Color(0xFFE8F5E9)
                                )
                            ) {

                                Text(
                                    text =
                                        "📦 ${batch.name} | ${batch.breed} | ${batch.date}",

                                    modifier = Modifier.padding(8.dp),

                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }
        }

        // ================= CLIMATE ENTRY =================

        item {

            Card(
                modifier = Modifier.fillMaxWidth(),

                shape = RoundedCornerShape(12.dp),

                elevation = CardDefaults.cardElevation(3.dp)
            ) {

                Column(
                    modifier = Modifier.padding(8.dp)
                ) {

                    Text(
                        text = "🌡 Climate Monitoring",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    OutlinedTextField(
                        value = temp,
                        onValueChange = { temp = it },

                        label = { Text("🌡 Temperature") },

                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    OutlinedTextField(
                        value = humidity,
                        onValueChange = { humidity = it },

                        label = { Text("💧 Humidity") },

                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "🐛 Instar Stage",
                        style = MaterialTheme.typography.titleSmall
                    )

                    stages.forEachIndexed { index, text ->

                        Row {

                            RadioButton(
                                selected = stage == index,
                                onClick = { stage = index }
                            )

                            Text(text)
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = {

                            val t = temp.toDoubleOrNull()
                            val h = humidity.toDoubleOrNull()

                            if (t == null || h == null) {

                                result = "Enter valid values"
                                return@Button
                            }

                            if (t < 10 || t > 45) {

                                result = "Temperature out of range!"
                                return@Button
                            }

                            result = when (stage) {

                                0 -> checkClimate(t, h, 26.0, 85.0)

                                1 -> checkClimate(t, h, 25.0, 80.0)

                                2 -> checkClimate(t, h, 24.0, 75.0)

                                3 -> checkClimate(t, h, 23.0, 70.0)

                                else -> checkClimate(
                                    t,
                                    h,
                                    22.0,
                                    65.0
                                )
                            }

                        },

                        modifier = Modifier.fillMaxWidth(),

                        shape = RoundedCornerShape(10.dp)

                    ) {

                        Text("Get Advice")
                    }
                }
            }
        }

        // ================= STATUS + ADVICE =================

        item {

            Row(
                modifier = Modifier.fillMaxWidth()
            ) {

                // ===== STATUS CARD =====

                Card(
                    modifier = Modifier.weight(0.8f),

                    colors = CardDefaults.cardColors(
                        containerColor = color
                    ),

                    shape = RoundedCornerShape(12.dp)
                ) {

                    Column(
                        modifier = Modifier.padding(8.dp)
                    ) {

                        Text(
                            text = "📊 Status",
                            color = Color.White,
                            style = MaterialTheme.typography.bodyMedium
                        )

                        Text(
                            text = statusText,
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }

                Spacer(modifier = Modifier.width(4.dp))

                // ===== ADVICE CARD =====

                Card(
                    modifier = Modifier.weight(1.2f),

                    shape = RoundedCornerShape(12.dp)
                ) {

                    Column(
                        modifier = Modifier.padding(8.dp)
                    ) {

                        Text(
                            text = "⚠ Advice",
                            style = MaterialTheme.typography.bodyMedium
                        )

                        Text(
                            text = result,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}

// ================= CLIMATE LOGIC =================

fun checkClimate(
    temp: Double,
    humidity: Double,
    idealTemp: Double,
    idealHumidity: Double
): String {

    return if (temp > idealTemp + 2) {

        "Temp high! Open windows."

    } else if (temp < idealTemp - 2) {

        "Temp low! Maintain warmth."

    } else if (humidity < idealHumidity - 5) {

        "Humidity low! Spray water."

    } else if (humidity > idealHumidity + 5) {

        "Humidity high! Reduce moisture."

    } else {

        "Perfect conditions 👍"
    }
}

// ================= STATUS =================

fun getClimateStatus(
    temp: String,
    humidity: String
): Pair<Color, String> {

    val t = temp.toDoubleOrNull()
    val h = humidity.toDoubleOrNull()

    if (t == null || h == null) {

        return Pair(Color.Gray, "NO DATA")
    }

    return when {

        t in 22.0..28.0 &&
                h in 65.0..85.0 ->

            Pair(
                Color(0xFF2E7D32),
                "SAFE"
            )

        t in 18.0..32.0 &&
                h in 50.0..90.0 ->

            Pair(
                Color(0xFFF9A825),
                "CAUTION"
            )

        else ->

            Pair(
                Color(0xFFC62828),
                "DANGER"
            )
    }
}