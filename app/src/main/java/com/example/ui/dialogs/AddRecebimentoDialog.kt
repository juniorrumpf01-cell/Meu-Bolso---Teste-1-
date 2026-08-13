package com.example.ui.dialogs

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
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
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Recebimento
import com.example.ui.components.PrimaryButton
import com.example.ui.theme.AccentPrimary
import com.example.ui.theme.NeutralBorder
import com.example.ui.theme.NeutralDark
import com.example.ui.theme.NeutralLight
import com.example.ui.theme.NeutralMedium
import com.example.ui.theme.SurfaceVariantWhite
import com.example.ui.theme.SurfaceWhite
import java.time.LocalDate

val INCOME_SUGGESTIONS = listOf(
    "Empresa", "Salário", "Freelance", "Comissão", "Venda", "Reembolso", "Extra"
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddRecebimentoDialog(
    initialRecebimento: Recebimento? = null,
    currentYearMonthStr: String,
    onDismiss: () -> Unit,
    onSaveRecebimento: (
        title: String,
        amount: Double,
        dayOfMonth: Int,
        isRecurring: Boolean
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var title by remember { mutableStateOf(initialRecebimento?.title ?: "") }
    var amountText by remember {
        mutableStateOf(
            if (initialRecebimento != null) String.format(java.util.Locale.US, "%.2f", initialRecebimento.amount)
            else ""
        )
    }
    var dayOfMonth by remember {
        mutableIntStateOf(initialRecebimento?.dayOfMonth ?: LocalDate.now().dayOfMonth.coerceIn(1, 31))
    }
    var isRecurring by remember { mutableStateOf(initialRecebimento?.isRecurring ?: true) }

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
                    text = if (initialRecebimento == null) "+ ADICIONAR RECEBIMENTO" else "EDITAR RECEBIMENTO",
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

            // Title: De onde vem?
            Text(
                text = "DE ONDE VEM?",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = NeutralMedium,
                letterSpacing = 0.8.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("recebimento_title_input"),
                placeholder = { Text("Ex: Empresa, Salário, Freelance...", color = NeutralLight) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AccentPrimary,
                    unfocusedBorderColor = NeutralBorder
                )
            )

            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                INCOME_SUGGESTIONS.forEach { suggestion ->
                    val isSelected = title.equals(suggestion, ignoreCase = true)
                    FilterChip(
                        selected = isSelected,
                        onClick = { title = suggestion },
                        label = { Text(suggestion, style = MaterialTheme.typography.labelSmall) },
                        shape = RoundedCornerShape(8.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AccentPrimary,
                            selectedLabelColor = SurfaceWhite,
                            containerColor = SurfaceVariantWhite,
                            labelColor = NeutralDark
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = NeutralBorder
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Amount Input
            Text(
                text = "VALOR",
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
                    .testTag("recebimento_amount_input"),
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

            // Day of Month Selection
            Text(
                text = "DIA DO RECEBIMENTO",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = NeutralMedium,
                letterSpacing = 0.8.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(5, 10, 15, 20, 25, 30).forEach { quickDay ->
                    val isDaySelected = dayOfMonth == quickDay
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { dayOfMonth = quickDay },
                        color = if (isDaySelected) AccentPrimary else SurfaceVariantWhite,
                        border = if (isDaySelected) null else BorderStroke(1.dp, NeutralBorder),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "Dia $quickDay",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isDaySelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isDaySelected) SurfaceWhite else NeutralDark
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = dayOfMonth.toString(),
                onValueChange = { str ->
                    val num = str.toIntOrNull()
                    if (num != null && num in 1..31) {
                        dayOfMonth = num
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Outro dia específico (1 a 31)", style = MaterialTheme.typography.bodySmall) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AccentPrimary,
                    unfocusedBorderColor = NeutralBorder
                )
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Recurring question: Esse recebimento se repete?
            Text(
                text = "ESSE RECEBIMENTO SE REPETE?",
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
                // Option 1: SIM, TODOS OS MESES
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { isRecurring = true }
                        .testTag("recurring_monthly_option"),
                    color = if (isRecurring) AccentPrimary else SurfaceVariantWhite,
                    border = if (isRecurring) null else BorderStroke(1.dp, NeutralBorder),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(6.dp)) {
                        Text(
                            text = "SIM, TODOS OS MESES",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isRecurring) FontWeight.Bold else FontWeight.Medium,
                            color = if (isRecurring) SurfaceWhite else NeutralDark,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }

                // Option 2: NÃO, APENAS UMA VEZ
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { isRecurring = false }
                        .testTag("one_time_option"),
                    color = if (!isRecurring) AccentPrimary else SurfaceVariantWhite,
                    border = if (!isRecurring) null else BorderStroke(1.dp, NeutralBorder),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(6.dp)) {
                        Text(
                            text = "NÃO, APENAS UMA VEZ",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (!isRecurring) FontWeight.Bold else FontWeight.Medium,
                            color = if (!isRecurring) SurfaceWhite else NeutralDark,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            PrimaryButton(
                text = if (initialRecebimento == null) "SALVAR RECEBIMENTO" else "SALVAR ALTERAÇÕES",
                enabled = title.isNotBlank() && parsedAmount > 0,
                onClick = {
                    onSaveRecebimento(
                        title.trim(),
                        parsedAmount,
                        dayOfMonth,
                        isRecurring
                    )
                },
                testTag = "confirm_save_recebimento_button"
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
