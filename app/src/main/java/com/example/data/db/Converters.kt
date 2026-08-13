package com.example.data.db

import androidx.room.TypeConverter
import com.example.data.model.PaymentMethod

class Converters {
    @TypeConverter
    fun fromPaymentMethod(value: PaymentMethod?): String {
        return value?.name ?: PaymentMethod.CARTAO.name
    }

    @TypeConverter
    fun toPaymentMethod(value: String?): PaymentMethod {
        return try {
            if (value != null) PaymentMethod.valueOf(value) else PaymentMethod.CARTAO
        } catch (e: Exception) {
            PaymentMethod.CARTAO
        }
    }
}
