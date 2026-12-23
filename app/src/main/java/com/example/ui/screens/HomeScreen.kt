package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DataSaverOff
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SimCard
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import com.example.R
import com.example.data.LocalAppStrings
import com.example.data.OfferCategory
import com.example.data.OfferItem
import com.example.data.SimSyncStatus
import com.example.data.TeletalkCatalog
import com.example.data.UserAccount
import com.example.ui.components.OfferPackageCard
import com.example.ui.components.QuickActionTile
import com.example.ui.components.TeletalkDashboardHeader
import com.example.ui.components.formatCurrency
import com.example.ui.components.formatDataBalance
import com.example.ui.theme.AlljobsEmerald
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.TeleplanMinutes
import com.example.ui.theme.TeleplanSms
import com.example.ui.theme.TeletalkGreen
import com.example.ui.theme.TeletalkGreenDark
import com.example.ui.theme.TeletalkGreenSoft
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    account: UserAccount,
    unreadNotifications: Int,
    simSyncStatus: SimSyncStatus = SimSyncStatus.Idle,
    onRequestAutoSimSync: () -> Unit = {},
    onOpenBalanceDialer: () -> Unit = {},
    onSyncFromSmsText: (String, () -> Unit) -> Unit = { _, _ -> },
    onUpdateManualBalance: (Double, () -> Unit) -> Unit = { _, _ -> },
    onNavigateRecharge: () -> Unit,
    onNavigateOffers: (OfferCategory) -> Unit,
    onNavigateTeleplan: () -> Unit,
    onNavigateAlljobs: () -> Unit,
    onNavigateTransfer: () -> Unit,
    onNavigateProfile: () -> Unit,
    onNavigatePoints: () -> Unit,
    onNavigateNotifications: () -> Unit,
    onNavigateSearch: () -> Unit,
    onNavigateGenZOffers: () -> Unit,
    onOfferSelected: (OfferItem) -> Unit
) {
    val strings = LocalAppStrings.current
    val isBn = strings.code == "bn"
    val featuredOffers = remember { TeletalkCatalog.offers.filter { it.isFeatured } }
    val adPagerState = rememberPagerState(pageCount = { 3 })
    var showSyncDialog by remember { mutableStateOf(false) }

    LaunchedEffect(adPagerState) {
        while (true) {
            delay(4500)
            val next = (adPagerState.currentPage + 1) % 3
            adPagerState.animateScrollToPage(next)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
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

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Balance Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_balance_card"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 18.dp, end = 16.dp, top = 16.dp, bottom = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = strings.accountBalance,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = formatCurrency(account.balance),
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Button(
                                onClick = onNavigateRecharge,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = TeletalkGreen),
                                contentPadding = PaddingValues(horizontal = 28.dp, vertical = 12.dp),
                                modifier = Modifier.testTag("home_recharge_button")
                            ) {
                                Text(
                                    text = strings.recharge,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }

                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clickable { showSyncDialog = true }
                                .padding(start = 16.dp, end = 4.dp)
                                .testTag("home_sim_sync_row"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            when (simSyncStatus) {
                                is SimSyncStatus.Syncing -> {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = TeletalkGreen
                                    )
                                }
                                is SimSyncStatus.Synced -> {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "SIM synced",
                                        tint = TeletalkGreen,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                else -> {
                                    Icon(
                                        imageVector = Icons.Rounded.SimCard,
                                        contentDescription = "Sync SIM balance",
                                        tint = TeletalkGreenDark,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = when (simSyncStatus) {
                                    is SimSyncStatus.Syncing ->
                                        if (isBn) "*152# থেকে ব্যালেন্স চেক হচ্ছে..." else "Checking live SIM balance (*152#)..."
                                    is SimSyncStatus.Synced -> simSyncStatus.message
                                    is SimSyncStatus.NeedsPermission ->
                                        if (isBn) "ফোনের আসল ব্যালেন্স দেখতে ট্যাপ করুন (*152#)" else "Tap to sync live SIM balance (*152#)"
                                    is SimSyncStatus.Unavailable ->
                                        if (isBn) "*152# ডায়াল বা SMS পেস্ট করে আপডেট করুন" else "Tap to dial *152# or update balance"
                                    is SimSyncStatus.Idle ->
                                        if (isBn) "লাইভ সিম ব্যালেন্স সিঙ্ক (*152#)" else "Sync live SIM balance (*152#)"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = if (simSyncStatus is SimSyncStatus.Synced) TeletalkGreenDark else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = onRequestAutoSimSync,
                                enabled = simSyncStatus !is SimSyncStatus.Syncing,
                                modifier = Modifier.testTag("home_sim_sync_refresh")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = if (isBn) "ব্যালেন্স রিফ্রেশ করুন" else "Refresh live balance",
                                    tint = TeletalkGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Usage Summary Strip
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onNavigateProfile),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp, horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        UsageMetricItem(
                            value = formatDataBalance(account.dataMb),
                            label = strings.internet,
                            progress = (account.dataMb / 10240.0).toFloat().coerceIn(0.05f, 1f),
                            barColor = TeletalkGreen,
                            modifier = Modifier.weight(1f)
                        )
                        VerticalDivider(
                            modifier = Modifier.height(34.dp),
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                        UsageMetricItem(
                            value = String.format("%.1f Min", account.minutes),
                            label = strings.minutes,
                            progress = (account.minutes / 500.0).toFloat().coerceIn(0.04f, 1f),
                            barColor = TeleplanMinutes,
                            modifier = Modifier.weight(1f)
                        )
                        VerticalDivider(
                            modifier = Modifier.height(34.dp),
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                        UsageMetricItem(
                            value = "${account.smsCount} SMS",
                            label = strings.sms,
                            progress = (account.smsCount / 200f).coerceIn(0.04f, 1f),
                            barColor = TeleplanSms,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Hero Gen Z Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(166.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onNavigateGenZOffers() }
                        .testTag("home_genz_banner")
                ) {
                    Image(
                        painter = painterResource(R.drawable.img_banner_genz_1798051583474),
                        contentDescription = strings.genzSub,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    0f to Color(0xCC0D3F11),
                                    0.58f to Color(0x88165A1A),
                                    1f to Color.Transparent
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(18.dp)
                            .fillMaxWidth(0.68f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            color = Color.White.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "GEN Z • 4G/5G",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Text(
                            text = strings.genzHeadline,
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 23.sp
                        )
                        Text(
                            text = strings.genzSub,
                            color = Color.White.copy(alpha = 0.92f),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            // 6-Item Quick Actions Grid
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            QuickActionTile(
                                icon = Icons.Rounded.Payments,
                                label = strings.recharge,
                                tint = TeletalkGreenDark,
                                containerColor = TeletalkGreenSoft,
                                onClick = onNavigateRecharge,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("quick_recharge")
                            )
                            QuickActionTile(
                                icon = Icons.Rounded.Language,
                                label = strings.internetPackages,
                                tint = TeletalkGreen,
                                containerColor = TeletalkGreenSoft,
                                onClick = { onNavigateOffers(OfferCategory.INTERNET) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("quick_internet")
                            )
                            QuickActionTile(
                                icon = Icons.Rounded.CardGiftcard,
                                label = strings.bundleOffers,
                                tint = AlljobsEmerald,
                                containerColor = Color(0xFFE1F3EE),
                                onClick = { onNavigateOffers(OfferCategory.BUNDLE) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("quick_bundle")
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth()) {
                            QuickActionTile(
                                icon = Icons.Rounded.DataSaverOff,
                                label = strings.teleplan,
                                tint = TeleplanSms,
                                containerColor = Color(0xFFFFF3E0),
                                onClick = onNavigateTeleplan,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("quick_teleplan")
                            )
                            QuickActionTile(
                                icon = Icons.Rounded.WorkOutline,
                                label = strings.alljobs,
                                tint = TeletalkGreenDark,
                                containerColor = Color(0xFFEBF5E3),
                                onClick = onNavigateAlljobs,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("quick_alljobs")
                            )
                            QuickActionTile(
                                icon = Icons.Rounded.SwapHoriz,
                                label = strings.balanceTransfer,
                                tint = InfoBlue,
                                containerColor = Color(0xFFE3F2FD),
                                onClick = onNavigateTransfer,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("quick_transfer")
                            )
                        }
                    }
                }
            }

            // Promo Ads Carousel
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = strings.ads,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalPager(
                            state = adPagerState,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(142.dp)
                                .clip(RoundedCornerShape(14.dp))
                        ) { page ->
                            when (page) {
                                0 -> PromoBannerSlide(
                                    imageRes = R.drawable.img_banner_teleplan_1798051583852,
                                    title = strings.teleplanPromo,
                                    subtitle = strings.teleplanPromoSub,
                                    darkOverlay = false,
                                    onClick = onNavigateTeleplan
                                )
                                1 -> PromoBannerSlide(
                                    imageRes = R.drawable.img_banner_network_1798051584625,
                                    title = strings.networkPromo,
                                    subtitle = strings.networkPromoSub,
                                    darkOverlay = true,
                                    onClick = { onNavigateOffers(OfferCategory.INTERNET) }
                                )
                                else -> PromoBannerSlide(
                                    imageRes = R.drawable.img_banner_genz_1798051583474,
                                    title = "${account.telePoints} ${strings.points}",
                                    subtitle = strings.freeOffers,
                                    darkOverlay = true,
                                    onClick = onNavigatePoints
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            repeat(3) { idx ->
                                val selected = adPagerState.currentPage == idx
                                Box(
                                    modifier = Modifier
                                        .padding(horizontal = 4.dp)
                                        .height(7.dp)
                                        .width(if (selected) 20.dp else 7.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (selected) TeletalkGreen
                                            else MaterialTheme.colorScheme.outlineVariant
                                        )
                                )
                            }
                        }
                    }
                }
            }

            // Offers Section Header
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.offers,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            TextButton(
                                onClick = { onNavigateOffers(OfferCategory.ALL) },
                                modifier = Modifier.testTag("home_view_more_offers")
                            ) {
                                Text(strings.viewMore, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        featuredOffers.forEach { offer ->
                            OfferPackageCard(
                                offer = offer,
                                onActivateClick = { onOfferSelected(offer) }
                            )
                        }
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                            modifier = Modifier.padding(top = 4.dp)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onNavigateOffers(OfferCategory.ALL) }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = strings.viewMore,
                                color = TeletalkGreen,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Teleplan Bottom Promo Card
            item {
                PromoBannerSlide(
                    imageRes = R.drawable.img_banner_teleplan_1798051583852,
                    title = strings.teleplanPromo,
                    subtitle = strings.teleplanPromoSub,
                    darkOverlay = false,
                    onClick = onNavigateTeleplan,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(136.dp)
                        .clip(RoundedCornerShape(18.dp))
                )
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }

    if (showSyncDialog) {
        SimBalanceSyncDialog(
            isBn = isBn,
            simSyncStatus = simSyncStatus,
            onDismiss = { showSyncDialog = false },
            onAutoSync = {
                showSyncDialog = false
                onRequestAutoSimSync()
            },
            onDialUssd = {
                showSyncDialog = false
                onOpenBalanceDialer()
            },
            onApplySmsText = { text ->
                onSyncFromSmsText(text) { showSyncDialog = false }
            },
            onApplyManualBalance = { amount ->
                onUpdateManualBalance(amount) { showSyncDialog = false }
            }
        )
    }
}

@Composable
private fun SimBalanceSyncDialog(
    isBn: Boolean,
    simSyncStatus: SimSyncStatus,
    onDismiss: () -> Unit,
    onAutoSync: () -> Unit,
    onDialUssd: () -> Unit,
    onApplySmsText: (String) -> Unit,
    onApplyManualBalance: (Double) -> Unit
) {
    var inputText by remember { mutableStateOf("") }
    var inputError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isBn) "সিম ব্যালেন্স সিঙ্ক (*152#)" else "Sync SIM Balance (*152#)",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = when (simSyncStatus) {
                        is SimSyncStatus.Unavailable -> simSyncStatus.message
                        else -> if (isBn) {
                            "অটো-সিঙ্ক করলে আপনার ফোনের টেলিটক সিম থেকে *152# চেক করে ব্যালেন্স দেখাবে। ক্যারিয়ার SMS পাঠালে সেটি নিচে পেস্ট করুন বা ব্যালেন্স লিখুন।"
                        } else {
                            "Auto-Sync checks *152# directly from your Teletalk SIM. If Teletalk replies by flash/SMS, dial *152# and paste the message or enter your exact balance below."
                        }
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Button(
                    onClick = onAutoSync,
                    colors = ButtonDefaults.buttonColors(containerColor = TeletalkGreen),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("sync_dialog_auto_button")
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isBn) "অটো-সিঙ্ক (*152#)" else "Auto-Sync (*152#)", fontWeight = FontWeight.SemiBold)
                }

                OutlinedButton(
                    onClick = onDialUssd,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("sync_dialog_dial_button")
                ) {
                    Icon(Icons.Rounded.Call, contentDescription = null, tint = TeletalkGreen, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isBn) "*152# ডায়াল করুন" else "Dial *152#",
                        color = TeletalkGreenDark,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))

                OutlinedTextField(
                    value = inputText,
                    onValueChange = {
                        inputText = it
                        inputError = null
                    },
                    label = {
                        Text(if (isBn) "SMS পেস্ট করুন বা টাকা লিখুন" else "Paste *152# SMS or enter Tk")
                    },
                    placeholder = {
                        Text(if (isBn) "যেমন: 42.50 বা Main Balance: Tk 42.50" else "e.g. 42.50 or Tk 42.50, 1.5 GB")
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                    maxLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sync_dialog_input")
                )

                if (inputError != null) {
                    Text(
                        text = inputError!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmed = inputText.trim()
                    if (trimmed.isEmpty()) {
                        inputError = if (isBn) "ব্যালেন্স বা SMS লিখুন।" else "Enter your balance or paste SMS."
                        return@Button
                    }
                    val pureNumber = trimmed.replace("৳", "").trim().toDoubleOrNull()
                    if (pureNumber != null && pureNumber >= 0.0) {
                        onApplyManualBalance(pureNumber)
                    } else {
                        onApplySmsText(trimmed)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = TeletalkGreen),
                modifier = Modifier.testTag("sync_dialog_save_button")
            ) {
                Text(if (isBn) "আপডেট" else "Update")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isBn) "বন্ধ করুন" else "Close")
            }
        }
    )
}

@Composable
private fun UsageMetricItem(
    value: String,
    label: String,
    progress: Float,
    barColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(5.dp))
        LinearProgressIndicator(
            progress = { progress },
            color = barColor,
            trackColor = barColor.copy(alpha = 0.16f),
            modifier = Modifier
                .fillMaxWidth(0.75f)
                .height(4.dp)
                .clip(CircleShape)
        )
    }
}

@Composable
private fun PromoBannerSlide(
    imageRes: Int,
    title: String,
    subtitle: String,
    darkOverlay: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier.fillMaxSize()
) {
    Box(
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Image(
            painter = painterResource(imageRes),
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        if (darkOverlay) {
                            listOf(Color(0xDD0B2410), Color(0x660B2410), Color.Transparent)
                        } else {
                            listOf(Color(0xE8F3FBF0), Color(0xAAFFFFFF), Color.Transparent)
                        }
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(horizontal = 18.dp, vertical = 14.dp)
                .fillMaxWidth(0.62f)
        ) {
            Text(
                text = title,
                color = if (darkOverlay) Color.White else TeletalkGreenDark,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                color = if (darkOverlay) Color.White.copy(alpha = 0.9f) else Color(0xFF2D4329),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
