package com.example.diceroller

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.diceroller.ui.theme.DiceRollerTheme
import kotlinx.coroutines.*
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    private val REQUEST_POSSIBLE_SCORE = 1
    var rondaActual by mutableStateOf(1)
    var tiroActual by mutableStateOf(0)
    var jugadorActual by mutableStateOf("Jugador 1")
    var dados by mutableStateOf(List(5) { 1 })
    var dadosSelec by mutableStateOf(List(5) { false })
    val usadasJugador = mutableStateListOf<String>()
    val usadasBot = mutableStateListOf<String>()
    var puntosJugador by mutableStateOf(0)
    var puntajeBot by mutableStateOf(0)
    val puntosCategoriaJugador = mutableMapOf<String, Int>()
    val puntosCategoriaBot = mutableMapOf<String, Int>()
    var showDialog by mutableStateOf(false)
    var mensajeGanador by mutableStateOf("")

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("rondaActual", rondaActual)
        outState.putInt("tiroActual", tiroActual)
        outState.putString("jugadorActual", jugadorActual)
        outState.putIntegerArrayList("dados", ArrayList(dados))
        outState.putBooleanArray("dadosSelec", dadosSelec.toBooleanArray())
        outState.putInt("puntosJugador", puntosJugador)
        outState.putInt("puntajeBot", puntajeBot)
        outState.putStringArrayList("usadasJugador", ArrayList(usadasJugador))
        outState.putStringArrayList("usadasBot", ArrayList(usadasBot))
        outState.putSerializable("puntosCategoriaJugador", HashMap(puntosCategoriaJugador))
        outState.putSerializable("puntosCategoriaBot", HashMap(puntosCategoriaBot))
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
        rondaActual = savedInstanceState.getInt("rondaActual", 1)
        tiroActual = savedInstanceState.getInt("tiroActual", 0)
        jugadorActual = savedInstanceState.getString("jugadorActual", "Jugador 1")!!
        dados = savedInstanceState.getIntegerArrayList("dados")?.toList() ?: List(5) { 1 }
        dadosSelec = savedInstanceState.getBooleanArray("dadosSelec")
            ?.toList() ?: List(5) { false }
        puntosJugador = savedInstanceState.getInt("puntosJugador", 0)
        puntajeBot = savedInstanceState.getInt("puntajeBot", 0)
        usadasJugador.clear()
        usadasJugador.addAll(savedInstanceState.getStringArrayList("usadasJugador") ?: listOf())
        usadasBot.clear()
        usadasBot.addAll(savedInstanceState.getStringArrayList("usadasBot") ?: listOf())

        val humanoMap =
            savedInstanceState.getSerializable("puntosCategoriaJugador") as? HashMap<String, Int>
        val botMap =
            savedInstanceState.getSerializable("puntosCategoriaBot") as? HashMap<String, Int>

        puntosCategoriaJugador.clear()
        if (humanoMap != null) puntosCategoriaJugador.putAll(humanoMap)

        puntosCategoriaBot.clear()
        if (botMap != null) puntosCategoriaBot.putAll(botMap)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DiceRollerTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    MainScreen()
                }
            }
        }
    }
    private fun turnoBot() {
        jugadorActual = "Bot"
        CoroutineScope(Dispatchers.Main).launch {
            delay(1000)
            var tiroBot = 1
            var dadosBot = List(5) { (1..6).random() }
            var dadosBotSeleccionados = List(5) { false }
            val modoTryhard = Random.nextBoolean()

            while (tiroBot <= 3) {
                if (modoTryhard) {
                    var maxValor = dadosBot[0]
                    for (i in 1 until dadosBot.size) {
                        if (dadosBot[i] > maxValor) {
                            maxValor = dadosBot[i]
                        }
                    }
                    val tempSeleccion = mutableListOf<Boolean>()
                    for (i in 0 until dadosBot.size) {
                        tempSeleccion.add(dadosBot[i] >= maxValor)
                    }
                    dadosBotSeleccionados = tempSeleccion
                } else {
                    val tempSeleccion = mutableListOf<Boolean>()
                    for (i in 0 until dadosBot.size) {
                        tempSeleccion.add(Random.nextBoolean())
                    }
                    dadosBotSeleccionados = tempSeleccion
                }
                dadosBot = dadosBot.mapIndexed { index, valor ->
                    if (!dadosBotSeleccionados[index]) (1..6).random() else valor
                }
                tiroBot++
            }

            val posibles = calcularPuntuacionesPosibles(dadosBot)
            val disponibles = posibles.filter { it.key !in usadasBot }
            val (categoriaBot, puntosBot) = if (modoTryhard) {
                disponibles.maxByOrNull { it.value }!!
            } else {
                val lista = disponibles.entries.toList()
                lista[Random.nextInt(lista.size)]
            }
            usadasBot.add(categoriaBot)
            puntajeBot += puntosBot
            puntosCategoriaBot[categoriaBot] = puntosBot
            dados = List(5) { 1 }
            dadosSelec = List(5) { false }
            tiroActual = 0
            jugadorActual = "Jugador 1"
            rondaActual++

            if (rondaActual > 13) {
                val ganador = when {
                    puntosJugador > puntajeBot -> "Ganaste, Arriba Los Humanos Las Maquinas Apestan"
                    puntajeBot > puntosJugador -> "Gano La Maquina, Ahora Podria Dominar al Mundo :0 "
                    else -> "Empate :0"
                }
                mensajeGanador = ganador
                showDialog = true
                guardarPuntajes()
            }
        }
    }

    private fun reiniciarJuego() {
        rondaActual = 1
        tiroActual = 0
        jugadorActual = "Jugador 1"
        dados = List(5) { 1 }
        dadosSelec = List(5) { false }
        usadasJugador.clear()
        usadasBot.clear()
        puntosJugador = 0
        puntajeBot = 0
        puntosCategoriaJugador.clear()
        puntosCategoriaBot.clear()
    }
    @Composable
    fun MainScreen() {
        val scrollState= rememberScrollState()
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(scrollState).padding(55.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.logo2),
                contentDescription = "Logo del juego",
                modifier = Modifier.size(100.dp)
            )
            Spacer(Modifier.height(16.dp))
            Text("Ronda $rondaActual de 13", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text("Tiro $tiroActual de 3", fontSize = 18.sp)
            Text("Turno de: $jugadorActual", fontSize = 18.sp)
            Spacer(Modifier.height(24.dp))

            Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                for (i in 0 until 2) {
                    val index = i
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        val diceImage = when (dados[index]) {
                            1 -> R.drawable.dice_1
                            2 -> R.drawable.dice_2
                            3 -> R.drawable.dice_3
                            4 -> R.drawable.dice_4
                            5 -> R.drawable.dice_5
                            else -> R.drawable.dice_6
                        }
                        Image(painter = painterResource(id = diceImage),
                            contentDescription = "Dado ${index + 1}",
                            modifier = Modifier.size(64.dp)
                        )
                        Checkbox(
                            checked = dadosSelec[index],
                            onCheckedChange = { checked ->
                                if (tiroActual > 0 && jugadorActual == "Jugador 1") {
                                    dadosSelec = dadosSelec.toMutableList().also { it[index] = checked }
                                }
                            },
                            enabled = tiroActual > 0 && jugadorActual == "Jugador 1"
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                }
            }

            Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                val index = 2
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    val diceImage = when (dados[index]) {
                        1 -> R.drawable.dice_1
                        2 -> R.drawable.dice_2
                        3 -> R.drawable.dice_3
                        4 -> R.drawable.dice_4
                        5 -> R.drawable.dice_5
                        else -> R.drawable.dice_6
                    }
                    Image(painter = painterResource(id = diceImage),
                        contentDescription = "Dado ${index + 1}",
                        modifier = Modifier.size(64.dp)
                    )
                    Checkbox(
                        checked = dadosSelec[index],
                        onCheckedChange = { checked ->
                            if (tiroActual > 0 && jugadorActual == "Jugador 1") {
                                dadosSelec = dadosSelec.toMutableList().also { it[index] = checked }
                            }
                        },
                        enabled = tiroActual > 0 && jugadorActual == "Jugador 1"
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                for (i in 3 until 5) {
                    val index = i
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        val diceImage = when (dados[index]) {
                            1 -> R.drawable.dice_1
                            2 -> R.drawable.dice_2
                            3 -> R.drawable.dice_3
                            4 -> R.drawable.dice_4
                            5 -> R.drawable.dice_5
                            else -> R.drawable.dice_6
                        }
                        Image(painter = painterResource(id = diceImage),
                            contentDescription = "Dado ${index + 1}",
                            modifier = Modifier.size(64.dp)
                        )
                        Checkbox(
                            checked = dadosSelec[index],
                            onCheckedChange = { checked ->
                                if (tiroActual > 0 && jugadorActual == "Jugador 1") {
                                    dadosSelec = dadosSelec.toMutableList().also { it[index] = checked }
                                }
                            },
                            enabled = tiroActual > 0 && jugadorActual == "Jugador 1"
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                }
            }

            Spacer(Modifier.height(24.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = {
                    if (tiroActual < 3 && jugadorActual == "Jugador 1") {
                        dados = dados.mapIndexed { index, valor ->
                            if (!dadosSelec[index]) (1..6).random() else valor
                        }
                        tiroActual++
                    } else if (jugadorActual == "Jugador 1") {
                        val intent = Intent(this@MainActivity, PossibleScoresActivity::class.java)
                        intent.putIntegerArrayListExtra("dados", ArrayList(dados))
                        intent.putStringArrayListExtra("usadas", ArrayList(usadasJugador))
                        startActivityForResult(intent, REQUEST_POSSIBLE_SCORE)
                    }
                }) { Text("Lanzar Dados") }

                Button(onClick = {reiniciarJuego()
                }) { Text("Reiniciar") }
            }

            Spacer(Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    val intent = Intent(this@MainActivity, CurrentScoreActivity::class.java)
                    val puntosHumanoGuardados = usadasJugador.map { categoria ->
                        puntosCategoriaJugador[categoria] ?: 0
                    }
                    val puntosBotGuardados = usadasBot.map { categoria ->
                        puntosCategoriaBot[categoria] ?: 0
                    }
                    intent.putStringArrayListExtra("categoriasHumano", ArrayList(usadasJugador))
                    intent.putIntegerArrayListExtra("puntosHumano", ArrayList(puntosHumanoGuardados))
                    intent.putStringArrayListExtra("categoriasBot", ArrayList(usadasBot))
                    intent.putIntegerArrayListExtra("puntosBot", ArrayList(puntosBotGuardados))
                    startActivity(intent)
                }) { Text("Current") }

                val context = LocalContext.current
                val puedeEscoger = tiroActual > 0 && jugadorActual == "Jugador 1"
                Button(
                    onClick = {
                        val intent = Intent(context, PossibleScoresActivity::class.java)
                        intent.putIntegerArrayListExtra("dados", ArrayList(dados))
                        intent.putStringArrayListExtra("usadas", ArrayList(usadasJugador))
                        (context as? MainActivity)?.startActivityForResult(intent, REQUEST_POSSIBLE_SCORE)
                    },
                    enabled = puedeEscoger
                ) {
                    Text("Posible Score")
                }

            }

            Spacer(Modifier.height(16.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    val intent = Intent(this@MainActivity, ViewTopActivity::class.java)
                    startActivity(intent)
                }) { Text("ViewTop") }
            }
        }
        if (showDialog) {
            AlertDialog(
                onDismissRequest = { /**/ },
                title = { Text("Fin del Juego") },
                text = { Text(mensajeGanador) },
                confirmButton = {
                    Button(onClick = {
                        reiniciarJuego()
                        showDialog = false
                    }) {
                        Text("Nuevo Juego")
                    }
                }
            )
        }
    }
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_POSSIBLE_SCORE && resultCode == Activity.RESULT_OK && data != null) {
            val categoria = data.getStringExtra("categoria") ?: ""
            val puntos = data.getIntExtra("puntos", 0)
            usadasJugador.add(categoria)
            puntosJugador += puntos
            puntosCategoriaJugador[categoria] = puntos
            dados = List(5) { 1 }
            dadosSelec = List(5) { false }
            tiroActual = 0
            turnoBot()
        }
    }
    private fun guardarPuntajes() {
        val db = AppDatabase.getDatabase(this)
        CoroutineScope(Dispatchers.IO).launch {
            db.scoreDao().insert(ScoreTable(jugador = "Jugador 1", puntos = puntosJugador))
            db.scoreDao().insert(ScoreTable(jugador = "Bot", puntos = puntajeBot))
        }
    }
    private fun calcularPuntuacionesPosibles(dados: List<Int>): Map<String, Int> {
        val mapa = mutableMapOf<String, Int>()
        val conteo = IntArray(7)
        dados.forEach { conteo[it]++ }

        for (i in 1..6) mapa["$i"] = conteo[i] * i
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

//@Preview
//@Composable
//fun DiceRollerApp() {
//    DiceWithButtonAndImage(modifier = Modifier
//        .fillMaxSize()
//        .wrapContentSize(Alignment.Center)
//    )
//}

//@Composable
//fun DiceWithButtonAndImage(modifier: Modifier = Modifier) {
//    var result by remember { mutableStateOf( 1) }
//   val imageResource = when(result) {
//       1 -> R.drawable.dice_1
//      2 -> R.drawable.dice_2
//      3 -> R.drawable.dice_3
//      4 -> R.drawable.dice_4
//      5 -> R.drawable.dice_5
//      else -> R.drawable.dice_6
//  }
//  Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
//      Image(painter = painterResource(imageResource), contentDescription = result.toString())
//
//      Button(
//          onClick = { result = (1..6).random() },
//      ) {
//          Text(text = stringResource(R.string.roll), fontSize = 24.sp)
//      }
//  }
//}
