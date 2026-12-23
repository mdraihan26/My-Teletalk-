package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LocalAppStrings
import com.example.data.OfferItem
import com.example.data.UserAccount
import com.example.ui.components.TeletalkSubScreenTopBar
import com.example.ui.theme.AlertRed
import com.example.ui.theme.TeletalkGreen
import com.example.ui.theme.TeletalkGreenDark
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.max

@Composable
fun BuyOfferScreen(
    account: UserAccount,
    offer: OfferItem,
    isBusy: Boolean,
    onBuyConfirmed: () -> Unit,
    onRechargeClick: (suggestedAmount: Int) -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val isBn = strings.code == "bn"
    val isFreePointsOffer = offer.pointsCost > 0

    val hasEnough = if (isFreePointsOffer) {
        account.telePoints >= offer.pointsCost
    } else {
        account.balance + 1e-9 >= offer.priceBdt.toDouble()
    }

    val balanceShortage = max(0.0, offer.priceBdt.toDouble() - account.balance)
    val remainingBalance = max(0.0, account.balance - offer.priceBdt.toDouble())
    val pointsShortage = max(0L, offer.pointsCost.toLong() - account.telePoints)
    val remainingPoints = max(0L, account.telePoints - offer.pointsCost.toLong())
    val suggestedRecharge = max(10, ceil(balanceShortage).toInt())

    val offerDisplayTitle = buildOfferDisplayTitle(offer)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .navigationBarsPadding()
    ) {
        TeletalkSubScreenTopBar(
            title = if (isBn) "অফার কিনুন" else "Buy Offer",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
            ) {
                // Row 1: Current Main Balance / TelePoints
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when {
                            isFreePointsOffer && isBn -> "বর্তমান টেলিপয়েন্ট"
                            isFreePointsOffer -> "Current TelePoints"
                            isBn -> "বর্তমান মেইন ব্যালেন্স"
                            else -> "Current Main Balance"
                        },
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Normal,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isFreePointsOffer) {
                            "${account.telePoints} Pts"
                        } else {
                            formatOneDecimalCurrency(account.balance)
                        },
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Normal,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.testTag("buy_offer_current_balance")
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Row 2: Offer Name & Price
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = offerDisplayTitle,
                        fontSize = 15.sp,
                        lineHeight = 21.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 16.dp)
                            .testTag("buy_offer_title")
                    )
                    Text(
                        text = if (isFreePointsOffer) {
                            "${offer.pointsCost} Pts"
                        } else {
                            "৳${offer.priceBdt}"
                        },
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.testTag("buy_offer_price")
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Row 3: Shortage (red) or Remaining Balance (green)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!hasEnough) {
                        Text(
                            text = when {
                                isFreePointsOffer && isBn -> "টেলিপয়েন্ট ঘাটতি"
                                isFreePointsOffer -> "TelePoints Shortage"
                                isBn -> "মেইন ব্যালেন্স ঘাটতি"
                                else -> "Main Balance Shortage"
                            },
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = AlertRed
                        )
                        Text(
                            text = if (isFreePointsOffer) {
                                "$pointsShortage Pts"
                            } else {
                                formatOneDecimalCurrency(balanceShortage)
                            },
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = AlertRed,
                            modifier = Modifier.testTag("buy_offer_shortage")
                        )
                    } else {
                        Text(
                            text = when {
                                isFreePointsOffer && isBn -> "অবশিষ্ট টেলিপয়েন্ট"
                                isFreePointsOffer -> "Remaining TelePoints"
                                isBn -> "অবশিষ্ট ব্যালেন্স"
                                else -> "Remaining Balance"
                            },
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = TeletalkGreenDark
                        )
                        Text(
                            text = if (isFreePointsOffer) {
                                "$remainingPoints Pts"
                            } else {
                                formatOneDecimalCurrency(remainingBalance)
                            },
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = TeletalkGreenDark,
                            modifier = Modifier.testTag("buy_offer_remaining")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(40.dp))

                // Centered Status Message
                Text(
                    text = when {
                        !hasEnough && isFreePointsOffer && isBn ->
                            "এই অফারটি নিতে পর্যাপ্ত টেলিপয়েন্ট নেই, পয়েন্ট পেতে রিচার্জ করুন।"
                        !hasEnough && isFreePointsOffer ->
                            "Insufficient TelePoints to redeem this offer, please recharge to earn points."
                        !hasEnough && isBn ->
                            "এই অফারটি কিনতে পর্যাপ্ত ব্যালেন্স নেই, অনুগ্রহ করে রিচার্জ করুন।"
                        !hasEnough ->
                            "Insufficient balance to purchase this offer, please recharge."
                        isFreePointsOffer && isBn ->
                            "এই ফ্রি অফারটি চালু করতে নিচের বাটনে ট্যাপ করুন।"
                        isFreePointsOffer ->
                            "Tap Redeem to activate this free offer now."
                        offer.bonusPoints > 0 && isBn ->
                            "এই অফারটি কিনলে +${offer.bonusPoints} টেলিপয়েন্ট বোনাস পাবেন।"
                        offer.bonusPoints > 0 ->
                            "You will also earn +${offer.bonusPoints} TelePoints with this offer."
                        isBn ->
                            "অফারটি চালু করতে নিচের কিনুন বাটনে ট্যাপ করুন।"
                        else ->
                            "Tap Buy to purchase and activate this offer."
                    },
                    fontSize = 13.5.sp,
                    lineHeight = 19.sp,
                    fontWeight = FontWeight.Normal,
                    color = if (!hasEnough) AlertRed else TeletalkGreenDark,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                        .testTag("buy_offer_status_message")
                )

                Spacer(modifier = Modifier.height(28.dp))

                // Pill CTA Button: Recharge (if insufficient) or Buy/Redeem (if sufficient)
                Button(
                    onClick = {
                        if (hasEnough) {
                            onBuyConfirmed()
                        } else {
                            onRechargeClick(if (isFreePointsOffer) 20 else suggestedRecharge)
                        }
                    },
                    enabled = !isBusy,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TeletalkGreen,
                        contentColor = Color.White
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 3.dp,
                        pressedElevation = 1.dp
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp)
                        .height(48.dp)
                        .testTag("buy_offer_action_button")
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        val buttonText = when {
                            !hasEnough && isBn -> "রিচার্জ"
                            !hasEnough -> "Recharge"
                            isFreePointsOffer && isBn -> "রিডিম"
                            isFreePointsOffer -> "Redeem"
                            isBn -> "কিনুন"
                            else -> "Buy"
                        }
                        Text(
                            text = buttonText,
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.2.sp
                        )
                    }
                }
            }
        }
    }
}

private fun formatOneDecimalCurrency(amount: Double): String {
    val clean = if (amount < 0.0) 0.0 else amount
    return String.format(Locale.US, "৳%.1f", clean)
}

private fun buildOfferDisplayTitle(offer: OfferItem): String {
    return when (offer.id) {
        "genz_2gb_7d" -> "GEN-Z_2GB_7Days (Once in 7 days, maximum 4 times a month)"
        "genz_25gb_unl" -> "GEN-Z_25GB_Unlimited"
        "genz_24m_10s_365d" -> "GEN-Z_24Min_10SMS_365Days"
        "genz_1gb_30d" -> "GEN-Z_1GB_30Days"
        "genz_5gb_7d" -> "GEN-Z_5GB_7Days"
        "genz_10gb_7d" -> "GEN-Z_10GB_7Days"
        else -> {
            val parts = mutableListOf<String>()
            if (offer.dataMb > 0.0 && offer.dataLabel != "0 GB") {
                parts.add(offer.dataLabel.replace(" ", ""))
            }
            if (offer.minutes > 0) parts.add("${offer.minutes}Min")
            if (offer.sms > 0) parts.add("${offer.sms}SMS")
            val validity = if (offer.validityDays == 0) "Unlimited" else "${offer.validityDays}Days"
            parts.add(validity)
            parts.joinToString("_")
        }
    }
}
