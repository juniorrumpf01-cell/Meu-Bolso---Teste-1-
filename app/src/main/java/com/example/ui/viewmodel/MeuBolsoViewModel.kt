package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.db.AppDatabase
import com.example.data.model.Cartao
import com.example.data.model.Gasto
import com.example.data.model.GastoFixo
import com.example.data.model.PaymentMethod
import com.example.data.model.Recebimento
import com.example.data.repository.MeuBolsoRepository
import com.example.data.voice.ParsedVoiceExpense
import com.example.data.voice.VoiceExpenseParser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

data class MonthSummary(
    val yearMonth: YearMonth,
    val disponivelAgora: Double,
    val aindaVaiEntrar: Double,
    val jaGastei: Double,
    val comprometido: Double,
    val rendaMensalPrevista: Double,
    val recebido: Double,
    val aindaPrevisto: Double,
    val totalEsperado: Double
)

data class CardSummary(
    val card: Cartao,
    val creditLimit: Double,
    val utilizado: Double,
    val disponivel: Double,
    val faturaAtual: Double,
    val proximasFaturas: List<FutureInvoice>
)

data class FutureInvoice(
    val yearMonth: YearMonth,
    val monthName: String, // e.g. "Agosto", "Setembro"
    val amount: Double
)

data class CategoryExpenseSummary(
    val category: String,
    val totalAmount: Double,
    val percentage: Float
)

data class DayGroupedExpenses(
    val dateLabel: String, // "Hoje", "Ontem", "12/08"
    val fullDate: String,
    val totalDay: Double,
    val expenses: List<Gasto>
)

class MeuBolsoViewModel(
    application: Application,
    private val repository: MeuBolsoRepository
) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("meu_bolso_prefs", Context.MODE_PRIVATE)

    // Current selected Month
    val selectedYearMonth = MutableStateFlow<YearMonth>(YearMonth.now())

    // Onboarding status
    val isOnboardingCompleted = MutableStateFlow<Boolean>(
        prefs.getBoolean("onboarding_done", false)
    )

    // Data streams from repository
    val allRecebimentos: StateFlow<List<Recebimento>> = repository.allRecebimentos
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCartoes: StateFlow<List<Cartao>> = repository.allCartoes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allGastos: StateFlow<List<Gasto>> = repository.allGastos
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allGastosFixos: StateFlow<List<GastoFixo>> = repository.allGastosFixos
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Voice recognition & parsing state
    val voiceExpenseState = MutableStateFlow<ParsedVoiceExpense?>(null)
    val isVoiceListening = MutableStateFlow<Boolean>(false)

    // Computed Month Financial Summary
    val monthSummary: StateFlow<MonthSummary> = combine(
        selectedYearMonth,
        allRecebimentos,
        allGastos,
        allGastosFixos
    ) { ym, recebimentos, gastos, gastosFixos ->
        calculateMonthSummary(ym, recebimentos, gastos, gastosFixos)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        MonthSummary(YearMonth.now(), 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0)
    )

    // Computed Cards Summary
    val cardsSummary: StateFlow<List<CardSummary>> = combine(
        selectedYearMonth,
        allCartoes,
        allGastos
    ) { ym, cartoes, gastos ->
        calculateCardsSummary(ym, cartoes, gastos)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Computed Category Breakdown for current selected month
    val categoryBreakdown: StateFlow<List<CategoryExpenseSummary>> = combine(
        selectedYearMonth,
        allGastos
    ) { ym, gastos ->
        calculateCategoryBreakdown(ym, gastos)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Computed Expenses for selected month grouped by day
    val monthGroupedExpenses: StateFlow<List<DayGroupedExpenses>> = combine(
        selectedYearMonth,
        allGastos
    ) { ym, gastos ->
        calculateDayGroupedExpenses(ym, gastos)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectPreviousMonth() {
        selectedYearMonth.value = selectedYearMonth.value.minusMonths(1)
    }

    fun selectNextMonth() {
        selectedYearMonth.value = selectedYearMonth.value.plusMonths(1)
    }

    fun setYearMonth(yearMonth: YearMonth) {
        selectedYearMonth.value = yearMonth
    }

    fun completeOnboarding() {
        prefs.edit().putBoolean("onboarding_done", true).apply()
        isOnboardingCompleted.value = true
    }

    // --- RECEBIMENTOS ---
    fun addRecebimento(
        title: String,
        amount: Double,
        dayOfMonth: Int,
        isRecurring: Boolean,
        specificYearMonth: String? = null
    ) {
        viewModelScope.launch {
            repository.insertRecebimento(
                Recebimento(
                    title = title.trim(),
                    amount = amount,
                    dayOfMonth = dayOfMonth,
                    isRecurring = isRecurring,
                    specificYearMonth = if (!isRecurring) (specificYearMonth ?: selectedYearMonth.value.toString()) else null
                )
            )
        }
    }

    fun updateRecebimento(recebimento: Recebimento) {
        viewModelScope.launch {
            repository.updateRecebimento(recebimento)
        }
    }

    fun deleteRecebimento(id: Long) {
        viewModelScope.launch {
            repository.deleteRecebimento(id)
        }
    }

    // --- CARTÕES ---
    fun addCartao(name: String, creditLimit: Double, closingDay: Int, dueDay: Int, colorHex: String = "#7C3AED") {
        viewModelScope.launch {
            repository.insertCartao(
                Cartao(
                    name = name.trim(),
                    creditLimit = creditLimit,
                    closingDay = closingDay,
                    dueDay = dueDay,
                    colorHex = colorHex
                )
            )
        }
    }

    fun updateCartao(cartao: Cartao) {
        viewModelScope.launch {
            repository.updateCartao(cartao)
        }
    }

    fun deleteCartao(id: Long) {
        viewModelScope.launch {
            repository.deleteCartao(id)
        }
    }

    // --- GASTOS ---
    fun addGasto(
        description: String,
        amount: Double,
        paymentMethod: PaymentMethod,
        cardId: Long?,
        cardNameSnapshot: String?,
        category: String?,
        dateStr: String,
        installmentsCount: Int = 1
    ) {
        viewModelScope.launch {
            repository.insertGasto(
                description = description.trim().ifEmpty { "Gasto" },
                totalAmount = amount,
                paymentMethod = paymentMethod,
                cardId = cardId,
                cardNameSnapshot = cardNameSnapshot,
                category = category ?: "Outros",
                baseDateStr = dateStr,
                installmentsCount = installmentsCount
            )
        }
    }

    fun updateGasto(gasto: Gasto) {
        viewModelScope.launch {
            repository.updateGasto(gasto)
        }
    }

    fun deleteGasto(gasto: Gasto, deleteAllInstallments: Boolean = false) {
        viewModelScope.launch {
            repository.deleteGasto(gasto, deleteAllInstallments)
        }
    }

    // --- GASTOS FIXOS ---
    fun addGastoFixo(
        title: String,
        amount: Double,
        dayOfMonth: Int,
        category: String? = "Assinaturas",
        paymentMethod: PaymentMethod = PaymentMethod.CARTAO,
        cardId: Long? = null
    ) {
        viewModelScope.launch {
            repository.insertGastoFixo(
                GastoFixo(
                    title = title.trim(),
                    amount = amount,
                    dayOfMonth = dayOfMonth,
                    category = category ?: "Assinaturas",
                    paymentMethod = paymentMethod,
                    cardId = cardId
                )
            )
        }
    }

    fun updateGastoFixo(gastoFixo: GastoFixo) {
        viewModelScope.launch {
            repository.updateGastoFixo(gastoFixo)
        }
    }

    fun toggleGastoFixoPause(gastoFixo: GastoFixo) {
        viewModelScope.launch {
            repository.toggleGastoFixoPause(gastoFixo)
        }
    }

    fun deleteGastoFixo(id: Long) {
        viewModelScope.launch {
            repository.deleteGastoFixo(id)
        }
    }

    // --- VOICE RECOGNITION & PARSING ---
    fun processVoiceSpokenText(spokenText: String) {
        val cards = allCartoes.value
        val parsed = VoiceExpenseParser.parse(spokenText, cards)
        voiceExpenseState.value = parsed
    }

    fun updateVoiceExpense(
        amount: Double? = voiceExpenseState.value?.amount,
        paymentMethod: PaymentMethod? = voiceExpenseState.value?.paymentMethod,
        matchedCard: Cartao? = voiceExpenseState.value?.matchedCard,
        category: String? = voiceExpenseState.value?.category,
        description: String = voiceExpenseState.value?.description ?: "Gasto",
        date: String = voiceExpenseState.value?.date ?: LocalDate.now().toString()
    ) {
        val current = voiceExpenseState.value ?: return
        val cards = allCartoes.value
        val needsAmount = amount == null || amount <= 0.0
        val needsPaymentMethod = paymentMethod == null
        val needsCard = paymentMethod == PaymentMethod.CARTAO && matchedCard == null && cards.isNotEmpty()
        val isComplete = !needsAmount && !needsPaymentMethod && !needsCard

        voiceExpenseState.value = current.copy(
            amount = amount,
            paymentMethod = paymentMethod,
            matchedCard = matchedCard,
            category = category,
            description = description,
            date = date,
            isComplete = isComplete,
            needsPaymentMethod = needsPaymentMethod,
            needsCard = needsCard,
            needsAmount = needsAmount
        )
    }

    fun confirmVoiceExpense() {
        val parsed = voiceExpenseState.value ?: return
        val amount = parsed.amount ?: return
        val paymentMethod = parsed.paymentMethod ?: PaymentMethod.DINHEIRO
        val cardId = if (paymentMethod == PaymentMethod.CARTAO) parsed.matchedCard?.id else null
        val cardName = if (paymentMethod == PaymentMethod.CARTAO) parsed.matchedCard?.name else null

        addGasto(
            description = parsed.description,
            amount = amount,
            paymentMethod = paymentMethod,
            cardId = cardId,
            cardNameSnapshot = cardName,
            category = parsed.category ?: "Outros",
            dateStr = parsed.date,
            installmentsCount = 1
        )
        voiceExpenseState.value = null
    }

    fun clearVoiceState() {
        voiceExpenseState.value = null
    }

    // --- FINANCIAL CALCULATION ENGINE ---
    private fun calculateMonthSummary(
        ym: YearMonth,
        recebimentos: List<Recebimento>,
        gastos: List<Gasto>,
        gastosFixos: List<GastoFixo>
    ): MonthSummary {
        val now = LocalDate.now()
        val currentYM = YearMonth.from(now)
        val isCurrentMonth = ym == currentYM
        val isPastMonth = ym.isBefore(currentYM)
        val isFutureMonth = ym.isAfter(currentYM)

        val ymPrefix = ym.toString() // e.g. "2026-08"

        // 1. Incomes for this month (recurrent + specific one-time)
        val monthIncomes = recebimentos.filter {
            it.isRecurring || it.specificYearMonth == ymPrefix
        }

        val rendaMensalPrevista = monthIncomes.sumOf { it.amount }

        var recebido = 0.0
        var aindaPrevisto = 0.0

        for (inc in monthIncomes) {
            if (isPastMonth) {
                recebido += inc.amount
            } else if (isFutureMonth) {
                aindaPrevisto += inc.amount
            } else { // Current month
                if (inc.dayOfMonth <= now.dayOfMonth) {
                    recebido += inc.amount
                } else {
                    aindaPrevisto += inc.amount
                }
            }
        }

        // 2. Expenses for this month
        val monthGastos = gastos.filter { it.date.startsWith(ymPrefix) }
        val jaGastei = monthGastos.sumOf { it.amount }

        // 3. Comprometido (Future card expenses, installments, or unpaused fixed expenses not yet passed)
        var comprometido = 0.0
        for (g in monthGastos) {
            if (g.paymentMethod == PaymentMethod.CARTAO) {
                comprometido += g.amount
            }
        }
        for (fx in gastosFixos) {
            if (!fx.isPaused) {
                // If it's a fixed expense in current month on future days
                if (isCurrentMonth && fx.dayOfMonth > now.dayOfMonth) {
                    comprometido += fx.amount
                } else if (isFutureMonth) {
                    comprometido += fx.amount
                }
            }
        }

        // 4. Disponível Agora:
        // Strictly according to requirement:
        // Recebido: 1200, Ainda vai receber: 1800, Gastos: 400 => DISPONÍVEL AGORA: 800, AINDA VAI ENTRAR: 1800
        val disponivelAgora = if (isPastMonth) {
            rendaMensalPrevista - jaGastei
        } else {
            recebido - jaGastei
        }

        val aindaVaiEntrar = aindaPrevisto
        val totalEsperado = rendaMensalPrevista

        return MonthSummary(
            yearMonth = ym,
            disponivelAgora = disponivelAgora,
            aindaVaiEntrar = aindaVaiEntrar,
            jaGastei = jaGastei,
            comprometido = comprometido,
            rendaMensalPrevista = rendaMensalPrevista,
            recebido = recebido,
            aindaPrevisto = aindaPrevisto,
            totalEsperado = totalEsperado
        )
    }

    private fun calculateCardsSummary(
        ym: YearMonth,
        cartoes: List<Cartao>,
        allGastos: List<Gasto>
    ): List<CardSummary> {
        val ymPrefix = ym.toString()

        return cartoes.map { card ->
            val cardGastos = allGastos.filter { it.cardId == card.id || it.cardNameSnapshot?.equals(card.name, ignoreCase = true) == true }
            val faturaAtual = cardGastos.filter { it.date.startsWith(ymPrefix) }.sumOf { it.amount }

            // Utilizado: sum of open card expenses (e.g. current month and future installments)
            val utilizado = cardGastos.sumOf { it.amount }
            val disponivel = (card.creditLimit - utilizado).coerceAtLeast(0.0)

            // Proximas Faturas (next 3 months)
            val proximas = (0..2).map { offset ->
                val targetYM = ym.plusMonths(offset.toLong())
                val targetPrefix = targetYM.toString()
                val monthAmount = cardGastos.filter { it.date.startsWith(targetPrefix) }.sumOf { it.amount }
                val monthName = targetYM.month.getDisplayName(java.time.format.TextStyle.FULL, Locale("pt", "BR"))
                    .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }

                FutureInvoice(
                    yearMonth = targetYM,
                    monthName = monthName,
                    amount = monthAmount
                )
            }

            CardSummary(
                card = card,
                creditLimit = card.creditLimit,
                utilizado = utilizado,
                disponivel = disponivel,
                faturaAtual = faturaAtual,
                proximasFaturas = proximas
            )
        }
    }

    private fun calculateCategoryBreakdown(
        ym: YearMonth,
        gastos: List<Gasto>
    ): List<CategoryExpenseSummary> {
        val ymPrefix = ym.toString()
        val monthGastos = gastos.filter { it.date.startsWith(ymPrefix) }
        val total = monthGastos.sumOf { it.amount }
        if (total <= 0.0) return emptyList()

        val grouped = monthGastos.groupBy { it.category ?: "Outros" }
        return grouped.map { (cat, list) ->
            val catTotal = list.sumOf { it.amount }
            val percentage = (catTotal / total).toFloat()
            CategoryExpenseSummary(
                category = cat,
                totalAmount = catTotal,
                percentage = percentage
            )
        }.sortedByDescending { it.totalAmount }
    }

    private fun calculateDayGroupedExpenses(
        ym: YearMonth,
        gastos: List<Gasto>
    ): List<DayGroupedExpenses> {
        val ymPrefix = ym.toString()
        val monthGastos = gastos.filter { it.date.startsWith(ymPrefix) }
        if (monthGastos.isEmpty()) return emptyList()

        val todayStr = LocalDate.now().toString()
        val yesterdayStr = LocalDate.now().minusDays(1).toString()

        val grouped = monthGastos.groupBy { it.date }
        return grouped.entries.sortedByDescending { it.key }.map { (dateStr, list) ->
            val label = when (dateStr) {
                todayStr -> "HOJE"
                yesterdayStr -> "ONTEM"
                else -> {
                    try {
                        val d = LocalDate.parse(dateStr)
                        d.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                    } catch (e: Exception) {
                        dateStr
                    }
                }
            }
            DayGroupedExpenses(
                dateLabel = label,
                fullDate = dateStr,
                totalDay = list.sumOf { it.amount },
                expenses = list
            )
        }
    }
}

class MeuBolsoViewModelFactory(
    private val application: Application
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MeuBolsoViewModel::class.java)) {
            val database = AppDatabase.getDatabase(application)
            val repository = MeuBolsoRepository(database.appDao())
            @Suppress("UNCHECKED_CAST")
            return MeuBolsoViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
