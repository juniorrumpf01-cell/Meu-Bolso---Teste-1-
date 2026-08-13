package com.example.data.repository

import com.example.data.dao.AppDao
import com.example.data.model.Cartao
import com.example.data.model.Gasto
import com.example.data.model.GastoFixo
import com.example.data.model.PaymentMethod
import com.example.data.model.Recebimento
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.UUID

class MeuBolsoRepository(private val appDao: AppDao) {

    val allRecebimentos: Flow<List<Recebimento>> = appDao.getAllRecebimentos()
    val allCartoes: Flow<List<Cartao>> = appDao.getAllCartoes()
    val allGastos: Flow<List<Gasto>> = appDao.getAllGastos()
    val allGastosFixos: Flow<List<GastoFixo>> = appDao.getAllGastosFixos()

    fun getGastosByMonth(yearMonthPrefix: String): Flow<List<Gasto>> {
        return appDao.getGastosByMonth(yearMonthPrefix)
    }

    // --- RECEBIMENTOS ---
    suspend fun insertRecebimento(recebimento: Recebimento): Long {
        return appDao.insertRecebimento(recebimento)
    }

    suspend fun updateRecebimento(recebimento: Recebimento) {
        appDao.updateRecebimento(recebimento)
    }

    suspend fun deleteRecebimento(id: Long) {
        appDao.deleteRecebimentoById(id)
    }

    // --- CARTÕES ---
    suspend fun insertCartao(cartao: Cartao): Long {
        return appDao.insertCartao(cartao)
    }

    suspend fun updateCartao(cartao: Cartao) {
        appDao.updateCartao(cartao)
    }

    suspend fun deleteCartao(id: Long) {
        appDao.deleteCartaoById(id)
    }

    // --- GASTOS & PARCELAMENTO ---
    suspend fun insertGasto(
        description: String,
        totalAmount: Double,
        paymentMethod: PaymentMethod,
        cardId: Long?,
        cardNameSnapshot: String?,
        category: String?,
        baseDateStr: String,
        installmentsCount: Int
    ): List<Long> {
        val count = if (installmentsCount <= 1) 1 else installmentsCount
        if (count == 1) {
            val single = Gasto(
                description = description,
                amount = totalAmount,
                paymentMethod = paymentMethod,
                cardId = cardId,
                cardNameSnapshot = cardNameSnapshot,
                category = category ?: "Outros",
                date = baseDateStr,
                isInstallment = false,
                installmentNumber = 1,
                totalInstallments = 1,
                parentInstallmentGroupId = null
            )
            val id = appDao.insertGasto(single)
            return listOf(id)
        } else {
            val groupId = UUID.randomUUID().toString()
            val installmentAmount = (Math.round((totalAmount / count) * 100.0) / 100.0)
            val baseDate = try {
                LocalDate.parse(baseDateStr)
            } catch (e: Exception) {
                LocalDate.now()
            }
            val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

            val list = (1..count).map { i ->
                val targetDate = baseDate.plusMonths((i - 1).toLong())
                val isLast = i == count
                // adjust remainder cents on last installment if rounding difference
                val actualAmount = if (isLast) {
                    val sumPrevious = installmentAmount * (count - 1)
                    val diff = totalAmount - sumPrevious
                    if (diff > 0) Math.round(diff * 100.0) / 100.0 else installmentAmount
                } else {
                    installmentAmount
                }

                Gasto(
                    description = "$description ($i/$count)",
                    amount = actualAmount,
                    paymentMethod = paymentMethod,
                    cardId = cardId,
                    cardNameSnapshot = cardNameSnapshot,
                    category = category ?: "Outros",
                    date = targetDate.format(formatter),
                    isInstallment = true,
                    installmentNumber = i,
                    totalInstallments = count,
                    parentInstallmentGroupId = groupId
                )
            }
            return appDao.insertGastos(list)
        }
    }

    suspend fun updateGasto(gasto: Gasto) {
        appDao.updateGasto(gasto)
    }

    suspend fun deleteGasto(gasto: Gasto, deleteAllInstallments: Boolean = false) {
        if (deleteAllInstallments && gasto.parentInstallmentGroupId != null) {
            appDao.deleteGastosByGroupId(gasto.parentInstallmentGroupId)
        } else {
            appDao.deleteGastoById(gasto.id)
        }
    }

    // --- GASTOS FIXOS ---
    suspend fun insertGastoFixo(gastoFixo: GastoFixo): Long {
        return appDao.insertGastoFixo(gastoFixo)
    }

    suspend fun updateGastoFixo(gastoFixo: GastoFixo) {
        appDao.updateGastoFixo(gastoFixo)
    }

    suspend fun toggleGastoFixoPause(gastoFixo: GastoFixo) {
        appDao.updateGastoFixo(gastoFixo.copy(isPaused = !gastoFixo.isPaused))
    }

    suspend fun deleteGastoFixo(id: Long) {
        appDao.deleteGastoFixoById(id)
    }
}
