package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import com.example.data.model.Cartao
import com.example.ui.components.MeuBolsoCard
import com.example.ui.components.PrimaryButton
import com.example.ui.components.toBrl
import com.example.ui.theme.AccentGreen
import com.example.ui.theme.AccentPrimary
import com.example.ui.theme.NeutralBorder
import com.example.ui.theme.NeutralDark
import com.example.ui.theme.NeutralLight
import com.example.ui.theme.NeutralMedium
import com.example.ui.theme.SurfaceVariantWhite
import com.example.ui.theme.SurfaceWhite
import com.example.ui.viewmodel.CardSummary

@Composable
fun CardsScreen(
    cardsSummary: List<CardSummary>,
    onOpenAddCard: () -> Unit,
    onEditCard: (Cartao) -> Unit,
    onDeleteCard: (Cartao) -> Unit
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "MEUS CARTÕES",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = NeutralDark,
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        text = "Controle de limites e faturas",
                        style = MaterialTheme.typography.bodySmall,
                        color = NeutralLight
                    )
                }

                IconButton(
                    onClick = onOpenAddCard,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(SurfaceWhite)
                        .testTag("add_card_header_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Adicionar Cartão",
                        tint = AccentPrimary
                    )
                }
            }
        }

        if (cardsSummary.isEmpty()) {
            item {
                MeuBolsoCard(
                    backgroundColor = SurfaceWhite,
                    borderColor = NeutralBorder
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.CreditCard,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = NeutralLight
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Nenhum cartão cadastrado",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = NeutralDark
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Cadastre seus cartões para acompanhar limites e faturas.",
                            style = MaterialTheme.typography.bodySmall,
                            color = NeutralMedium,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        PrimaryButton(
                            text = "+ ADICIONAR CARTÃO",
                            onClick = onOpenAddCard,
                            modifier = Modifier.padding(horizontal = 24.dp),
                            testTag = "empty_add_card_button"
                        )
                    }
                }
            }
        } else {
            items(cardsSummary) { cardSummary ->
                val card = cardSummary.card
                val usageFraction = if (cardSummary.creditLimit > 0) {
                    (cardSummary.utilizado / cardSummary.creditLimit).toFloat().coerceIn(0f, 1f)
                } else 0f

                MeuBolsoCard(
                    backgroundColor = SurfaceWhite,
                    borderColor = NeutralBorder
                ) {
                    // Card Title & Actions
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
                                Icon(
                                    imageVector = Icons.Default.CreditCard,
                                    contentDescription = null,
                                    tint = AccentPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = card.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = NeutralDark
                                )
                                Text(
                                    text = "Fechamento: dia ${card.closingDay} • Vencimento: dia ${card.dueDay}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeutralMedium
                                )
                            }
                        }

                        Row {
                            IconButton(onClick = { onEditCard(card) }) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Editar",
                                    tint = NeutralMedium,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(onClick = { onDeleteCard(card) }) {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = "Excluir",
                                    tint = NeutralLight,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Limits breakdown
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "LIMITE TOTAL",
                                style = MaterialTheme.typography.labelSmall,
                                color = NeutralMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = cardSummary.creditLimit.toBrl(),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = NeutralDark
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "UTILIZADO",
                                style = MaterialTheme.typography.labelSmall,
                                color = NeutralMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = cardSummary.utilizado.toBrl(),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = AccentPrimary
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "DISPONÍVEL",
                                style = MaterialTheme.typography.labelSmall,
                                color = NeutralMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = cardSummary.disponivel.toBrl(),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = AccentGreen
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Minimalist Progress bar
                    LinearProgressIndicator(
                        progress = { usageFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = AccentPrimary,
                        trackColor = SurfaceVariantWhite,
                        strokeCap = StrokeCap.Round
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // FATURA ATUAL & PRÓXIMAS FATURAS
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SurfaceVariantWhite,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "FATURA ATUAL",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = NeutralMedium
                                )
                                Text(
                                    text = cardSummary.faturaAtual.toBrl(),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = NeutralDark
                                )
                            }

                            if (cardSummary.proximasFaturas.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "PRÓXIMAS FATURAS (Parcelas Futuras)",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NeutralMedium
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                cardSummary.proximasFaturas.forEach { future ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 3.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = future.monthName,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = NeutralDark
                                        )
                                        Text(
                                            text = future.amount.toBrl(),
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = NeutralDark
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                PrimaryButton(
                    text = "+ ADICIONAR OUTRO CARTÃO",
                    onClick = onOpenAddCard,
                    testTag = "add_another_card_button"
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}
