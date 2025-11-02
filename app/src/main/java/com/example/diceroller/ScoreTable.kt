package com.example.diceroller

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scores")
data class ScoreTable(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val jugador: String,
    val puntos: Int,
    val fecha: Long = System.currentTimeMillis()
)
