package com.example.diceroller

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.diceroller.ui.theme.DiceRollerTheme
import java.text.SimpleDateFormat
import java.util.*

class ViewTopActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db = AppDatabase.getDatabase(this)
        val dao = db.scoreDao()

        setContent {
            DiceRollerTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    var scores by remember { mutableStateOf(listOf<ScoreTable>()) }

                    LaunchedEffect(Unit) {
                        scores = dao.getAllScores()
                    }

                    Column(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Historial de Duelos A Muerte!", fontSize = 24.sp, fontWeight = FontWeight.Bold)

                        Spacer(modifier = Modifier.height(16.dp))

                        if (scores.isEmpty()) {
                            Text("Todavia no hay partidas registradas :C ")
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                items(scores.chunked(2)) { partida ->
                                    if (partida.size == 2) {
                                        val jugador = partida[0]
                                        val bot = partida[1]
                                        val fecha = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(jugador.fecha))
                                        val ganadorHumano = jugador.puntos > bot.puntos
                                        val ganadorBot = bot.puntos > jugador.puntos

                                        Card(
                                            modifier = Modifier.fillMaxWidth(),
                                            elevation = CardDefaults.cardElevation(4.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Column {
                                                    Text("${jugador.jugador} (${jugador.puntos} pts / ${
                                                            if (ganadorHumano) "Ganador :D" else "Perdedor GG :c "})", fontSize = 18.sp)
                                                    Text("VS", fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 2.dp))

                                                    Text("${bot.jugador} (${bot.puntos} pts / ${
                                                            if (ganadorBot) "Ganador :D" else "Perdedor GG :c "})", fontSize = 18.sp)
                                                }
                                                Text(fecha, fontSize = 14.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(onClick = { finish() }) {
                            Text("Regresar al juego")
                        }

                    }
                }
            }
        }
    }
}

