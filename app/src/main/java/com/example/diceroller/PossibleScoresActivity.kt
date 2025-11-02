package com.example.diceroller

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.diceroller.ui.theme.DiceRollerTheme
import kotlin.random.Random

class PossibleScoresActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val dados = intent.getIntegerArrayListExtra("dados") ?: arrayListOf(1,1,1,1,1)
        val usadas = intent.getStringArrayListExtra("usadas") ?: arrayListOf()
        val posibles = calcularPuntuacionesPosibles(dados)

        setContent {
            DiceRollerTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    Column(modifier = Modifier.fillMaxSize().padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "Elige una combinacion", fontSize = 22.sp, modifier = Modifier.align(Alignment.CenterHorizontally))

                        Spacer(Modifier.height(16.dp))

                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(posibles.toList()) { (categoria, puntos) ->
                                val deshabilitado = categoria in usadas
                                Card(modifier = Modifier.fillMaxWidth().clickable(enabled = !deshabilitado) {
                                            val data = Intent().apply {
                                                putExtra("categoria", categoria)
                                                putExtra("puntos", puntos)
                                            }
                                            setResult(Activity.RESULT_OK, data)
                                            finish()
                                        },
                                    elevation = CardDefaults.cardElevation(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        val textoCategoria = if (categoria in usadas) "$categoria (Usado)" else categoria
                                        Text(textoCategoria, fontSize = 18.sp)
                                        Text("$puntos pts", fontSize = 18.sp)
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        Button(onClick = {
                            val modoTryhard = Random.nextBoolean()
                            val categoriasDisponibles = posibles.filter { it.key !in usadas }
                            val seleccionBot = if (modoTryhard) {
                                categoriasDisponibles.maxByOrNull { it.value }!!
                            } else {
                                val lista = categoriasDisponibles.entries.toList()
                                lista.random()
                            }
                            val data = Intent().apply {
                                putExtra("categoria", seleccionBot.key)
                                putExtra("puntos", seleccionBot.value)
                                putExtra("esBot", true)
                            }
                            setResult(Activity.RESULT_OK, data)
                            finish()
                        }) {
                            Text("Bot juega su turno")
                        }
                    }
                }
            }
        }
    }

    private fun calcularPuntuacionesPosibles(dados: List<Int>): Map<String, Int> {
        val mapa = mutableMapOf<String, Int>()
        val conteo = IntArray(7)
        dados.forEach { conteo[it]++ }

        for (i in 1..6) {
            mapa["$i"] = conteo[i] * i
        }

        mapa["Three of a Kind"] = if (conteo.any { it >= 3 }) dados.sum() else 0
        mapa["Four of a Kind"] = if (conteo.any { it >= 4 }) dados.sum() else 0
        mapa["Full House"] = if (conteo.contains(3) && conteo.contains(2)) 25 else 0

        val setDados = dados.toSet()

        mapa["Small Straight"] = if (
            setOf(1,2,3,4).all { it in setDados } ||
            setOf(2,3,4,5).all { it in setDados } ||
            setOf(3,4,5,6).all { it in setDados }
        ) 30 else 0
        mapa["Large Straight"] = if (
            setOf(1,2,3,4,5).all { it in setDados } ||
            setOf(2,3,4,5,6).all { it in setDados }
        ) 40 else 0
        mapa["Yahtzee"] = if (conteo.any { it == 5 }) 50 else 0
        mapa["Chance"] = dados.sum()

        return mapa
    }
}

