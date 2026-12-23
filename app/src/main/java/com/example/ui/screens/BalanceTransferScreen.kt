package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContactPhone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.LocalAppStrings
import com.example.data.TeletalkCatalog
import com.example.data.UserAccount
import com.example.ui.components.TeletalkSubScreenTopBar
import com.example.ui.components.TeletalkWordmark
import com.example.ui.components.formatCurrency
import com.example.ui.theme.AlertRed
import com.example.ui.theme.TeletalkGreen
import com.example.ui.theme.TeletalkGreenContainer
import com.example.ui.theme.TeletalkGreenDark
import kotlin.random.Random

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BalanceTransferScreen(
    account: UserAccount,
    isBusy: Boolean,
    onBack: () -> Unit,
    onTransferConfirmed: (recipientPhone: String, amount: Int, onDone: () -> Unit) -> Unit
) {
    val strings = LocalAppStrings.current
    var recipient by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    var showOtpDialog by remember { mutableStateOf(false) }
    var generatedOtp by remember { mutableStateOf("") }
    var otpInput by remember { mutableStateOf("") }
    var otpError by remember { mutableStateOf<String?>(null) }

    val parsedAmount = amountText.toIntOrNull() ?: 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        TeletalkSubScreenTopBar(
            title = strings.balanceTransfer.replace("\n", " "),
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TeletalkWordmark()
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "${strings.accountBalance}: ${formatCurrency(account.balance)}",
                style = MaterialTheme.typography.labelLarge,
                color = TeletalkGreenDark
            )

            Spacer(modifier = Modifier.height(26.dp))

            Column(modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth()) {
                OutlinedTextField(
                    value = recipient,
                    onValueChange = {
                        recipient = it.filter { c -> c.isDigit() }.take(15)
                        localError = null
                    },
                    label = { Text(strings.enterRecipientPhone) },
                    singleLine = true,
                    shape = RoundedCornerShape(28.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    trailingIcon = {
                        IconButton(
                            onClick = { recipient = "01572925327" }
                        ) {
                            Icon(Icons.Rounded.ContactPhone, contentDescription = "Sample recipient")
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("transfer_phone_input")
                )

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = strings.suggestedAmount,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TeletalkCatalog.suggestedAmounts.take(5).forEach { preset ->
                        val selected = parsedAmount == preset
                        FilterChip(
                            selected = selected,
                            onClick = {
                                amountText = preset.toString()
                                localError = null
                            },
                            label = {
                                Text(
                                    text = "৳$preset",
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            shape = RoundedCornerShape(22.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = TeletalkGreenContainer,
                                selectedLabelColor = TeletalkGreenDark
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = MaterialTheme.colorScheme.outlineVariant,
                                selectedBorderColor = TeletalkGreen
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = amountText,
                    onValueChange = {
                        amountText = it.filter { c -> c.isDigit() }.take(5)
                        localError = null
                    },
                    label = { Text(strings.enterTransferAmount) },
                    prefix = { Text("৳ ") },
                    singleLine = true,
                    shape = RoundedCornerShape(28.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("transfer_amount_input")
                )

                if (localError != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = localError!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        when {
                            recipient.length < 10 -> localError = "Enter a valid recipient phone number."
                            parsedAmount < 10 -> localError = "Minimum transfer amount is ৳10."
                            parsedAmount > account.balance -> localError = strings.insufficientBalance
                            else -> {
                                generatedOtp = Random.nextInt(100000, 999999).toString()
                                otpInput = ""
                                otpError = null
                                showOtpDialog = true
                            }
                        }
                    },
                    enabled = !isBusy,
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = TeletalkGreen),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("transfer_submit_button")
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                    } else {
                        Text(
                            text = strings.transferAction(parsedAmount),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    if (showOtpDialog) {
        Dialog(onDismissRequest = { showOtpDialog = false }) {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Green header bar with red close circle matching screenshot
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(TeletalkGreen)
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { showOtpDialog = false }) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(AlertRed),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = strings.close,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = strings.otpTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            color = TeletalkGreenContainer.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "In-app code (no carrier SMS): $generatedOtp",
                                style = MaterialTheme.typography.labelLarge,
                                color = TeletalkGreenDark,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        OutlinedTextField(
                            value = otpInput,
                            onValueChange = {
                                otpInput = it.filter { c -> c.isDigit() }.take(6)
                                otpError = null
                            },
                            label = { Text(strings.otpPlaceholder) },
                            singleLine = true,
                            shape = RoundedCornerShape(28.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("otp_input")
                        )
                        if (otpError != null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = otpError!!,
                                color = AlertRed,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }

                    Button(
                        onClick = {
                            if (otpInput == generatedOtp) {
                                showOtpDialog = false
                                onTransferConfirmed(recipient, parsedAmount) {
                                    recipient = ""
                                    amountText = ""
                                }
                            } else {
                                otpError = "Invalid OTP. Enter $generatedOtp."
                            }
                        },
                        shape = RoundedCornerShape(0.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = TeletalkGreen),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("otp_send_button")
                    ) {
                        Text(
                            text = strings.send,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
