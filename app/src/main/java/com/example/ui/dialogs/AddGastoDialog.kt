package com.example.ui.dialogs

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Cartao
import com.example.data.model.Gasto
import com.example.data.model.PaymentMethod
import com.example.ui.components.CategoryIcon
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
import java.time.LocalDate

val STANDARD_CATEGORIES = listOf(
    "Alimentação", "Mercado", "Transporte", "Casa", "Compras",
    "Lazer", "Saúde", "Educação", "Assinaturas", "Outros"
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddGastoDialog(
    availableCards: List<Cartao>,
    initialGasto: Gasto? = null,
    onDismiss: () -> Unit,
    onSaveGasto: (
        description: String,
        amount: Double,
        paymentMethod: PaymentMethod,
        cardId: Long?,
        cardName: String?,
        category: String?,
        dateStr: String,
        installments: Int
    ) -> Unit,
    onNavigateToAddCard: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var amountText by remember {
        mutableStateOf(
            if (initialGasto != null) String.format(java.util.Locale.US, "%.2f", initialGasto.amount)
            else ""
        )
    }
    var description by remember { mutableStateOf(initialGasto?.description ?: "") }
    var selectedMethod by remember { mutableStateOf(initialGasto?.paymentMethod ?: PaymentMethod.CARTAO) }
    var selectedCardId by remember {
        mutableStateOf<Long?>(
            initialGasto?.cardId ?: availableCards.firstOrNull()?.id
        )
    }
    var selectedCategory by remember { mutableStateOf(initialGasto?.category ?: "Mercado") }
    var isInstallment by remember { mutableStateOf(initialGasto?.isInstallment ?: false) }
    var installmentsCount by remember { mutableIntStateOf(initialGasto?.totalInstallments ?: 3) }
    var selectedDateStr by remember {
        mutableStateOf(initialGasto?.date ?: LocalDate.now().toString())
    }

    val parsedAmount = amountText.replace(",", ".").toDoubleOrNull() ?: 0.0

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceWhite,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (initialGasto == null) "REGISTRAR GASTO" else "EDITAR GASTO",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = NeutralDark
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Fechar",
                        tint = NeutralMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Amount Input
            Text(
                text = "QUANTO VOCÊ GASTOU?",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = NeutralMedium,
                letterSpacing = 0.8.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("gasto_amount_input"),
                placeholder = { Text("0,00", color = NeutralLight) },
                prefix = { Text("R$ ", fontWeight = FontWeight.Bold, color = NeutralDark) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                textStyle = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AccentPrimary,
                    unfocusedBorderColor = NeutralBorder
                )
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Payment Method Selection
            Text(
                text = "COMO PAGOU?",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = NeutralMedium,
                letterSpacing = 0.8.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PaymentMethod.entries.forEach { method ->
                    val isSelected = selectedMethod == method
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { selectedMethod = method }
                            .testTag("payment_method_${method.name.lowercase()}"),
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) AccentPrimary else SurfaceVariantWhite,
                        border = if (isSelected) null else BorderStroke(1.dp, NeutralBorder)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = method.label.uppercase(),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) SurfaceWhite else NeutralDark
                            )
                        }
                    }
                }
            }

            // If Cartão is selected -> Which Card?
            AnimatedVisibility(visible = selectedMethod == PaymentMethod.CARTAO) {
                Column(modifier = Modifier.padding(top = 16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "QUAL CARTÃO?",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NeutralMedium,
                            letterSpacing = 0.8.sp
                        )
                        if (availableCards.isEmpty()) {
                            Text(
                                text = "+ Cadastrar Cartão",
                                style = MaterialTheme.typography.labelMedium,
                                color = AccentPrimary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable { onNavigateToAddCard() }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    if (availableCards.isEmpty()) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onNavigateToAddCard() },
                            color = SurfaceVariantWhite,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, NeutralBorder)
                        ) {
                            Text(
                                text = "Nenhum cartão cadastrado. Toque para cadastrar.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = NeutralMedium,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    } else {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            availableCards.forEach { card ->
                                val isCardSelected = selectedCardId == card.id
                                FilterChip(
                                    selected = isCardSelected,
                                    onClick = { selectedCardId = card.id },
                                    label = { Text(card.name, fontWeight = FontWeight.Medium) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.CreditCard,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = AccentPrimary,
                                        selectedLabelColor = SurfaceWhite,
                                        selectedLeadingIconColor = SurfaceWhite,
                                        containerColor = SurfaceVariantWhite,
                                        labelColor = NeutralDark
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = isCardSelected,
                                        borderColor = NeutralBorder
                                    )
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Description
            Text(
                text = "DESCRIÇÃO",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = NeutralMedium,
                letterSpacing = 0.8.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("gasto_desc_input"),
                placeholder = { Text("Ex: Supermercado, Almoço, Uber...", color = NeutralLight) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AccentPrimary,
                    unfocusedBorderColor = NeutralBorder
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Category Selection
            Text(
                text = "CATEGORIA",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = NeutralMedium,
                letterSpacing = 0.8.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                STANDARD_CATEGORIES.forEach { category ->
                    val isCatSelected = selectedCategory == category
                    FilterChip(
                        selected = isCatSelected,
                        onClick = { selectedCategory = category },
                        label = { Text(category, style = MaterialTheme.typography.labelMedium) },
                        leadingIcon = {
                            CategoryIcon(
                                category = category,
                                size = 14.dp,
                                tint = if (isCatSelected) SurfaceWhite else NeutralDark
                            )
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AccentPrimary,
                            selectedLabelColor = SurfaceWhite,
                            containerColor = SurfaceVariantWhite,
                            labelColor = NeutralDark
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isCatSelected,
                            borderColor = NeutralBorder
                        )
                    )
                }
            }

            // Installment (Parcelamento) Section - Only for Cartão
            AnimatedVisibility(visible = selectedMethod == PaymentMethod.CARTAO) {
                Column(modifier = Modifier.padding(top = 16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "FOI PARCELADO?",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NeutralMedium,
                                letterSpacing = 0.8.sp
                            )
                            if (isInstallment && parsedAmount > 0) {
                                val parcelVal = parsedAmount / installmentsCount
                                Text(
                                    text = "${installmentsCount}x de ${parcelVal.toBrl()}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AccentGreen,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                        Switch(
                            checked = isInstallment,
                            onCheckedChange = { isInstallment = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = SurfaceWhite,
                                checkedTrackColor = AccentPrimary,
                                uncheckedThumbColor = NeutralMedium,
                                uncheckedTrackColor = SurfaceVariantWhite
                            ),
                            modifier = Modifier.testTag("installment_switch")
                        )
                    }

                    if (isInstallment) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            listOf(2, 3, 4, 6, 10, 12).forEach { count ->
                                val isSelected = installmentsCount == count
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(40.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { installmentsCount = count },
                                    color = if (isSelected) AccentPrimary else SurfaceVariantWhite,
                                    border = if (isSelected) null else BorderStroke(1.dp, NeutralBorder),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "${count}x",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) SurfaceWhite else NeutralDark
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Confirm Button
            val cardObj = availableCards.find { it.id == selectedCardId }
            PrimaryButton(
                text = if (initialGasto == null) "CONFIRMAR GASTO" else "SALVAR ALTERAÇÕES",
                enabled = parsedAmount > 0,
                onClick = {
                    onSaveGasto(
                        description.ifEmpty { selectedCategory },
                        parsedAmount,
                        selectedMethod,
                        if (selectedMethod == PaymentMethod.CARTAO) selectedCardId else null,
                        if (selectedMethod == PaymentMethod.CARTAO) cardObj?.name else null,
                        selectedCategory,
                        selectedDateStr,
                        if (selectedMethod == PaymentMethod.CARTAO && isInstallment) installmentsCount else 1
                    )
                },
                testTag = "confirm_save_gasto_button"
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
