package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "gastos")
data class Gasto(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val description: String, // e.g. "Mercado", "Almoço", "Uber"
    val amount: Double, // e.g. 89.90
    val paymentMethod: PaymentMethod = PaymentMethod.CARTAO,
    val cardId: Long? = null,
    val cardNameSnapshot: String? = null,
    val category: String? = "Outros", // Alimentação, Mercado, Transporte, Casa, Compras, Lazer, Saúde, Educação, Assinaturas, Outros
    val date: String, // ISO "YYYY-MM-DD" e.g. "2026-08-13"
    val isInstallment: Boolean = false,
    val installmentNumber: Int = 1,
    val totalInstallments: Int = 1,
    val parentInstallmentGroupId: String? = null,
    val isFixedExpenseInstance: Boolean = false
)
