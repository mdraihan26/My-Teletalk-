package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.OfferItem
import com.example.data.TeletalkCatalog
import com.example.data.UserAccount
import com.example.ui.navigation.Routes
import com.example.ui.theme.AlertRed
import com.example.ui.theme.TeleplanMinutes
import com.example.ui.theme.TeletalkGreen
import com.example.ui.theme.TeletalkGreenDark
import com.example.ui.theme.TeletalkGreenSoft

sealed interface ServiceModal {
    data object CashbackOffers : ServiceModal
    data object GiftPacks : ServiceModal
    data object FnFManager : ServiceModal
    data object EmergencyBalance : ServiceModal
    data object Entertainment : ServiceModal
    data object RateCutter : ServiceModal
    data object NetworkComplaint : ServiceModal
    data object Faq : ServiceModal
    data object GiveFeedback : ServiceModal
    data class InfoGuide(
        val titleEn: String,
        val titleBn: String,
        val bodyEn: String,
        val bodyBn: String,
        val bulletsEn: List<String> = emptyList(),
        val bulletsBn: List<String> = emptyList(),
        val dialCode: String? = null,
        val dialLabelEn: String = "Dial Now",
        val dialLabelBn: String = "ডায়াল করুন",
        val smsTarget: String? = null,
        val smsBody: String? = null,
        val smsLabelEn: String = "Send SMS",
        val smsLabelBn: String = "SMS পাঠান",
        val portalUrl: String? = null,
        val portalLabelEn: String = "Open Portal",
        val portalLabelBn: String = "পোর্টাল খুলুন",
        val navigateRoute: String? = null,
        val navigateLabelEn: String = "Find Locations",
        val navigateLabelBn: String = "লোকেশন দেখুন"
    ) : ServiceModal
}

@Composable
fun ServiceModalHost(
    modal: ServiceModal,
    account: UserAccount,
    isBn: Boolean,
    onDismiss: () -> Unit,
    onOfferSelected: (OfferItem) -> Unit,
    onNavigateRoute: (String) -> Unit
) {
    val context = LocalContext.current
    when (modal) {
        is ServiceModal.CashbackOffers -> CashbackOffersDialog(isBn, onDismiss) {
            onDismiss()
            onOfferSelected(it)
        }
        is ServiceModal.GiftPacks -> GiftPacksDialog(isBn, context, onDismiss) {
            onDismiss()
            onOfferSelected(it)
        }
        is ServiceModal.FnFManager -> FnFManagerDialog(account.userId, isBn, context, onDismiss)
        is ServiceModal.EmergencyBalance -> EmergencyBalanceDialog(isBn, context, onDismiss)
        is ServiceModal.Entertainment -> EntertainmentDialog(isBn, context, onDismiss)
        is ServiceModal.RateCutter -> RateCutterDialog(isBn, context, onDismiss)
        is ServiceModal.NetworkComplaint -> NetworkComplaintDialog(account.phoneNumber, isBn, context, onDismiss)
        is ServiceModal.Faq -> FaqDialog(isBn, context, onDismiss)
        is ServiceModal.GiveFeedback -> FeedbackDialog(account.phoneNumber, isBn, context, onDismiss)
        is ServiceModal.InfoGuide -> InfoGuideDialog(
            modal = modal,
            isBn = isBn,
            context = context,
            onDismiss = onDismiss,
            onNavigateRoute = {
                onDismiss()
                onNavigateRoute(it)
            }
        )
    }
}

@Composable
private fun CashbackOffersDialog(
    isBn: Boolean,
    onDismiss: () -> Unit,
    onPickOffer: (OfferItem) -> Unit
) {
    val bonusOffers = remember {
        TeletalkCatalog.offers.filter { it.bonusPoints >= 20 }.sortedByDescending { it.bonusPoints }.take(8)
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isBn) "ক্যাশব্যাক ও বোনাস অফার" else "Cashback & Bonus Offers", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (isBn) "এই প্যাকগুলোতে অতিরিক্ত টেলিপয়েন্ট বোনাস পাবেন।" else "Earn extra TelePoints cashback bonus on these packs.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                bonusOffers.forEach { offer ->
                    Surface(
                        onClick = { onPickOffer(offer) },
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                val title = buildList {
                                    if (offer.dataMb > 0.0) add(offer.dataLabel)
                                    if (offer.minutes > 0) add("${offer.minutes} Min")
                                    if (offer.sms > 0) add("${offer.sms} SMS")
                                }.joinToString(" + ")
                                Text(title, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    "${offer.validityLabel} • +${offer.bonusPoints} Pts Bonus",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TeletalkGreenDark
                                )
                            }
                            Text(
                                text = "৳${offer.priceBdt}",
                                fontWeight = FontWeight.Bold,
                                color = TeletalkGreen
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(if (isBn) "বন্ধ করুন" else "Close") }
        }
    )
}

@Composable
private fun GiftPacksDialog(
    isBn: Boolean,
    context: Context,
    onDismiss: () -> Unit,
    onBuyOffer: (OfferItem) -> Unit
) {
    var recipient by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val packs = remember { TeletalkCatalog.genZOffers.take(5) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isBn) "গিফট প্যাক" else "Gift Packs", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 380.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = recipient,
                    onValueChange = {
                        recipient = it.filter { c -> c.isDigit() }.take(11)
                        error = null
                    },
                    label = { Text(if (isBn) "প্রাপকের টেলিটক নম্বর" else "Recipient Teletalk Number") },
                    placeholder = { Text("015XXXXXXXX") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                error?.let {
                    Text(it, color = AlertRed, style = MaterialTheme.typography.bodySmall)
                }
                packs.forEach { offer ->
                    Surface(
                        onClick = {
                            if (recipient.length >= 10) {
                                Toast.makeText(
                                    context,
                                    if (isBn) "$recipient নম্বরে গিফট প্যাকের জন্য নিশ্চিত করুন" else "Review gift pack for $recipient",
                                    Toast.LENGTH_SHORT
                                ).show()
                                onBuyOffer(offer)
                            } else {
                                error = if (isBn) "প্রথমে সঠিক নম্বর লিখুন।" else "Enter a valid Teletalk number first."
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = TeletalkGreenSoft.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, TeletalkGreen.copy(alpha = 0.25f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                val title = buildList {
                                    if (offer.dataMb > 0.0) add(offer.dataLabel)
                                    if (offer.minutes > 0) add("${offer.minutes} Min")
                                    if (offer.sms > 0) add("${offer.sms} SMS")
                                }.joinToString(" + ")
                                Text(title, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                                Text(offer.validityLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text("৳${offer.priceBdt}", fontWeight = FontWeight.Bold, color = TeletalkGreenDark)
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(if (isBn) "বন্ধ করুন" else "Close") } }
    )
}

@Composable
private fun FnFManagerDialog(
    userId: String,
    isBn: Boolean,
    context: Context,
    onDismiss: () -> Unit
) {
    val prefs = remember(context) { context.getSharedPreferences("teletalk_fnf", Context.MODE_PRIVATE) }
    val key = "fnf_${userId.ifBlank { "default" }}"
    val fnfList = remember {
        mutableStateListOf<String>().apply {
            val saved = prefs.getString(key, "").orEmpty()
            if (saved.isNotBlank()) addAll(saved.split(",").filter { it.isNotBlank() })
        }
    }
    var newNumber by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    fun persist() {
        prefs.edit().putString(key, fnfList.joinToString(",")).apply()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isBn) "FnF নম্বর ম্যানেজার" else "FnF Numbers", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (isBn) "সর্বোচ্চ ৫টি প্রিয় FnF নম্বর সংরক্ষণ করুন এবং দ্রুত কল/SMS করুন।" else "Save up to 5 favorite FnF numbers for quick call & SMS.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedTextField(
                        value = newNumber,
                        onValueChange = {
                            newNumber = it.filter { c -> c.isDigit() }.take(11)
                            error = null
                        },
                        label = { Text(if (isBn) "FnF নম্বর" else "FnF Number") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = {
                            when {
                                fnfList.size >= 5 -> error = if (isBn) "সর্বোচ্চ ৫টি FnF যোগ করা যাবে।" else "Maximum 5 FnF numbers allowed."
                                newNumber.length < 10 -> error = if (isBn) "সঠিক নম্বর লিখুন।" else "Enter a valid number."
                                fnfList.contains(newNumber) -> error = if (isBn) "নম্বরটি আগেই যোগ করা আছে।" else "Number already added."
                                else -> {
                                    fnfList.add(newNumber)
                                    persist()
                                    newNumber = ""
                                }
                            }
                        }
                    ) {
                        Icon(Icons.Rounded.PersonAdd, contentDescription = "Add FnF", tint = TeletalkGreen)
                    }
                }
                error?.let { Text(it, color = AlertRed, style = MaterialTheme.typography.bodySmall) }

                if (fnfList.isEmpty()) {
                    Text(
                        text = if (isBn) "এখনো কোনো FnF নম্বর যোগ করা হয়নি।" else "No FnF numbers saved yet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    fnfList.forEach { num ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(num, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                IconButton(onClick = { launchDial(context, num) }) {
                                    Icon(Icons.Rounded.Call, contentDescription = "Call $num", tint = TeletalkGreen)
                                }
                                IconButton(onClick = { launchSms(context, num, "") }) {
                                    Icon(Icons.Rounded.Sms, contentDescription = "SMS $num", tint = TeletalkGreenDark)
                                }
                                IconButton(onClick = {
                                    fnfList.remove(num)
                                    persist()
                                }) {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Remove $num", tint = AlertRed)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(if (isBn) "সম্পন্ন" else "Done") } }
    )
}

@Composable
private fun EmergencyBalanceDialog(
    isBn: Boolean,
    context: Context,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isBn) "ইমার্জেন্সি ব্যালেন্স (লোন)" else "Emergency Balance", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (isBn) {
                        "ব্যালেন্স শেষ হয়ে গেলে টেলিটকের জরুরি লোন নিতে *1122# ডায়াল করুন অথবা 1122 নম্বরে 'Loan' লিখে SMS পাঠান।"
                    } else {
                        "Low on balance? Request a Teletalk Emergency Loan by dialing *1122# or sending SMS \"Loan\" to 1122."
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
                Button(
                    onClick = { launchDial(context, "*1122#") },
                    colors = ButtonDefaults.buttonColors(containerColor = TeletalkGreen),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isBn) "*1122# ডায়াল করুন" else "Dial *1122#", fontWeight = FontWeight.SemiBold)
                }
                OutlinedButton(
                    onClick = { launchSms(context, "1122", "Loan") },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.Sms, contentDescription = null, tint = TeletalkGreenDark, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (isBn) "1122-তে 'Loan' SMS করুন" else "SMS \"Loan\" to 1122",
                        color = TeletalkGreenDark,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(if (isBn) "বন্ধ করুন" else "Close") } }
    )
}

@Composable
private fun EntertainmentDialog(
    isBn: Boolean,
    context: Context,
    onDismiss: () -> Unit
) {
    val links = listOf(
        Triple(if (isBn) "টেলিটক পোর্টাল" else "Teletalk Official Portal", "Packages & digital offers", "https://www.teletalk.com.bd"),
        Triple("Alljobs by Teletalk", "Government job updates & results", "https://alljobs.teletalk.com.bd"),
        Triple("myGov Bangladesh", "Public digital services hub", "https://www.mygov.bd")
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isBn) "এন্টারটেইনমেন্ট ও পোর্টাল" else "Entertainment & Portals", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                links.forEach { (title, sub, url) ->
                    Surface(
                        onClick = { launchUrl(context, url) },
                        shape = RoundedCornerShape(12.dp),
                        color = TeletalkGreenSoft.copy(alpha = 0.6f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(title, fontWeight = FontWeight.SemiBold)
                                Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Icon(Icons.Rounded.OpenInNew, contentDescription = "Open", tint = TeletalkGreenDark, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(if (isBn) "বন্ধ করুন" else "Close") } }
    )
}

@Composable
private fun RateCutterDialog(
    isBn: Boolean,
    context: Context,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isBn) "রেট কাটার ও কল ট্যারিফ" else "Rate Cutter", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (isBn) {
                        "কম রেটে কথা বলার জন্য টেলিটকের চালু রেট-কাটার ও স্পেশাল কল ট্যারিফ দেখতে নিচের বাটন ব্যবহার করুন।"
                    } else {
                        "Check active Teletalk rate-cutter packs, special call tariffs, and voice validity directly."
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
                Button(
                    onClick = { launchUrl(context, "https://www.teletalk.com.bd/en/packages") },
                    colors = ButtonDefaults.buttonColors(containerColor = TeletalkGreen),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isBn) "রেট ও প্যাক দেখুন" else "View Tariff & Packs")
                }
                OutlinedButton(
                    onClick = { launchDial(context, "121") },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.Call, contentDescription = null, tint = TeletalkGreenDark, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isBn) "১২১ হেল্পলাইনে কল" else "Call 121 Helpline", color = TeletalkGreenDark)
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(if (isBn) "বন্ধ করুন" else "Close") } }
    )
}

@Composable
private fun NetworkComplaintDialog(
    userPhone: String,
    isBn: Boolean,
    context: Context,
    onDismiss: () -> Unit
) {
    val topics = listOf("Weak Signal", "Slow Internet", "Call Drop", "No Service")
    var selectedTopic by remember { mutableStateOf(topics.first()) }
    var details by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isBn) "নেটওয়ার্ক অভিযোগ" else "Network Complaint", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    topics.take(2).forEach { topic ->
                        FilterChip(
                            selected = selectedTopic == topic,
                            onClick = { selectedTopic = topic },
                            label = { Text(topic, maxLines = 1) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    topics.drop(2).forEach { topic ->
                        FilterChip(
                            selected = selectedTopic == topic,
                            onClick = { selectedTopic = topic },
                            label = { Text(topic, maxLines = 1) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                OutlinedTextField(
                    value = details,
                    onValueChange = { details = it.take(300) },
                    label = { Text(if (isBn) "এলাকা ও সমস্যার বিবরণ" else "Location & issue details") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        val body = "Teletalk Network Complaint\nNumber: $userPhone\nIssue: $selectedTopic\nDetails: ${details.ifBlank { "Please check network coverage in my area." }}"
                        launchEmail(context, "info@teletalk.com.bd", "Network Complaint: $selectedTopic", body)
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TeletalkGreen),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Text(if (isBn) "ইমেইলে অভিযোগ পাঠান" else "Submit via Email")
                }
                OutlinedButton(
                    onClick = { launchDial(context, "121") },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.Call, contentDescription = null, tint = TeletalkGreenDark, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isBn) "সরাসরি 121-এ কল করুন" else "Call 121 Directly", color = TeletalkGreenDark)
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(if (isBn) "বন্ধ করুন" else "Close") } }
    )
}

@Composable
private fun FaqDialog(
    isBn: Boolean,
    context: Context,
    onDismiss: () -> Unit
) {
    val faqs = remember(isBn) {
        if (isBn) listOf(
            "ব্যালেন্স, MB, মিনিট চেক করব কীভাবে?" to "*152# ডায়াল করুন বা Home স্ক্রিনের Sync SIM (*152#) বাটনে ট্যাপ করুন।",
            "নিজের টেলিটক নম্বর কীভাবে দেখব?" to "*551# ডায়াল করুন অথবা 154 নম্বরে P লিখে SMS পাঠান।",
            "ইমার্জেন্সি ব্যালেন্স লোন কীভাবে নেব?" to "*1122# ডায়াল করুন অথবা 1122 নম্বরে Loan লিখে SMS করুন।",
            "কাস্টমার কেয়ারে কল করব কীভাবে?" to "যেকোনো টেলিটক নম্বর থেকে 121 ডায়াল করুন।"
        ) else listOf(
            "How do I check Balance, MB, Minutes & SMS?" to "Dial *152# or tap Sync SIM (*152#) on the Home balance card.",
            "How do I check my own Teletalk number?" to "Dial *551# or send an SMS with 'P' to 154.",
            "How do I get Emergency Balance (Loan)?" to "Dial *1122# or send SMS 'Loan' to 1122.",
            "How do I reach Teletalk Customer Care?" to "Dial 121 from your Teletalk SIM anytime."
        )
    }
    var expandedIdx by remember { mutableIntStateOf(0) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isBn) "সাধারণ প্রশ্ন (FAQ)" else "FAQ", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                faqs.forEachIndexed { idx, (q, a) ->
                    val expanded = expandedIdx == idx
                    Surface(
                        onClick = { expandedIdx = if (expanded) -1 else idx },
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(q, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                Icon(
                                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = null,
                                    tint = TeletalkGreenDark
                                )
                            }
                            if (expanded) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(a, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { launchDial(context, "121") },
                colors = ButtonDefaults.buttonColors(containerColor = TeletalkGreen)
            ) { Text(if (isBn) "121 কল" else "Call 121") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(if (isBn) "বন্ধ করুন" else "Close") } }
    )
}

@Composable
private fun FeedbackDialog(
    userPhone: String,
    isBn: Boolean,
    context: Context,
    onDismiss: () -> Unit
) {
    var rating by remember { mutableIntStateOf(5) }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isBn) "মতামত দিন" else "Give Feedback", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = if (isBn) "অ্যাপটি আপনার কেমন লাগছে?" else "How would you rate your experience?",
                    style = MaterialTheme.typography.bodyMedium
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    (1..5).forEach { star ->
                        IconButton(onClick = { rating = star }) {
                            Icon(
                                imageVector = if (star <= rating) Icons.Rounded.Star else Icons.Outlined.StarBorder,
                                contentDescription = "$star stars",
                                tint = TeleplanMinutes,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it.take(300) },
                    label = { Text(if (isBn) "আপনার মতামত লিখুন" else "Share your feedback") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val body = "Rating: $rating/5\nNumber: $userPhone\nFeedback: ${note.ifBlank { "Great app!" }}"
                    launchEmail(context, "info@teletalk.com.bd", "My Teletalk App Feedback ($rating/5)", body)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = TeletalkGreen)
            ) { Text(if (isBn) "পাঠান" else "Send") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(if (isBn) "বন্ধ করুন" else "Close") } }
    )
}

@Composable
private fun InfoGuideDialog(
    modal: ServiceModal.InfoGuide,
    isBn: Boolean,
    context: Context,
    onDismiss: () -> Unit,
    onNavigateRoute: (String) -> Unit
) {
    val bullets = if (isBn) modal.bulletsBn else modal.bulletsEn
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isBn) modal.titleBn else modal.titleEn, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (isBn) modal.bodyBn else modal.bodyEn,
                    style = MaterialTheme.typography.bodyMedium
                )
                bullets.forEach { bullet ->
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = TeletalkGreen,
                            modifier = Modifier.padding(top = 2.dp).size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(bullet, style = MaterialTheme.typography.bodySmall)
                    }
                }
                if (modal.dialCode != null || modal.smsTarget != null || modal.portalUrl != null || modal.navigateRoute != null) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
                }
                modal.dialCode?.let { code ->
                    Button(
                        onClick = { launchDial(context, code) },
                        colors = ButtonDefaults.buttonColors(containerColor = TeletalkGreen),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isBn) modal.dialLabelBn else modal.dialLabelEn, fontWeight = FontWeight.SemiBold)
                    }
                }
                modal.smsTarget?.let { target ->
                    OutlinedButton(
                        onClick = { launchSms(context, target, modal.smsBody.orEmpty()) },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.Sms, contentDescription = null, tint = TeletalkGreenDark, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isBn) modal.smsLabelBn else modal.smsLabelEn, color = TeletalkGreenDark)
                    }
                }
                modal.navigateRoute?.let { route ->
                    OutlinedButton(
                        onClick = { onNavigateRoute(route) },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = TeletalkGreenDark, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isBn) modal.navigateLabelBn else modal.navigateLabelEn, color = TeletalkGreenDark)
                    }
                }
                modal.portalUrl?.let { url ->
                    OutlinedButton(
                        onClick = { launchUrl(context, url) },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.OpenInNew, contentDescription = null, tint = TeletalkGreenDark, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isBn) modal.portalLabelBn else modal.portalLabelEn, color = TeletalkGreenDark)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(if (isBn) "বন্ধ করুন" else "Close") } }
    )
}

private fun launchDial(context: Context, number: String) {
    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + Uri.encode(number))).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(intent) }
}

private fun launchSms(context: Context, number: String, body: String) {
    val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:" + Uri.encode(number))).apply {
        if (body.isNotEmpty()) putExtra("sms_body", body)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(intent) }
}

private fun launchUrl(context: Context, url: String) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(intent) }
}

private fun launchEmail(context: Context, email: String, subject: String, body: String) {
    val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$email")).apply {
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, body)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(intent) }.onFailure {
        Toast.makeText(context, "Email app unavailable. Call 121 for support.", Toast.LENGTH_SHORT).show()
    }
}
