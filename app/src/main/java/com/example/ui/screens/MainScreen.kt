package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Cartao
import com.example.data.model.Gasto
import com.example.data.model.GastoFixo
import com.example.data.model.PaymentMethod
import com.example.data.model.Recebimento
import com.example.ui.components.MeuBolsoCard
import com.example.ui.dialogs.AddCartaoDialog
import com.example.ui.dialogs.AddGastoDialog
import com.example.ui.dialogs.AddGastoFixoDialog
import com.example.ui.dialogs.AddRecebimentoDialog
import com.example.ui.dialogs.VoiceExpenseDialog
import com.example.ui.theme.AccentGreen
import com.example.ui.theme.AccentPrimary
import com.example.ui.theme.NeutralBorder
import com.example.ui.theme.NeutralDark
import com.example.ui.theme.NeutralLight
import com.example.ui.theme.NeutralMedium
import com.example.ui.theme.SurfaceVariantWhite
import com.example.ui.theme.SurfaceWhite
import com.example.ui.viewmodel.MeuBolsoViewModel

enum class MainTab(val title: String) {
    INICIO("Início"),
    CARTOES("Cartões"),
    RESUMO("Resumo")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: MeuBolsoViewModel) {
    val isOnboardingDone by viewModel.isOnboardingCompleted.collectAsState()
    val allRecebimentos by viewModel.allRecebimentos.collectAsState()
    val allCartoes by viewModel.allCartoes.collectAsState()
    val allGastos by viewModel.allGastos.collectAsState()
    val allGastosFixos by viewModel.allGastosFixos.collectAsState()
    val monthSummary by viewModel.monthSummary.collectAsState()
    val cardsSummary by viewModel.cardsSummary.collectAsState()
    val categoryBreakdown by viewModel.categoryBreakdown.collectAsState()
    val dayGroupedExpenses by viewModel.monthGroupedExpenses.collectAsState()
    val voiceParsedExpense by viewModel.voiceExpenseState.collectAsState()

    var selectedTab by remember { mutableStateOf(MainTab.INICIO) }

    // Dialog Visibilities
    var showQuickActionSheet by remember { mutableStateOf(false) }
    var showAddGastoDialog by remember { mutableStateOf(false) }
    var editingGasto by remember { mutableStateOf<Gasto?>(null) }

    var showAddRecebimentoDialog by remember { mutableStateOf(false) }
    var editingRecebimento by remember { mutableStateOf<Recebimento?>(null) }

    var showAddCardDialog by remember { mutableStateOf(false) }
    var editingCard by remember { mutableStateOf<Cartao?>(null) }

    var showAddGastoFixoDialog by remember { mutableStateOf(false) }
    var editingGastoFixo by remember { mutableStateOf<GastoFixo?>(null) }

    var showVoiceDialog by remember { mutableStateOf(false) }

    if (!isOnboardingDone) {
        OnboardingScreen(
            recebimentos = allRecebimentos,
            onOpenAddRecebimento = {
                editingRecebimento = null
                showAddRecebimentoDialog = true
            },
            onDeleteRecebimento = { viewModel.deleteRecebimento(it.id) },
            onFinishOnboarding = { viewModel.completeOnboarding() }
        )
    } else {
        Scaffold(
            bottomBar = {
                NavigationBar(
                    containerColor = SurfaceWhite,
                    tonalElevation = 0.dp
                ) {
                    NavigationBarItem(
                        selected = selectedTab == MainTab.INICIO,
                        onClick = { selectedTab = MainTab.INICIO },
                        icon = {
                            Icon(
                                imageVector = Icons.Default.AccountBalanceWallet,
                                contentDescription = "Início"
                            )
                        },
                        label = { Text("Início", fontWeight = FontWeight.SemiBold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = AccentPrimary,
                            selectedTextColor = AccentPrimary,
                            indicatorColor = SurfaceVariantWhite,
                            unselectedIconColor = NeutralLight,
                            unselectedTextColor = NeutralLight
                        ),
                        modifier = Modifier.testTag("nav_inicio")
                    )

                    NavigationBarItem(
                        selected = selectedTab == MainTab.CARTOES,
                        onClick = { selectedTab = MainTab.CARTOES },
                        icon = {
                            Icon(
                                imageVector = Icons.Default.CreditCard,
                                contentDescription = "Cartões"
                            )
                        },
                        label = { Text("Cartões", fontWeight = FontWeight.SemiBold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = AccentPrimary,
                            selectedTextColor = AccentPrimary,
                            indicatorColor = SurfaceVariantWhite,
                            unselectedIconColor = NeutralLight,
                            unselectedTextColor = NeutralLight
                        ),
                        modifier = Modifier.testTag("nav_cartoes")
                    )

                    NavigationBarItem(
                        selected = selectedTab == MainTab.RESUMO,
                        onClick = { selectedTab = MainTab.RESUMO },
                        icon = {
                            Icon(
                                imageVector = Icons.Default.PieChart,
                                contentDescription = "Resumo"
                            )
                        },
                        label = { Text("Resumo", fontWeight = FontWeight.SemiBold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = AccentPrimary,
                            selectedTextColor = AccentPrimary,
                            indicatorColor = SurfaceVariantWhite,
                            unselectedIconColor = NeutralLight,
                            unselectedTextColor = NeutralLight
                        ),
                        modifier = Modifier.testTag("nav_resumo")
                    )
                }
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { showQuickActionSheet = true },
                    containerColor = AccentPrimary,
                    contentColor = SurfaceWhite,
                    shape = CircleShape,
                    modifier = Modifier.testTag("main_fab")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Adicionar",
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (selectedTab) {
                    MainTab.INICIO -> HomeScreen(
                        monthSummary = monthSummary,
                        recebimentos = allRecebimentos,
                        recentGastos = allGastos.filter { it.date.startsWith(monthSummary.yearMonth.toString()) },
                        onPreviousMonth = { viewModel.selectPreviousMonth() },
                        onNextMonth = { viewModel.selectNextMonth() },
                        onOpenVoiceRecord = { showVoiceDialog = true },
                        onOpenAddGasto = {
                            editingGasto = null
                            showAddGastoDialog = true
                        },
                        onOpenAddRecebimento = {
                            editingRecebimento = null
                            showAddRecebimentoDialog = true
                        },
                        onEditGasto = {
                            editingGasto = it
                            showAddGastoDialog = true
                        },
                        onDeleteGasto = { viewModel.deleteGasto(it, deleteAllInstallments = it.isInstallment) },
                        onEditRecebimento = {
                            editingRecebimento = it
                            showAddRecebimentoDialog = true
                        },
                        onDeleteRecebimento = { viewModel.deleteRecebimento(it.id) }
                    )

                    MainTab.CARTOES -> CardsScreen(
                        cardsSummary = cardsSummary,
                        onOpenAddCard = {
                            editingCard = null
                            showAddCardDialog = true
                        },
                        onEditCard = {
                            editingCard = it
                            showAddCardDialog = true
                        },
                        onDeleteCard = { viewModel.deleteCartao(it.id) }
                    )

                    MainTab.RESUMO -> ResumoScreen(
                        monthSummary = monthSummary,
                        categoryBreakdown = categoryBreakdown,
                        gastosFixos = allGastosFixos,
                        dayGroupedExpenses = dayGroupedExpenses,
                        onOpenAddGastoFixo = {
                            editingGastoFixo = null
                            showAddGastoFixoDialog = true
                        },
                        onTogglePauseGastoFixo = { viewModel.toggleGastoFixoPause(it) },
                        onEditGastoFixo = {
                            editingGastoFixo = it
                            showAddGastoFixoDialog = true
                        },
                        onDeleteGastoFixo = { viewModel.deleteGastoFixo(it.id) },
                        onEditGasto = {
                            editingGasto = it
                            showAddGastoDialog = true
                        },
                        onDeleteGasto = { viewModel.deleteGasto(it, deleteAllInstallments = it.isInstallment) }
                    )
                }
            }
        }
    }

    // Quick Action BottomSheet
    if (showQuickActionSheet) {
        val quickSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showQuickActionSheet = false },
            sheetState = quickSheetState,
            containerColor = SurfaceWhite,
            dragHandle = null
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                Text(
                    text = "O QUE DESEJA REGISTRAR?",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = NeutralMedium,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Voice Option
                MeuBolsoCard(
                    backgroundColor = SurfaceVariantWhite,
                    onClick = {
                        showQuickActionSheet = false
                        showVoiceDialog = true
                    },
                    modifier = Modifier.testTag("quick_action_voice")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(SurfaceWhite)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = null,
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
                                text = "Fale o valor, forma e categoria em segundos",
                                style = MaterialTheme.typography.bodySmall,
                                color = NeutralMedium
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Gasto Manual
                MeuBolsoCard(
                    onClick = {
                        showQuickActionSheet = false
                        editingGasto = null
                        showAddGastoDialog = true
                    },
                    modifier = Modifier.testTag("quick_action_manual_gasto")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(SurfaceVariantWhite)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ReceiptLong,
                                contentDescription = null,
                                tint = NeutralDark,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "REGISTRAR GASTO",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = NeutralDark
                            )
                            Text(
                                text = "Cartão, Pix, Dinheiro ou Parcelado",
                                style = MaterialTheme.typography.bodySmall,
                                color = NeutralMedium
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Recebimento Manual
                MeuBolsoCard(
                    onClick = {
                        showQuickActionSheet = false
                        editingRecebimento = null
                        showAddRecebimentoDialog = true
                    },
                    modifier = Modifier.testTag("quick_action_recebimento")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(SurfaceVariantWhite)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Payments,
                                contentDescription = null,
                                tint = AccentGreen,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "ADICIONAR RECEBIMENTO",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = NeutralDark
                            )
                            Text(
                                text = "Salário, comissão, freelance ou extra",
                                style = MaterialTheme.typography.bodySmall,
                                color = NeutralMedium
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // Add / Edit Gasto Dialog
    if (showAddGastoDialog) {
        AddGastoDialog(
            availableCards = allCartoes,
            initialGasto = editingGasto,
            onDismiss = { showAddGastoDialog = false },
            onSaveGasto = { desc, amount, method, cardId, cardName, category, dateStr, installments ->
                if (editingGasto != null) {
                    viewModel.updateGasto(
                        editingGasto!!.copy(
                            description = desc,
                            amount = amount,
                            paymentMethod = method,
                            cardId = cardId,
                            cardNameSnapshot = cardName,
                            category = category,
                            date = dateStr
                        )
                    )
                } else {
                    viewModel.addGasto(
                        description = desc,
                        amount = amount,
                        paymentMethod = method,
                        cardId = cardId,
                        cardNameSnapshot = cardName,
                        category = category,
                        dateStr = dateStr,
                        installmentsCount = installments
                    )
                }
                showAddGastoDialog = false
            },
            onNavigateToAddCard = {
                showAddGastoDialog = false
                editingCard = null
                showAddCardDialog = true
            }
        )
    }

    // Add / Edit Recebimento Dialog
    if (showAddRecebimentoDialog) {
        AddRecebimentoDialog(
            initialRecebimento = editingRecebimento,
            currentYearMonthStr = monthSummary.yearMonth.toString(),
            onDismiss = { showAddRecebimentoDialog = false },
            onSaveRecebimento = { title, amount, day, recurring ->
                if (editingRecebimento != null) {
                    viewModel.updateRecebimento(
                        editingRecebimento!!.copy(
                            title = title,
                            amount = amount,
                            dayOfMonth = day,
                            isRecurring = recurring
                        )
                    )
                } else {
                    viewModel.addRecebimento(
                        title = title,
                        amount = amount,
                        dayOfMonth = day,
                        isRecurring = recurring
                    )
                }
                showAddRecebimentoDialog = false
            }
        )
    }

    // Add / Edit Card Dialog
    if (showAddCardDialog) {
        AddCartaoDialog(
            initialCartao = editingCard,
            onDismiss = { showAddCardDialog = false },
            onSaveCartao = { name, limit, closing, due, color ->
                if (editingCard != null) {
                    viewModel.updateCartao(
                        editingCard!!.copy(
                            name = name,
                            creditLimit = limit,
                            closingDay = closing,
                            dueDay = due,
                            colorHex = color
                        )
                    )
                } else {
                    viewModel.addCartao(name, limit, closing, due, color)
                }
                showAddCardDialog = false
            }
        )
    }

    // Add / Edit Gasto Fixo Dialog
    if (showAddGastoFixoDialog) {
        AddGastoFixoDialog(
            initialGastoFixo = editingGastoFixo,
            onDismiss = { showAddGastoFixoDialog = false },
            onSaveGastoFixo = { title, amount, day, category, method ->
                if (editingGastoFixo != null) {
                    viewModel.updateGastoFixo(
                        editingGastoFixo!!.copy(
                            title = title,
                            amount = amount,
                            dayOfMonth = day,
                            category = category,
                            paymentMethod = method
                        )
                    )
                } else {
                    viewModel.addGastoFixo(title, amount, day, category, method)
                }
                showAddGastoFixoDialog = false
            }
        )
    }

    // Voice Dialog
    if (showVoiceDialog) {
        VoiceExpenseDialog(
            parsedExpense = voiceParsedExpense,
            availableCards = allCartoes,
            onDismiss = {
                showVoiceDialog = false
                viewModel.clearVoiceState()
            },
            onProcessVoiceText = { text ->
                viewModel.processVoiceSpokenText(text)
            },
            onUpdateParsedExpense = { amt, method, card, cat, desc, dt ->
                viewModel.updateVoiceExpense(amt, method, card, cat, desc, dt)
            },
            onConfirmExpense = {
                viewModel.confirmVoiceExpense()
                showVoiceDialog = false
            },
            onEditManually = {
                val parsed = voiceParsedExpense
                showVoiceDialog = false
                viewModel.clearVoiceState()
                if (parsed != null) {
                    editingGasto = Gasto(
                        description = parsed.description,
                        amount = parsed.amount ?: 0.0,
                        paymentMethod = parsed.paymentMethod ?: PaymentMethod.CARTAO,
                        cardId = parsed.matchedCard?.id,
                        cardNameSnapshot = parsed.matchedCard?.name,
                        category = parsed.category ?: "Mercado",
                        date = parsed.date
                    )
                    showAddGastoDialog = true
                }
            }
        )
    }
}
