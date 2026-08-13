package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Gasto
import com.example.data.model.Recebimento
import com.example.ui.components.CategoryIcon
import com.example.ui.components.MetricCard
import com.example.ui.components.MeuBolsoCard
import com.example.ui.components.PaymentMethodIcon
import com.example.ui.components.PrimaryButton
import com.example.ui.components.SecondaryButton
import com.example.ui.components.toBrl
import com.example.ui.theme.AccentGreen
import com.example.ui.theme.AccentGreenLight
import com.example.ui.theme.AccentPrimary
import com.example.ui.theme.NeutralBorder
import com.example.ui.theme.NeutralDark
import com.example.ui.theme.NeutralLight
import com.example.ui.theme.NeutralMedium
import com.example.ui.theme.SurfaceVariantWhite
import com.example.ui.theme.SurfaceWhite
import com.example.ui.viewmodel.MonthSummary
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HomeScreen(
    monthSummary: MonthSummary,
    recebimentos: List<Recebimento>,
    recentGastos: List<Gasto>,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onOpenVoiceRecord: () -> Unit,
    onOpenAddGasto: () -> Unit,
    onOpenAddRecebimento: () -> Unit,
    onEditGasto: (Gasto) -> Unit,
    onDeleteGasto: (Gasto) -> Unit,
    onEditRecebimento: (Recebimento) -> Unit,
    onDeleteRecebimento: (Recebimento) -> Unit
) {
    val monthTitle = monthSummary.yearMonth.month
        .getDisplayName(java.time.format.TextStyle.FULL, Locale("pt", "BR"))
        .uppercase(Locale.getDefault()) + " " + monthSummary.yearMonth.year

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // App Title & Month Switcher
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "MEU BOLSO",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = NeutralDark,
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        text = "Seu dinheiro organizado sem complicação.",
                        style = MaterialTheme.typography.bodySmall,
                        color = NeutralLight
                    )
                }

                // Month Selector Pills
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(1.dp, NeutralBorder)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        IconButton(
                            onClick = onPreviousMonth,
                            modifier = Modifier
                                .size(32.dp)
                                .testTag("prev_month_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Mês Anterior",
                                tint = NeutralDark,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = monthTitle,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = NeutralDark,
                            modifier = Modifier.padding(horizontal = 6.dp)
                        )
                        IconButton(
                            onClick = onNextMonth,
                            modifier = Modifier
                                .size(32.dp)
                                .testTag("next_month_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Próximo Mês",
                                tint = NeutralDark,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        // TOP KEY METRICS: 4 Clean Cards
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // 1. DISPONÍVEL AGORA (Featured Large)
                MetricCard(
                    title = "Disponível Agora",
                    amount = monthSummary.disponivelAgora,
                    isHighlighted = true,
                    subtitle = "Baseado no dinheiro já recebido e seus gastos atuais",
                    testTag = "disponivel_agora_card"
                )

                // Row of 2: AINDA VAI ENTRAR & JÁ GASTEI
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricCard(
                        title = "Ainda vai entrar",
                        amount = monthSummary.aindaVaiEntrar,
                        modifier = Modifier.weight(1f),
                        testTag = "ainda_vai_entrar_card"
                    )
                    MetricCard(
                        title = "Já gastei",
                        amount = monthSummary.jaGastei,
                        modifier = Modifier.weight(1f),
                        testTag = "ja_gastei_card"
                    )
                }

                // 4. COMPROMETIDO
                MetricCard(
                    title = "Comprometido",
                    amount = monthSummary.comprometido,
                    subtitle = "Faturas futuras, parcelas e gastos fixos deste mês",
                    testTag = "comprometido_card"
                )
            }
        }

        // VOICE ACTION PROMINENT BAR
        item {
            MeuBolsoCard(
                backgroundColor = SurfaceWhite,
                borderColor = AccentPrimary.copy(alpha = 0.2f),
                onClick = onOpenVoiceRecord,
                modifier = Modifier.testTag("home_voice_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(SurfaceVariantWhite)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = "Microfone",
                                tint = AccentPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "REGISTRAR POR VOZ",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = NeutralDark
                            )
                            Text(
                                text = "Fale: “Gastei 89,90 no Nubank no mercado”",
                                style = MaterialTheme.typography.bodySmall,
                                color = NeutralMedium
                            )
                        }
                    }
                }
            }
        }

        // RECEBIMENTOS SECTION
        item {
            MeuBolsoCard(
                backgroundColor = SurfaceWhite
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "RECEBIMENTOS",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = NeutralDark
                        )
                        Text(
                            text = "Renda mensal prevista: ${monthSummary.rendaMensalPrevista.toBrl()}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = AccentGreen
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Breakdown: Recebido vs Ainda Previsto
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = SurfaceVariantWhite,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Recebido: ${monthSummary.recebido.toBrl()}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = NeutralDark
                        )
                        Text(
                            text = "Ainda previsto: ${monthSummary.aindaPrevisto.toBrl()}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = NeutralMedium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Incomes list for this month
                val monthPrefix = monthSummary.yearMonth.toString()
                val activeIncomes = recebimentos.filter { it.isRecurring || it.specificYearMonth == monthPrefix }

                if (activeIncomes.isEmpty()) {
                    Text(
                        text = "Nenhum recebimento cadastrado.",
                        style = MaterialTheme.typography.bodySmall,
                        color = NeutralLight,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                } else {
                    activeIncomes.forEach { inc ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onEditRecebimento(inc) },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = inc.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NeutralDark
                                )
                                Text(
                                    text = if (inc.isRecurring) "Todo dia ${inc.dayOfMonth}" else "Dia ${inc.dayOfMonth} (Extra)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeutralMedium
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = inc.amount.toBrl(),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = NeutralDark
                                )
                                IconButton(
                                    onClick = { onDeleteRecebimento(inc) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = "Excluir",
                                        tint = NeutralLight,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                SecondaryButton(
                    text = "+ ADICIONAR RECEBIMENTO",
                    onClick = onOpenAddRecebimento,
                    testTag = "add_recebimento_button"
                )
            }
        }

        // GASTOS RECENTES DO MÊS
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "GASTOS RECENTES",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = NeutralDark
                )
                Text(
                    text = "+ REGISTRAR",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = AccentPrimary,
                    modifier = Modifier
                        .clickable { onOpenAddGasto() }
                        .testTag("quick_add_gasto_header_button")
                )
            }
        }

        if (recentGastos.isEmpty()) {
            item {
                MeuBolsoCard(
                    backgroundColor = SurfaceVariantWhite,
                    borderColor = NeutralBorder
                ) {
                    Text(
                        text = "Nenhum gasto registrado neste mês ainda.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = NeutralMedium,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
                    )
                }
            }
        } else {
            items(recentGastos.take(6)) { gasto ->
                MeuBolsoCard(
                    onClick = { onEditGasto(gasto) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(SurfaceVariantWhite)
                            ) {
                                CategoryIcon(category = gasto.category, size = 18.dp)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = gasto.description,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NeutralDark
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    PaymentMethodIcon(paymentMethod = gasto.paymentMethod, size = 12.dp)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (gasto.cardNameSnapshot != null) "${gasto.paymentMethod.label} (${gasto.cardNameSnapshot})" else gasto.paymentMethod.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NeutralMedium
                                    )
                                }
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = gasto.amount.toBrl(),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = NeutralDark
                            )
                            IconButton(
                                onClick = { onDeleteGasto(gasto) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = "Excluir",
                                    tint = NeutralLight,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}
