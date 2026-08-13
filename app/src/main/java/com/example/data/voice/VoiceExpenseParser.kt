package com.example.data.voice

import com.example.data.model.Cartao
import com.example.data.model.PaymentMethod
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

data class ParsedVoiceExpense(
    val rawText: String,
    val amount: Double?,
    val paymentMethod: PaymentMethod?,
    val matchedCard: Cartao?,
    val category: String?,
    val description: String,
    val date: String, // "YYYY-MM-DD"
    val isComplete: Boolean,
    val needsPaymentMethod: Boolean,
    val needsCard: Boolean,
    val needsAmount: Boolean
)

object VoiceExpenseParser {

    private val wordToNumberMap = mapOf(
        "zero" to 0.0, "um" to 1.0, "uma" to 1.0, "dois" to 2.0, "duas" to 2.0,
        "três" to 3.0, "tres" to 3.0, "quatro" to 4.0, "cinco" to 5.0,
        "seis" to 6.0, "sete" to 7.0, "oito" to 8.0, "nove" to 9.0,
        "dez" to 10.0, "onze" to 11.0, "doze" to 12.0, "treze" to 13.0,
        "quatorze" to 14.0, "catorze" to 14.0, "quinze" to 15.0,
        "dezesseis" to 16.0, "dezessete" to 17.0, "dezoito" to 18.0, "dezenove" to 19.0,
        "vinte" to 20.0, "trinta" to 30.0, "quarenta" to 40.0, "cinquenta" to 50.0,
        "sessenta" to 60.0, "setenta" to 70.0, "oitenta" to 80.0, "noventa" to 90.0,
        "cem" to 100.0, "cento" to 100.0, "duzentos" to 200.0, "duzentas" to 200.0,
        "trezentos" to 300.0, "quatrocentos" to 400.0, "quinhentos" to 500.0,
        "seiscentos" to 600.0, "setecentos" to 700.0, "oitocentos" to 800.0,
        "novecentos" to 900.0, "mil" to 1000.0
    )

    fun parse(text: String, availableCards: List<Cartao>): ParsedVoiceExpense {
        val clean = text.trim()
        val lower = clean.lowercase(Locale.getDefault())

        val amount = extractAmount(lower)
        val paymentMethod = extractPaymentMethod(lower, availableCards)
        val matchedCard = extractCard(lower, availableCards, paymentMethod)
        val category = extractCategory(lower)
        val description = extractDescription(clean, lower, category)
        val date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))

        val needsAmount = amount == null || amount <= 0.0
        val needsPaymentMethod = paymentMethod == null
        val needsCard = paymentMethod == PaymentMethod.CARTAO && matchedCard == null && availableCards.isNotEmpty()
        val isComplete = !needsAmount && !needsPaymentMethod && !needsCard

        return ParsedVoiceExpense(
            rawText = clean,
            amount = amount,
            paymentMethod = paymentMethod,
            matchedCard = matchedCard,
            category = category ?: "Outros",
            description = description,
            date = date,
            isComplete = isComplete,
            needsPaymentMethod = needsPaymentMethod,
            needsCard = needsCard,
            needsAmount = needsAmount
        )
    }

    private fun extractAmount(text: String): Double? {
        // Pattern 1: "89 reais e 90 centavos" or "89 reais com 90" or "89 reais e 90"
        val patternReaisCentavos = Regex("""(\d+)\s*(?:reais|real)\s*(?:e|com)?\s*(\d{1,2})\s*(?:centavos)?""")
        val match1 = patternReaisCentavos.find(text)
        if (match1 != null) {
            val reais = match1.groupValues[1].toDoubleOrNull() ?: 0.0
            val centavosStr = match1.groupValues[2]
            val centavos = if (centavosStr.length == 1) centavosStr.toDouble() * 10 else centavosStr.toDouble()
            return reais + (centavos / 100.0)
        }

        // Pattern 2: "89,90" or "89.90" or "R$ 89,90"
        val patternDecimal = Regex("""(?:r\$\s*)?(\d+)[.,](\d{1,2})""")
        val match2 = patternDecimal.find(text)
        if (match2 != null) {
            val intPart = match2.groupValues[1].toDoubleOrNull() ?: 0.0
            val fracStr = match2.groupValues[2]
            val frac = if (fracStr.length == 1) fracStr.toDouble() * 10 else fracStr.toDouble()
            return intPart + (frac / 100.0)
        }

        // Pattern 3: "35 reais" or "120 conto" or "50 paus"
        val patternSimpleReais = Regex("""(?:r\$\s*)?(\d+)\s*(?:reais|real|conto|contos|paus)?""")
        val match3 = patternSimpleReais.find(text)
        if (match3 != null && match3.groupValues[1].isNotEmpty()) {
            val value = match3.groupValues[1].toDoubleOrNull()
            if (value != null && value > 0) return value
        }

        // Pattern 4: Spoken words like "noventa reais", "trinta e cinco reais", "oitenta e nove reais e noventa centavos"
        return parseSpokenNumber(text)
    }

    private fun parseSpokenNumber(text: String): Double? {
        var total = 0.0
        val tokens = text.split(" ", ",", ".", "-")
        var foundAny = false

        for (token in tokens) {
            val norm = token.trim()
            if (wordToNumberMap.containsKey(norm)) {
                total += wordToNumberMap[norm]!!
                foundAny = true
            }
        }
        return if (foundAny && total > 0.0) total else null
    }

    private fun extractPaymentMethod(text: String, cards: List<Cartao>): PaymentMethod? {
        if (text.contains("pix") || text.contains("pelo pix") || text.contains("por pix") || text.contains("no pix")) {
            return PaymentMethod.PIX
        }
        if (text.contains("dinheiro") || text.contains("em dinheiro") || text.contains("no dinheiro") || text.contains("em espécie") || text.contains("especie")) {
            return PaymentMethod.DINHEIRO
        }
        if (text.contains("cartão") || text.contains("cartao") || text.contains("crédito") || text.contains("credito") || text.contains("débito") || text.contains("debito")) {
            return PaymentMethod.CARTAO
        }
        // If mentioned a specific card name (e.g. "no Nubank", "no Itaú")
        for (card in cards) {
            val cardNameLower = card.name.lowercase(Locale.getDefault())
            if (text.contains(cardNameLower)) {
                return PaymentMethod.CARTAO
            }
        }
        return null
    }

    private fun extractCard(text: String, cards: List<Cartao>, paymentMethod: PaymentMethod?): Cartao? {
        if (cards.isEmpty()) return null

        // Look for exact or partial card name in speech
        for (card in cards) {
            val nameLower = card.name.lowercase(Locale.getDefault())
            if (text.contains(nameLower)) {
                return card
            }
        }

        // Common known card nicknames
        for (card in cards) {
            val nameLower = card.name.lowercase(Locale.getDefault())
            if (nameLower.contains("nubank") && (text.contains("nu") || text.contains("nubank") || text.contains("roxinho"))) {
                return card
            }
            if (nameLower.contains("itau") && (text.contains("itaú") || text.contains("itau"))) {
                return card
            }
            if (nameLower.contains("bradesco") && text.contains("bradesco")) {
                return card
            }
            if (nameLower.contains("inter") && (text.contains("banco inter") || text.contains("inter"))) {
                return card
            }
            if (nameLower.contains("c6") && (text.contains("c6") || text.contains("c seis"))) {
                return card
            }
            if (nameLower.contains("santander") && text.contains("santander")) {
                return card
            }
        }

        // If only 1 card exists and payment method is CARTAO, default to that card
        if (cards.size == 1 && paymentMethod == PaymentMethod.CARTAO) {
            return cards.first()
        }

        return null
    }

    private fun extractCategory(text: String): String? {
        val categories = mapOf(
            "Mercado" to listOf("mercado", "supermercado", "mercearia", "sacolão", "sacolao", "hortifruti", "carrefour", "assai", "pão de açúcar", "atacado", "compras do mês"),
            "Alimentação" to listOf("almoço", "almoco", "jantar", "restaurante", "café", "cafe", "lanche", "padaria", "pizza", "hambúrguer", "burger", "comida", "ifood", "bar", "chopp", "churrasco", "sorvete", "pastel", "marmita", "açaí", "acai"),
            "Transporte" to listOf("uber", "99", "taxi", "táxi", "gasolina", "combustivel", "combustível", "posto", "onibus", "ônibus", "metro", "metrô", "pedagio", "pedágio", "estacionamento", "etanol", "diesel", "ipva", "multa", "passagem"),
            "Casa" to listOf("aluguel", "condomínio", "condominio", "luz", "energia", "água", "agua", "gás", "gas", "internet", "iptu", "faxina", "limpeza", "móveis", "reforma", "enel", "sabesp", "copel", "cemig"),
            "Compras" to listOf("camiseta", "camisa", "roupa", "calça", "calca", "sapato", "tênis", "tenis", "vestido", "shopping", "eletrônico", "celular", "presente", "livraria", "shein", "shopee", "mercado livre", "amazon"),
            "Lazer" to listOf("cinema", "show", "praia", "viagem", "hotel", "passeio", "teatro", "festa", "ingresso", "jogo", "parque", "férias"),
            "Saúde" to listOf("farmácia", "farmacia", "remédio", "remedio", "drogaria", "médico", "medico", "dentista", "consulta", "exame", "hospital", "óculos", "oculos", "terapia", "psicólogo", "raia", "drogasil", "pague menos"),
            "Educação" to listOf("curso", "livro", "faculdade", "escola", "aula", "matrícula", "mensalidade", "material escolar", "apostila", "udemy"),
            "Assinaturas" to listOf("netflix", "spotify", "amazon prime", "prime video", "disney", "youtube", "hbo", "max", "globoplay", "deezer", "icloud", "chatgpt")
        )

        for ((category, keywords) in categories) {
            for (kw in keywords) {
                if (text.contains(kw)) {
                    return category
                }
            }
        }
        return null
    }

    private fun extractDescription(cleanOriginal: String, textLower: String, matchedCategory: String?): String {
        // High priority specific item keywords
        val specificItems = listOf(
            "mercado", "supermercado", "almoço", "almoco", "jantar", "café", "cafe",
            "lanche", "pizza", "uber", "99", "gasolina", "camiseta", "camisa", "tênis",
            "roupa", "farmácia", "remédio", "aluguel", "internet", "cinema", "curso",
            "netflix", "spotify"
        )

        for (item in specificItems) {
            if (textLower.contains(item)) {
                return item.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
            }
        }

        // If category is known, use capitalized category as description
        if (matchedCategory != null && matchedCategory != "Outros") {
            return matchedCategory
        }

        return "Gasto"
    }
}
