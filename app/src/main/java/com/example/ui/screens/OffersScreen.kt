package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.LocalAppStrings
import com.example.data.OfferCategory
import com.example.data.OfferItem
import com.example.data.TeletalkCatalog
import com.example.data.UserAccount
import com.example.ui.components.EmptyStateView
import com.example.ui.components.OfferPackageCard
import com.example.ui.components.TeletalkSubScreenTopBar
import com.example.ui.theme.TeletalkGreen
import com.example.ui.theme.TeletalkGreenBright
import com.example.ui.theme.TeletalkGreenDark

@Composable
fun OffersScreen(
    account: UserAccount,
    initialCategory: OfferCategory,
    showBackButton: Boolean,
    onBack: () -> Unit,
    onOfferSelected: (OfferItem) -> Unit
) {
    val strings = LocalAppStrings.current
    var selectedCategory by remember(initialCategory) { mutableStateOf(initialCategory) }

    val categories = remember { OfferCategory.entries }
    val filteredOffers = remember(selectedCategory) {
        when (selectedCategory) {
            OfferCategory.ALL -> TeletalkCatalog.offers.filter { it.category != OfferCategory.FREE }
            else -> TeletalkCatalog.offers.filter { it.category == selectedCategory }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TeletalkSubScreenTopBar(
            title = strings.offers,
            onBack = if (showBackButton) onBack else ({})
        )

        val tabBrush = Brush.horizontalGradient(
            listOf(TeletalkGreenDark, TeletalkGreen, TeletalkGreenBright)
        )
        ScrollableTabRow(
            selectedTabIndex = categories.indexOf(selectedCategory),
            containerColor = TeletalkGreen,
            contentColor = Color.White,
            edgePadding = 8.dp,
            indicator = { tabPositions ->
                SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[categories.indexOf(selectedCategory)]),
                    height = 3.dp,
                    color = Color.White
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .background(tabBrush)
        ) {
            categories.forEach { cat ->
                val label = when (cat) {
                    OfferCategory.ALL -> strings.all
                    OfferCategory.INTERNET -> strings.internet
                    OfferCategory.MINUTES -> strings.minutes
                    OfferCategory.SMS -> strings.sms
                    OfferCategory.BUNDLE -> strings.bundle
                    OfferCategory.FREE -> strings.freeOffers
                }
                Tab(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    text = {
                        Text(
                            text = label,
                            fontWeight = if (selectedCategory == cat) FontWeight.Bold else FontWeight.Medium,
                            color = Color.White.copy(alpha = if (selectedCategory == cat) 1f else 0.8f)
                        )
                    },
                    modifier = Modifier.testTag("offers_tab_${cat.name.lowercase()}")
                )
            }
        }

        if (selectedCategory == OfferCategory.FREE) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = strings.availableTelePoints,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.MonetizationOn,
                            contentDescription = null,
                            tint = TeletalkGreen,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${account.telePoints} ${strings.points}",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        if (filteredOffers.isEmpty()) {
            EmptyStateView(icon = Icons.Rounded.CardGiftcard, message = strings.noPacks)
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredOffers, key = { it.id }) { offer ->
                    OfferPackageCard(
                        offer = offer,
                        onActivateClick = { onOfferSelected(offer) }
                    )
                }
                item { Spacer(modifier = Modifier.height(14.dp)) }
            }
        }
    }
}
