package com.senac.restapi.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "trips")
data class TripEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val destino: String,
    val tipo: String, // "Lazer" ou "Negócios"
    val dataInicio: Long, // timestamp
    val dataFim: Long, // timestamp
    val orcamento: Double
)
