package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Recebimento
import com.example.ui.components.MeuBolsoCard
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

@Composable
fun OnboardingScreen(
    recebimentos: List<Recebimento>,
    onOpenAddRecebimento: () -> Unit,
    onDeleteRecebimento: (Recebimento) -> Unit,
    onFinishOnboarding: () -> Unit
) {
    var currentStep by remember { mutableIntStateOf(1) }
    val totalRenda = recebimentos.filter { it.isRecurring }.sumOf { it.amount }

    AnimatedContent(
        targetState = currentStep,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "onboarding_step"
    ) { step ->
        when (step) {
            1 -> {
                // Step 1: Presentation
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(SurfaceWhite)
                        .padding(28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(90.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(AccentPrimary)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountBalanceWallet,
                                contentDescription = null,
                                tint = SurfaceWhite,
                                modifier = Modifier.size(46.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(28.dp))

                        Text(
                            text = "MEU BOLSO",
                            style = MaterialTheme.typography.displayMedium,
                            fontWeight = FontWeight.Bold,
                            color = NeutralDark,
                            letterSpacing = (-0.5).sp
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "Seu dinheiro organizado sem complicação.",
                            style = MaterialTheme.typography.titleMedium,
                            color = NeutralMedium,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Abriu → Viu → Registrou → Fechou.\nTudo com armazenamento 100% no seu aparelho.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = NeutralLight,
                            textAlign = TextAlign.Center,
                            lineHeight = 22.sp
                        )

                        Spacer(modifier = Modifier.height(48.dp))

                        PrimaryButton(
                            text = "COMEÇAR",
                            onClick = { currentStep = 2 },
                            testTag = "onboarding_start_button"
                        )
                    }
                }
            }

            2 -> {
                // Step 2: Initial Incomes Setup
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(SurfaceWhite)
                        .padding(24.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Spacer(modifier = Modifier.height(24.dp))

                        Text(
                            text = "CONFIGURAÇÃO INICIAL",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = NeutralMedium,
                            letterSpacing = 1.sp
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Seus Recebimentos",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = NeutralDark
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Cadastre quando e quanto dinheiro costuma entrar no seu mês para calcularmos seu saldo disponível.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = NeutralMedium
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        if (recebimentos.isEmpty()) {
                            MeuBolsoCard(
                                backgroundColor = SurfaceVariantWhite,
                                borderColor = NeutralBorder
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Payments,
                                        contentDescription = null,
                                        modifier = Modifier.size(40.dp),
                                        tint = NeutralMedium
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = "Nenhum recebimento adicionado ainda",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = NeutralDark
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Ex: Salário dia 5, Adiantamento dia 20, Freelance",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = NeutralLight
                                    )
                                }
                            }
                        } else {
                            MeuBolsoCard(backgroundColor = SurfaceWhite) {
                                Text(
                                    text = "RENDA MENSAL PREVISTA",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = NeutralMedium
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = totalRenda.toBrl(),
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = AccentGreen
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                recebimentos.forEach { inc ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 6.dp),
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
                                                text = "Todo dia ${inc.dayOfMonth}",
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
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        SecondaryButton(
                            text = if (recebimentos.isEmpty()) "+ ADICIONAR RECEBIMENTO" else "+ ADICIONAR OUTRO RECEBIMENTO",
                            onClick = onOpenAddRecebimento,
                            leadingIcon = Icons.Default.Add,
                            testTag = "onboarding_add_recebimento_button"
                        )
                    }

                    Column {
                        PrimaryButton(
                            text = if (recebimentos.isEmpty()) "CONFIGURAR DEPOIS" else "CONTINUAR",
                            onClick = onFinishOnboarding,
                            testTag = "onboarding_continue_button"
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}
