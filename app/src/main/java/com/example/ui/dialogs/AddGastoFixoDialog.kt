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
import com.example.data.model.GastoFixo
import com.example.data.model.PaymentMethod
import com.example.ui.components.CategoryIcon
import com.example.ui.components.PrimaryButton
import com.example.ui.theme.AccentPrimary
import com.example.ui.theme.NeutralBorder
import com.example.ui.theme.NeutralDark
import com.example.ui.theme.NeutralLight
import com.example.ui.theme.NeutralMedium
import com.example.ui.theme.SurfaceVariantWhite
import com.example.ui.theme.SurfaceWhite

val FIXED_SUGGESTIONS = listOf("Netflix", "Internet", "Aluguel", "Spotify", "Condomínio", "Academia", "Energia", "Água")

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddGastoFixoDialog(
    initialGastoFixo: GastoFixo? = null,
    onDismiss: () -> Unit,
    onSaveGastoFixo: (
        title: String,
        amount: Double,
        dayOfMonth: Int,
        category: String,
        paymentMethod: PaymentMethod
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var title by remember { mutableStateOf(initialGastoFixo?.title ?: "") }
    var amountText by remember {
        mutableStateOf(
            if (initialGastoFixo != null) String.format(java.util.Locale.US, "%.2f", initialGastoFixo.amount)
            else ""
        )
    }
    var dayOfMonth by remember { mutableIntStateOf(initialGastoFixo?.dayOfMonth ?: 10) }
    var selectedCategory by remember { mutableStateOf(initialGastoFixo?.category ?: "Assinaturas") }
    var selectedMethod by remember { mutableStateOf(initialGastoFixo?.paymentMethod ?: PaymentMethod.CARTAO) }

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
                    text = if (initialGastoFixo == null) "+ ADICIONAR GASTO FIXO" else "EDITAR GASTO FIXO",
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

            // Título
            Text(
                text = "NOME DO GASTO FIXO",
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
                    .testTag("fixed_title_input"),
                placeholder = { Text("Ex: Netflix, Internet, Aluguel...", color = NeutralLight) },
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
                FIXED_SUGGESTIONS.forEach { item ->
                    val isSelected = title.equals(item, ignoreCase = true)
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            title = item
                            if (item in listOf("Netflix", "Spotify")) selectedCategory = "Assinaturas"
                            if (item in listOf("Aluguel", "Condomínio", "Energia", "Água", "Internet")) selectedCategory = "Casa"
                        },
                        label = { Text(item, style = MaterialTheme.typography.labelSmall) },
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

            // Valor
            Text(
                text = "VALOR MENSAL",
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
                    .testTag("fixed_amount_input"),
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

            // Dia do vencimento
            Text(
                text = "DIA DE VENCIMENTO DO GASTO FIXO",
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
                listOf(5, 10, 15, 20, 25).forEach { d ->
                    val isSelected = dayOfMonth == d
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { dayOfMonth = d },
                        color = if (isSelected) AccentPrimary else SurfaceVariantWhite,
                        border = if (isSelected) null else BorderStroke(1.dp, NeutralBorder),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "Dia $d",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) SurfaceWhite else NeutralDark
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Categoria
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
                listOf("Assinaturas", "Casa", "Educação", "Saúde", "Outros").forEach { cat ->
                    val isCatSelected = selectedCategory == cat
                    FilterChip(
                        selected = isCatSelected,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat, style = MaterialTheme.typography.labelSmall) },
                        leadingIcon = {
                            CategoryIcon(category = cat, size = 14.dp, tint = if (isCatSelected) SurfaceWhite else NeutralDark)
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

            Spacer(modifier = Modifier.height(28.dp))

            PrimaryButton(
                text = if (initialGastoFixo == null) "SALVAR GASTO FIXO" else "SALVAR ALTERAÇÕES",
                enabled = title.isNotBlank() && parsedAmount > 0,
                onClick = {
                    onSaveGastoFixo(
                        title.trim(),
                        parsedAmount,
                        dayOfMonth,
                        selectedCategory,
                        selectedMethod
                    )
                },
                testTag = "confirm_save_fixed_button"
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
