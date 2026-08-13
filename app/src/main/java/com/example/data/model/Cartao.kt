package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cartoes")
data class Cartao(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String, // e.g. "Nubank", "Itaú", "Inter"
    val creditLimit: Double, // e.g. 2700.0
    val closingDay: Int, // Dia de fechamento (1..31)
    val dueDay: Int, // Dia de vencimento (1..31)
    val colorHex: String = "#7C3AED" // Discrete theme color
)
