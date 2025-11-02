package com.example.diceroller

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface ScoreDao {
    @Insert
    suspend fun insert(score: ScoreTable)
    @Query("SELECT * FROM scores ORDER BY puntos DESC")
    suspend fun getAllScores(): List<ScoreTable>
}
