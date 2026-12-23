package com.example.ui.screens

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import com.example.data.LocalAppStrings
import com.example.data.TeletalkCatalog
import com.example.data.UserAccount
import com.example.ui.components.TeletalkSubScreenTopBar
import com.example.ui.theme.TeleplanInternet
import com.example.ui.theme.TeleplanMinutes
import com.example.ui.theme.TeleplanSms
import com.example.ui.theme.TeleplanValidity
import com.example.ui.theme.TeletalkGreen

@Composable
fun TeleplanScreen(
    account: UserAccount,
    onBack: () -> Unit,
    onActivatePlan: (
        dataMb: Double,
        dataLabel: String,
        minutes: Int,
        sms: Int,
        validityDays: Int,
        price: Double,
        onDone: () -> Unit
    ) -> Unit
) {
    val strings = LocalAppStrings.current
    var selectedDataIndex by remember { mutableIntStateOf(0) }
    var selectedMinutes by remember { mutableIntStateOf(0) }
    var selectedValidity by remember { mutableIntStateOf(3) }
    var selectedSms by remember { mutableIntStateOf(0) }
    var showConfirm by remember { mutableStateOf(false) }

    val (dataMb, dataLabel) = TeletalkCatalog.teleplanInternetOptions[selectedDataIndex]
    val livePrice = remember(dataMb, selectedMinutes, selectedSms, selectedValidity) {
        TeletalkCatalog.calculateTeleplanPrice(dataMb, selectedMinutes, selectedSms, selectedValidity)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        TeletalkSubScreenTopBar(title = strings.teleplan, onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            TeleplanSectionRow(
                title = strings.internet,
                valueLabel = dataLabel,
                accentColor = TeleplanInternet,
                options = TeletalkCatalog.teleplanInternetOptions.map { it.second },
                selectedIndex = selectedDataIndex,
                onSelect = { selectedDataIndex = it }
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            TeleplanSectionRow(
                title = strings.minutes,
                valueLabel = "$selectedMinutes Min",
                accentColor = TeleplanMinutes,
                options = TeletalkCatalog.teleplanMinuteOptions.map { it.toString() },
                selectedIndex = TeletalkCatalog.teleplanMinuteOptions.indexOf(selectedMinutes),
                onSelect = { selectedMinutes = TeletalkCatalog.teleplanMinuteOptions[it] }
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            TeleplanSectionRow(
                title = strings.validity,
                valueLabel = "$selectedValidity Days",
                accentColor = TeleplanValidity,
                options = TeletalkCatalog.teleplanValidityOptions.map { it.toString() },
                selectedIndex = TeletalkCatalog.teleplanValidityOptions.indexOf(selectedValidity),
                onSelect = { selectedValidity = TeletalkCatalog.teleplanValidityOptions[it] }
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            TeleplanSectionRow(
                title = strings.sms,
                valueLabel = "$selectedSms SMS",
                accentColor = TeleplanSms,
                options = TeletalkCatalog.teleplanSmsOptions.map { it.toString() },
                selectedIndex = TeletalkCatalog.teleplanSmsOptions.indexOf(selectedSms),
                onSelect = { selectedSms = TeletalkCatalog.teleplanSmsOptions[it] }
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Sticky Bottom Summary Bar matching Teletalk Teleplan
        Surface(
            shadowElevation = 10.dp,
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(74.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 14.dp, end = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    DotSummary(TeleplanInternet, dataLabel)
                    DotSummary(TeleplanMinutes, "$selectedMinutes Min")
                    DotSummary(TeleplanSms, "$selectedSms SMS")
                }

                Box(
                    modifier = Modifier
                        .height(48.dp)
                        .width(1.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant)
                )

                Text(
                    text = "$selectedValidity Days",
                    style = MaterialTheme.typography.labelLarge,
                    color = TeleplanValidity,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )

                Box(
                    modifier = Modifier
                        .height(48.dp)
                        .width(1.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant)
                )

                Text(
                    text = "৳$livePrice",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )

                Button(
                    onClick = { if (livePrice > 0.0) showConfirm = true },
                    enabled = livePrice > 0.0,
                    shape = RoundedCornerShape(0.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = TeletalkGreen),
                    modifier = Modifier
                        .height(74.dp)
                        .width(116.dp)
                        .testTag("teleplan_continue_button")
                ) {
                    Text(
                        text = strings.continueText,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
        }
    }

    if (showConfirm) {
        AlertDialog(
            onDismissRequest = { showConfirm = false },
            title = { Text("Activate Teleplan", fontWeight = FontWeight.Bold) },
            text = {
                Text("Activate $dataLabel + $selectedMinutes Min + $selectedSms SMS ($selectedValidity Days) for ৳$livePrice? Current balance: ৳${String.format("%.2f", account.balance)}.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirm = false
                        onActivatePlan(
                            dataMb, dataLabel, selectedMinutes, selectedSms, selectedValidity, livePrice
                        ) {
                            selectedDataIndex = 0
                            selectedMinutes = 0
                            selectedSms = 0
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TeletalkGreen)
                ) {
                    Text(strings.confirm)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirm = false }) { Text(strings.cancel) }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TeleplanSectionRow(
    title: String,
    valueLabel: String,
    accentColor: Color,
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 18.dp),
        verticalAlignment = Alignment.Top
    ) {
        Column(modifier = Modifier.width(88.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = valueLabel,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = accentColor
            )
        }
        FlowRow(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            options.forEachIndexed { idx, label ->
                val selected = idx == selectedIndex
                Surface(
                    shape = CircleShape,
                    color = if (selected) accentColor else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        if (selected) accentColor else MaterialTheme.colorScheme.outlineVariant
                    ),
                    shadowElevation = if (selected) 3.dp else 0.dp,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .clickable { onSelect(idx) }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DotSummary(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}
