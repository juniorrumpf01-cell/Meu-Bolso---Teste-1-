package com.example.ui.dialogs

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Cartao
import com.example.data.model.PaymentMethod
import com.example.data.voice.ParsedVoiceExpense
import com.example.ui.components.CategoryIcon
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
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun VoiceExpenseDialog(
    parsedExpense: ParsedVoiceExpense?,
    availableCards: List<Cartao>,
    onDismiss: () -> Unit,
    onProcessVoiceText: (String) -> Unit,
    onUpdateParsedExpense: (
        amount: Double?,
        paymentMethod: PaymentMethod?,
        matchedCard: Cartao?,
        category: String?,
        description: String,
        date: String
    ) -> Unit,
    onConfirmExpense: () -> Unit,
    onEditManually: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current

    var isListening by remember { mutableStateOf(false) }
    var recognizedText by remember { mutableStateOf("") }
    var speechRecognizer by remember { mutableStateOf<SpeechRecognizer?>(null) }
    var textInputFallback by remember { mutableStateOf("") }

    // Launcher for speech recognition intent
    val speechIntentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val firstResult = spoken?.firstOrNull()
            if (!firstResult.isNullOrBlank()) {
                recognizedText = firstResult
                onProcessVoiceText(firstResult)
            }
        }
        isListening = false
    }

    // Permission launcher for Record Audio
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            try {
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, "pt-BR")
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "pt-BR")
                    putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, "pt-BR")
                    putExtra(RecognizerIntent.EXTRA_PROMPT, "Fale o seu gasto (ex: Gastei 89 reais e 90 centavos no Nubank no mercado)")
                }
                isListening = true
                speechIntentLauncher.launch(intent)
            } catch (e: Exception) {
                isListening = false
            }
        }
    }

    fun startListening() {
        permissionLauncher.launch(android.Manifest.permission.RECORD_AUDIO)
    }

    // Pulsing animation for microphone
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(700),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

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
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "REGISTRAR POR VOZ",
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

            // Microphone Big Button / Animation
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .scale(if (isListening) pulseScale else 1f)
                    .background(if (isListening) AccentGreenLight else SurfaceVariantWhite)
                    .clickable { startListening() }
                    .testTag("voice_record_mic_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Mic,
                    contentDescription = "Microfone",
                    modifier = Modifier.size(44.dp),
                    tint = if (isListening) AccentGreen else AccentPrimary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = if (isListening) "Ouvindo... Fale agora!" else "Toque no microfone para falar",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (isListening) AccentGreen else NeutralDark
            )

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Ex: “Gastei 89 reais e 90 centavos no Nubank no mercado.”",
                style = MaterialTheme.typography.bodySmall,
                color = NeutralLight,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Quick Example Chips for instantaneous one-touch test
            Text(
                text = "OU TESTE COM EXEMPLOS PRONTOS:",
                style = MaterialTheme.typography.labelSmall,
                color = NeutralMedium,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    "Gastei 89 reais e 90 centavos no Nubank no mercado",
                    "Gastei 35 reais por Pix no almoço",
                    "Paguei 120 reais no Itaú no supermercado",
                    "Gastei 50 reais no Uber pelo Pix",
                    "Comprei uma camiseta de 90 reais no Nubank",
                    "Paguei 30 reais em dinheiro no café",
                    "Gastei 50 reais no cartão",
                    "Gastei 30 reais"
                ).forEach { example ->
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                textInputFallback = example
                                onProcessVoiceText(example)
                            },
                        color = SurfaceVariantWhite,
                        border = BorderStroke(1.dp, NeutralBorder),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "“$example”",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeutralDark,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Text input fallback
            OutlinedTextField(
                value = textInputFallback,
                onValueChange = { textInputFallback = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("voice_text_fallback_input"),
                placeholder = { Text("Ou digite o que você falou...", color = NeutralLight) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = {
                    if (textInputFallback.isNotBlank()) {
                        onProcessVoiceText(textInputFallback)
                    }
                }),
                trailingIcon = {
                    if (textInputFallback.isNotBlank()) {
                        IconButton(onClick = { onProcessVoiceText(textInputFallback) }) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Interpretar",
                                tint = AccentPrimary
                            )
                        }
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AccentPrimary,
                    unfocusedBorderColor = NeutralBorder
                )
            )

            // INTERPRETATION SECTION ("ENTENDI ASSIM:")
            if (parsedExpense != null) {
                Spacer(modifier = Modifier.height(24.dp))

                MeuBolsoCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("voice_interpreted_card"),
                    backgroundColor = SurfaceVariantWhite,
                    borderColor = AccentPrimary.copy(alpha = 0.3f)
                ) {
                    Text(
                        text = "ENTENDI ASSIM:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = NeutralMedium,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // 1. Amount
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Valor:",
                            style = MaterialTheme.typography.bodyMedium,
                            color = NeutralMedium
                        )
                        Text(
                            text = (parsedExpense.amount ?: 0.0).toBrl(),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = NeutralDark
                        )
                    }

                    // 2. Forma de Pagamento / Cartão
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Forma:",
                            style = MaterialTheme.typography.bodyMedium,
                            color = NeutralMedium
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (parsedExpense.paymentMethod != null) {
                                PaymentMethodIcon(paymentMethod = parsedExpense.paymentMethod)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (parsedExpense.paymentMethod == PaymentMethod.CARTAO && parsedExpense.matchedCard != null) {
                                        parsedExpense.matchedCard.name
                                    } else {
                                        parsedExpense.paymentMethod.label
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NeutralDark
                                )
                            } else {
                                Text(
                                    text = "Não identificada",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = NeutralLight
                                )
                            }
                        }
                    }

                    // 3. Category & Description
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Categoria:",
                            style = MaterialTheme.typography.bodyMedium,
                            color = NeutralMedium
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CategoryIcon(category = parsedExpense.category, size = 16.dp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = parsedExpense.category ?: "Outros",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Medium,
                                color = NeutralDark
                            )
                        }
                    }

                    // 4. Data
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Data:",
                            style = MaterialTheme.typography.bodyMedium,
                            color = NeutralMedium
                        )
                        Text(
                            text = "Hoje",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = NeutralDark
                        )
                    }

                    // Incomplete voice prompt handling
                    if (parsedExpense.needsPaymentMethod) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "COMO VOCÊ PAGOU?",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = NeutralDark
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            PaymentMethod.entries.forEach { method ->
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(38.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable {
                                            val defaultCard = if (method == PaymentMethod.CARTAO) availableCards.firstOrNull() else null
                                            onUpdateParsedExpense(
                                                parsedExpense.amount,
                                                method,
                                                defaultCard,
                                                parsedExpense.category,
                                                parsedExpense.description,
                                                parsedExpense.date
                                            )
                                        },
                                    color = SurfaceWhite,
                                    border = BorderStroke(1.dp, NeutralBorder),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = method.label.uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = NeutralDark
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (parsedExpense.needsCard && availableCards.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "QUAL CARTÃO?",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = NeutralDark
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            availableCards.forEach { card ->
                                val isSelected = parsedExpense.matchedCard?.id == card.id
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        onUpdateParsedExpense(
                                            parsedExpense.amount,
                                            PaymentMethod.CARTAO,
                                            card,
                                            parsedExpense.category,
                                            parsedExpense.description,
                                            parsedExpense.date
                                        )
                                    },
                                    label = { Text(card.name) },
                                    shape = RoundedCornerShape(8.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = AccentPrimary,
                                        selectedLabelColor = SurfaceWhite,
                                        containerColor = SurfaceWhite,
                                        labelColor = NeutralDark
                                    )
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Actions: CONFIRMAR and EDITAR
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SecondaryButton(
                        text = "EDITAR",
                        onClick = onEditManually,
                        modifier = Modifier.weight(1f),
                        leadingIcon = Icons.Default.Edit,
                        testTag = "voice_edit_button"
                    )

                    PrimaryButton(
                        text = "CONFIRMAR",
                        enabled = parsedExpense.isComplete,
                        onClick = onConfirmExpense,
                        modifier = Modifier.weight(1.3f),
                        leadingIcon = Icons.Default.Check,
                        testTag = "voice_confirm_button"
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
