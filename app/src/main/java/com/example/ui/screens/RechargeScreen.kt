package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContactPhone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.LocalAppStrings
import com.example.data.TeletalkCatalog
import com.example.data.UserAccount
import com.example.ui.components.TeletalkDashboardHeader
import com.example.ui.components.TeletalkWordmark
import com.example.ui.components.formatCurrency
import com.example.ui.theme.TeletalkGreen
import com.example.ui.theme.TeletalkGreenContainer
import com.example.ui.theme.TeletalkGreenDark

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RechargeScreen(
    account: UserAccount,
    unreadNotifications: Int,
    isBusy: Boolean,
    onRechargeSubmit: (phone: String, amount: Int, onDone: () -> Unit) -> Unit,
    onNavigateProfile: () -> Unit,
    onNavigatePoints: () -> Unit,
    onNavigateNotifications: () -> Unit,
    onNavigateSearch: () -> Unit,
    prefillAmount: Int? = null,
    onPrefillConsumed: () -> Unit = {}
) {
    val strings = LocalAppStrings.current
    var phone by remember(account.phoneNumber) { mutableStateOf(account.phoneNumber.ifBlank { "01575880456" }) }
    var amountText by remember { mutableStateOf("") }
    var showConfirmDialog by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(prefillAmount) {
        if (prefillAmount != null && prefillAmount > 0) {
            amountText = prefillAmount.toString()
            localError = null
            onPrefillConsumed()
        }
    }

    val parsedAmount = amountText.toIntOrNull() ?: 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        TeletalkDashboardHeader(
            userName = account.displayName.ifBlank { "Teletalk Subscriber" },
            phoneNumber = account.phoneNumber.ifBlank { "01575880456" },
            unreadCount = unreadNotifications,
            onProfileClick = onNavigateProfile,
            onPointsClick = onNavigatePoints,
            onNotificationsClick = onNavigateNotifications,
            onSearchClick = onNavigateSearch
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
                    value = phone,
                    onValueChange = {
                        phone = it.filter { c -> c.isDigit() }.take(15)
                        localError = null
                    },
                    label = { Text(strings.enterPhone) },
                    singleLine = true,
                    shape = RoundedCornerShape(28.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    trailingIcon = {
                        IconButton(
                            onClick = { phone = account.phoneNumber.ifBlank { "01575880456" } }
                        ) {
                            Icon(
                                Icons.Rounded.ContactPhone,
                                contentDescription = "Use my number",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("recharge_phone_input")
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
                    TeletalkCatalog.suggestedAmounts.forEach { preset ->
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
                            ),
                            modifier = Modifier.testTag("recharge_chip_$preset")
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
                    label = { Text(strings.enterRechargeAmount) },
                    prefix = { Text("৳ ") },
                    singleLine = true,
                    shape = RoundedCornerShape(28.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("recharge_amount_input")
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
                            phone.length < 10 -> localError = "Enter a valid Teletalk phone number."
                            parsedAmount < 10 -> localError = "Minimum recharge amount is ৳10."
                            else -> showConfirmDialog = true
                        }
                    },
                    enabled = !isBusy,
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = TeletalkGreen),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("recharge_next_button")
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = if (parsedAmount > 0) "${strings.next} • ৳$parsedAmount" else strings.next,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Earn 1 TelePoint for every ৳5 recharged",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            title = { Text(strings.recharge, fontWeight = FontWeight.Bold) },
            text = {
                Text("Add ৳$parsedAmount to $phone? You will also earn ${maxOf(1, parsedAmount / 5)} TelePoints in your cloud-synced account.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmDialog = false
                        onRechargeSubmit(phone, parsedAmount) {
                            amountText = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TeletalkGreen)
                ) {
                    Text(strings.confirm)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}
