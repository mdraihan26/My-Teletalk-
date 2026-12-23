package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LocalAppStrings
import com.example.data.OfferCategory
import com.example.data.OfferItem
import com.example.data.TelecomTransaction
import com.example.data.TeletalkCatalog
import com.example.data.UserAccount
import com.example.data.UserNotification
import com.example.ui.components.EmptyStateView
import com.example.ui.components.OfferPackageCard
import com.example.ui.components.TeletalkSubScreenTopBar
import com.example.ui.components.TeletalkWordmark
import com.example.ui.components.formatCurrency
import com.example.ui.theme.AlertRed
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.TeleplanMinutes
import com.example.ui.theme.TeletalkGreen
import com.example.ui.theme.TeletalkGreenContainer
import com.example.ui.theme.TeletalkGreenDark
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun UsageHistoryScreen(
    transactions: List<TelecomTransaction>,
    onDelete: (String) -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val dateFmt = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TeletalkSubScreenTopBar(title = strings.usagesHistory, onBack = onBack)
        if (transactions.isEmpty()) {
            EmptyStateView(icon = Icons.Rounded.History, message = strings.noTransactions)
        } else {
            LazyColumn(
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(transactions, key = { it.id }) { tx ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(tx.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(tx.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                tx.createdAt?.toDate()?.let { date ->
                                    Text(dateFmt.format(date), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = formatCurrency(tx.amount),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (tx.type == "RECHARGE" || tx.type == "BONUS") TeletalkGreen else MaterialTheme.colorScheme.onSurface
                                )
                                if (tx.pointsDelta != 0L) {
                                    Text(
                                        text = if (tx.pointsDelta > 0) "+${tx.pointsDelta} Pts" else "${tx.pointsDelta} Pts",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TeletalkGreenDark
                                    )
                                }
                            }
                            IconButton(onClick = { onDelete(tx.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TelePointsScreen(
    account: UserAccount,
    onRedeemOffer: (OfferItem) -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val freeOffers = remember { TeletalkCatalog.offers.filter { it.category == OfferCategory.FREE } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TeletalkSubScreenTopBar(title = strings.telePoints, onBack = onBack)
        LazyColumn(
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = TeletalkGreen),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = Color(0xFFFFE082), modifier = Modifier.size(44.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(strings.availableTelePoints, color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.titleSmall)
                        Text("${account.telePoints}", color = Color.White, fontSize = 38.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "Earn points on every Recharge, Offer & Teleplan!",
                            color = Color.White.copy(alpha = 0.88f),
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            item {
                Text(strings.freeOffers, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            items(freeOffers, key = { it.id }) { offer ->
                OfferPackageCard(offer = offer, onActivateClick = { onRedeemOffer(offer) })
            }
        }
    }
}

@Composable
fun NotificationsScreen(
    notifications: List<UserNotification>,
    onMarkSeen: (String) -> Unit,
    onDelete: (String) -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val dateFmt = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TeletalkSubScreenTopBar(title = strings.notifications, onBack = onBack)
        if (notifications.isEmpty()) {
            EmptyStateView(icon = Icons.Rounded.NotificationsNone, message = strings.noNotifications)
        } else {
            LazyColumn(
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(notifications, key = { it.id }) { notif ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (notif.seen) MaterialTheme.colorScheme.surface
                            else TeletalkGreenContainer.copy(alpha = 0.35f)
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                        modifier = Modifier.clickable { if (!notif.seen) onMarkSeen(notif.id) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(notif.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(notif.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                notif.createdAt?.toDate()?.let { date ->
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(dateFmt.format(date), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            if (!notif.seen) {
                                IconButton(onClick = { onMarkSeen(notif.id) }) {
                                    Icon(Icons.Rounded.DoneAll, contentDescription = "Mark read", tint = TeletalkGreen)
                                }
                            }
                            IconButton(onClick = { onDelete(notif.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SearchOffersScreen(
    onOfferSelected: (OfferItem) -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    var query by remember { mutableStateOf("") }
    val results = remember(query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) TeletalkCatalog.offers.take(12)
        else TeletalkCatalog.offers.filter {
            it.dataLabel.lowercase().contains(q) ||
                "${it.minutes} min".contains(q) ||
                "${it.sms} sms".contains(q) ||
                it.validityLabel.lowercase().contains(q) ||
                "৳${it.priceBdt}".contains(q) ||
                it.category.labelKey.lowercase().contains(q)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TeletalkSubScreenTopBar(title = strings.search, onBack = onBack)
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search GB, Min, SMS, ৳price...") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        )
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(results, key = { it.id }) { offer ->
                OfferPackageCard(offer = offer, onActivateClick = { onOfferSelected(offer) })
            }
        }
    }
}

@Composable
fun ReferAndWinScreen(account: UserAccount, onBack: () -> Unit) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val code = account.referralCode.ifBlank { "TT-MYAPP" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TeletalkSubScreenTopBar(title = strings.referAndWin, onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            TeletalkWordmark()
            Spacer(modifier = Modifier.height(22.dp))
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Your Referral Code", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        color = TeletalkGreenContainer,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = code,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = TeletalkGreenDark,
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        "Share this code with friends to earn bonus TelePoints on My Teletalk!",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = {
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "Join My Teletalk using my referral code: $code")
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Share Referral Code"))
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = TeletalkGreen),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Share Code", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun LocationsScreen(title: String, filterType: String?, onBack: () -> Unit) {
    val context = LocalContext.current
    val locations = remember(filterType) {
        if (filterType == null) TeletalkCatalog.serviceLocations
        else TeletalkCatalog.serviceLocations.filter { it.type == filterType }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TeletalkSubScreenTopBar(title = title, onBack = onBack)
        LazyColumn(
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(locations, key = { it.id }) { loc ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = AlertRed)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(loc.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("${loc.type} • ${loc.city}", style = MaterialTheme.typography.labelSmall, color = TeletalkGreenDark)
                            }
                            IconButton(
                                onClick = {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${loc.phone}")))
                                    }
                                }
                            ) {
                                Icon(Icons.Rounded.Call, contentDescription = "Call", tint = TeletalkGreen)
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(loc.address, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Hours: ${loc.hours}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
fun EmergencyServicesScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TeletalkSubScreenTopBar(title = strings.emergencyPublicService, onBack = onBack)
        LazyColumn(
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(TeletalkCatalog.emergencyServices, key = { it.id }) { service ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${service.hotline}")))
                            }
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(AlertRed.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Call, contentDescription = null, tint = AlertRed)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(service.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(service.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Surface(color = AlertRed, shape = RoundedCornerShape(10.dp)) {
                            Text(
                                text = service.hotline,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WeatherScreen(city: String, onBack: () -> Unit) {
    val strings = LocalAppStrings.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TeletalkSubScreenTopBar(title = strings.weather, onBack = onBack)
        LazyColumn(
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = InfoBlue),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Rounded.WbSunny, contentDescription = null, tint = TeleplanMinutes, modifier = Modifier.size(56.dp))
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(city.ifBlank { "Dhaka, Bangladesh" }, color = Color.White, style = MaterialTheme.typography.titleMedium)
                        Text("24°C", color = Color.White, fontSize = 44.sp, fontWeight = FontWeight.Bold)
                        Text("Partly Cloudy • Seasonal Outlook", color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            items(TeletalkCatalog.weatherForecast) { day ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Cloud, contentDescription = null, tint = InfoBlue)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(day.day, fontWeight = FontWeight.Bold)
                                Text(day.condition, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(day.tempRange, fontWeight = FontWeight.SemiBold)
                            Text("Rain: ${day.rainChance}", style = MaterialTheme.typography.labelSmall, color = InfoBlue)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DigitalServicesScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TeletalkSubScreenTopBar(title = strings.digitalServices, onBack = onBack)
        LazyColumn(
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(TeletalkCatalog.digitalServices, key = { it.id }) { item ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(item.url)))
                            }
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(item.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = "Open", tint = TeletalkGreen)
                    }
                }
            }
        }
    }
}

@Composable
fun AboutTeletalkScreen(onBack: () -> Unit) {
    val strings = LocalAppStrings.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TeletalkSubScreenTopBar(title = strings.about, onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            TeletalkWordmark()
            Spacer(modifier = Modifier.height(10.dp))
            Text("My Teletalk • Updated Edition v2.0", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(14.dp))
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Text(
                    text = strings.carrierDisclaimer,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(20.dp)
                )
            }
        }
    }
}
