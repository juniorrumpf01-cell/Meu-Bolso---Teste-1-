package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recebimentos")
data class Recebimento(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String, // e.g. "Empresa", "Salário", "Freelance"
    val amount: Double, // e.g. 1200.0
    val dayOfMonth: Int, // 1 to 31
    val isRecurring: Boolean = true, // true = "SIM, TODOS OS MESES", false = "NÃO, APENAS UMA VEZ"
    val specificYearMonth: String? = null // e.g. "2026-08" for extra/one-time income
)
