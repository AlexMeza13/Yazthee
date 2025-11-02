package com.example.diceroller

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.diceroller.ui.theme.DiceRollerTheme

class CurrentScoreActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val categoriasHumano = intent.getStringArrayListExtra("categoriasHumano") ?: arrayListOf<String>()
        val puntosHumano = intent.getIntegerArrayListExtra("puntosHumano") ?: arrayListOf<Int>()
        val categoriasBot = intent.getStringArrayListExtra("categoriasBot") ?: arrayListOf<String>()
        val puntosBot = intent.getIntegerArrayListExtra("puntosBot") ?: arrayListOf<Int>()
        val totalHumano = puntosHumano.sum()
        val totalBot = puntosBot.sum()

        setContent {
            DiceRollerTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Marcador Actual", fontSize = 24.sp)

                        Spacer(Modifier.height(16.dp))

                        Text("Jugador 1 - Total: $totalHumano", fontSize = 20.sp)
                        LazyColumn(modifier = Modifier.height(200.dp)) {
                            itemsIndexed(categoriasHumano) { index, categoria ->
                                val puntos = puntosHumano.getOrElse(index) { 0 }
                                Text("$categoria : $puntos pts", fontSize = 18.sp)
                                Spacer(Modifier.height(4.dp))
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        Text("Bot - Total: $totalBot", fontSize = 20.sp)
                        LazyColumn(modifier = Modifier.height(200.dp)) {
                            itemsIndexed(categoriasBot) { index, categoria ->
                                val puntos = puntosBot.getOrElse(index) { 0 }
                                Text("$categoria : $puntos pts", fontSize = 18.sp)
                                Spacer(Modifier.height(4.dp))
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(onClick = { finish() }) {
                            Text("Regresar")
                        }
                    }
                }
            }
        }
    }
}
