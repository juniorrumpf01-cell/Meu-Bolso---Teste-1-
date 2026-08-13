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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PauseCircle
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Gasto
import com.example.data.model.GastoFixo
import com.example.ui.components.CategoryIcon
import com.example.ui.components.MeuBolsoCard
import com.example.ui.components.PaymentMethodIcon
import com.example.ui.components.PrimaryButton
import com.example.ui.components.SecondaryButton
import com.example.ui.components.toBrl
import com.example.ui.theme.AccentGreen
import com.example.ui.theme.AccentPrimary
import com.example.ui.theme.NeutralBorder
import com.example.ui.theme.NeutralDark
import com.example.ui.theme.NeutralLight
import com.example.ui.theme.NeutralMedium
import com.example.ui.theme.SurfaceVariantWhite
import com.example.ui.theme.SurfaceWhite
import com.example.ui.viewmodel.CategoryExpenseSummary
import com.example.ui.viewmodel.DayGroupedExpenses
import com.example.ui.viewmodel.MonthSummary

@Composable
fun ResumoScreen(
    monthSummary: MonthSummary,
    categoryBreakdown: List<CategoryExpenseSummary>,
    gastosFixos: List<GastoFixo>,
    dayGroupedExpenses: List<DayGroupedExpenses>,
    onOpenAddGastoFixo: () -> Unit,
    onTogglePauseGastoFixo: (GastoFixo) -> Unit,
    onEditGastoFixo: (GastoFixo) -> Unit,
    onDeleteGastoFixo: (GastoFixo) -> Unit,
    onEditGasto: (Gasto) -> Unit,
    onDeleteGasto: (Gasto) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Column {
                Text(
                    text = "RESUMO & HISTÓRICO",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = NeutralDark,
                    letterSpacing = (-0.5).sp
                )
                Text(
                    text = "Visão geral dos seus gastos e custos fixos",
                    style = MaterialTheme.typography.bodySmall,
                    color = NeutralLight
                )
            }
        }

        // TOTAL GASTO CARD
        item {
            MeuBolsoCard(
                backgroundColor = SurfaceWhite,
                borderColor = NeutralBorder
            ) {
                Text(
                    text = "TOTAL GASTO NO MÊS",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = NeutralMedium,
                    letterSpacing = 0.8.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = monthSummary.jaGastei.toBrl(),
                    style = MaterialTheme.typography.displayLarge,
                    fontWeight = FontWeight.Bold,
                    color = NeutralDark
                )
            }
        }

        // CATEGORIAS BREAKDOWN
        item {
            MeuBolsoCard(
                backgroundColor = SurfaceWhite,
                borderColor = NeutralBorder
            ) {
                Text(
                    text = "GASTOS POR CATEGORIA",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = NeutralDark
                )
                Spacer(modifier = Modifier.height(14.dp))

                if (categoryBreakdown.isEmpty()) {
                    Text(
                        text = "Sem gastos categorizados neste mês.",
                        style = MaterialTheme.typography.bodySmall,
                        color = NeutralLight,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                } else {
                    categoryBreakdown.forEach { catSummary ->
                        Column(modifier = Modifier.padding(vertical = 6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CategoryIcon(category = catSummary.category, size = 16.dp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = catSummary.category,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = NeutralDark
                                    )
                                }
                                Text(
                                    text = catSummary.totalAmount.toBrl(),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = NeutralDark
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { catSummary.percentage },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = AccentPrimary,
                                trackColor = SurfaceVariantWhite,
                                strokeCap = StrokeCap.Round
                            )
                        }
                    }
                }
            }
        }

        // GASTOS FIXOS SECTION
        item {
            MeuBolsoCard(
                backgroundColor = SurfaceWhite,
                borderColor = NeutralBorder
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "GASTOS FIXOS",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = NeutralDark
                        )
                        Text(
                            text = "Assinaturas e contas recorrentes",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeutralMedium
                        )
                    }
                    IconButton(onClick = onOpenAddGastoFixo) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Adicionar Gasto Fixo",
                            tint = AccentPrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (gastosFixos.isEmpty()) {
                    Text(
                        text = "Nenhum gasto fixo cadastrado (Ex: Netflix, Aluguel, Internet).",
                        style = MaterialTheme.typography.bodySmall,
                        color = NeutralLight,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                } else {
                    gastosFixos.forEach { fixo ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onEditGastoFixo(fixo) },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { onTogglePauseGastoFixo(fixo) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = if (fixo.isPaused) Icons.Default.PlayCircle else Icons.Default.PauseCircle,
                                        contentDescription = if (fixo.isPaused) "Ativar" else "Pausar",
                                        tint = if (fixo.isPaused) NeutralLight else AccentPrimary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Column {
                                    Text(
                                        text = fixo.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (fixo.isPaused) NeutralLight else NeutralDark
                                    )
                                    Text(
                                        text = "Todo dia ${fixo.dayOfMonth}${if (fixo.isPaused) " (Pausado)" else ""}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NeutralLight
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = fixo.amount.toBrl(),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (fixo.isPaused) NeutralLight else NeutralDark
                                )
                                IconButton(
                                    onClick = { onDeleteGastoFixo(fixo) },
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

                Spacer(modifier = Modifier.height(10.dp))
                SecondaryButton(
                    text = "+ ADICIONAR GASTO FIXO",
                    onClick = onOpenAddGastoFixo,
                    testTag = "add_fixed_button"
                )
            }
        }

        // HISTÓRICO COMPLETO DO MÊS
        item {
            Text(
                text = "HISTÓRICO DE LANÇAMENTOS",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = NeutralDark
            )
        }

        if (dayGroupedExpenses.isEmpty()) {
            item {
                MeuBolsoCard(backgroundColor = SurfaceVariantWhite) {
                    Text(
                        text = "Nenhum lançamento registrado neste mês.",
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
            items(dayGroupedExpenses) { dayGroup ->
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    // Day Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = dayGroup.dateLabel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = NeutralMedium,
                            letterSpacing = 0.8.sp
                        )
                        Text(
                            text = dayGroup.totalDay.toBrl(),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = NeutralDark
                        )
                    }

                    // Expenses for this day
                    dayGroup.expenses.forEach { gasto ->
                        MeuBolsoCard(
                            modifier = Modifier.padding(vertical = 3.dp),
                            onClick = { onEditGasto(gasto) }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CategoryIcon(category = gasto.category, size = 18.dp)
                                    Spacer(modifier = Modifier.width(10.dp))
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
            }
        }

        item {
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}
