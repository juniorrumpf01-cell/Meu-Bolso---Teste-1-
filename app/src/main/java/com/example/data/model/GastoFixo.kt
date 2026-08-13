package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "gastos_fixos")
data class GastoFixo(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String, // e.g. "Netflix", "Internet", "Aluguel"
    val amount: Double, // e.g. 39.90
    val dayOfMonth: Int, // Dia do mês (1..31)
    val category: String? = "Assinaturas",
    val isPaused: Boolean = false,
    val paymentMethod: PaymentMethod = PaymentMethod.CARTAO,
    val cardId: Long? = null
)
