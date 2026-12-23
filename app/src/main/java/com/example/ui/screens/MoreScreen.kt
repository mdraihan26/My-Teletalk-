package com.example.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AddCard
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.CurrencyExchange
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.NetworkCheck
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.PhoneInTalk
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material.icons.outlined.PowerSettingsNew
import androidx.compose.material.icons.outlined.RateReview
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Redeem
import androidx.compose.material.icons.outlined.ReportProblem
import androidx.compose.material.icons.outlined.SendToMobile
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.SimCard
import androidx.compose.material.icons.outlined.SimCardDownload
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.SwapHorizontalCircle
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.WavingHand
import androidx.compose.material.icons.outlined.WifiCalling3
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LocalAppStrings
import com.example.data.OfferCategory
import com.example.data.OfferItem
import com.example.data.UserAccount
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.TeletalkDashboardHeader
import com.example.ui.navigation.Routes
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlljobsEmerald
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.TeleplanMinutes
import com.example.ui.theme.TeleplanSms
import com.example.ui.theme.TeletalkGreen
import com.example.ui.theme.TeletalkGreenDark
import com.example.ui.theme.TeletalkGreenSoft

private data class MoreMenuItem(
    val icon: ImageVector,
    val label: String,
    val tint: Color,
    val testTag: String = "",
    val onClick: () -> Unit
)

@Composable
fun MoreScreen(
    account: UserAccount,
    unreadNotifications: Int,
    darkThemeEnabled: Boolean,
    onToggleDarkTheme: () -> Unit,
    onToggleLanguage: () -> Unit,
    onNavigateRoute: (String) -> Unit,
    onNavigateOffers: (OfferCategory) -> Unit,
    onOfferSelected: (OfferItem) -> Unit = {},
    onSignOut: () -> Unit
) {
    val strings = LocalAppStrings.current
    val isBn = strings.code == "bn"
    var activeModal by remember { mutableStateOf<ServiceModal?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TeletalkDashboardHeader(
            userName = account.displayName.ifBlank { "Teletalk Subscriber" },
            phoneNumber = account.phoneNumber.ifBlank { "01575880456" },
            unreadCount = unreadNotifications,
            onProfileClick = { onNavigateRoute(Routes.PROFILE) },
            onPointsClick = { onNavigateRoute(Routes.TELEPOINTS) },
            onNotificationsClick = { onNavigateRoute(Routes.NOTIFICATIONS) },
            onSearchClick = { onNavigateRoute(Routes.SEARCH) }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Language + Dark Theme Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(strings.language, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            LanguageTogglePill(
                                languageCode = account.languageCode,
                                onToggle = onToggleLanguage
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.DarkMode, contentDescription = null, tint = TeletalkGreenDark, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(strings.darkMode, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            }
                            Switch(
                                checked = darkThemeEnabled,
                                onCheckedChange = { onToggleDarkTheme() },
                                colors = SwitchDefaults.colors(checkedTrackColor = TeletalkGreen)
                            )
                        }
                    }
                }
            }

            // 1. Offers & Packs (matches uploaded screenshot 1, Teletalk branded)
            item {
                CleanServiceSectionCard(
                    title = if (isBn) "অফার ও প্যাক" else "Offers & Packs",
                    items = listOf(
                        MoreMenuItem(Icons.Outlined.GridView, if (isBn) "টেলিপ্ল্যান" else "Teleplan", TeletalkGreen, "more_teleplan") { onNavigateRoute(Routes.TELEPLAN) },
                        MoreMenuItem(Icons.Outlined.Language, if (isBn) "ইন্টারনেট প্যাক" else "Buy Internet", TeletalkGreen, "more_buy_internet") { onNavigateOffers(OfferCategory.INTERNET) },
                        MoreMenuItem(Icons.Outlined.PhoneInTalk, if (isBn) "মিনিট প্যাক" else "Buy Minutes", TeletalkGreen, "more_buy_minutes") { onNavigateOffers(OfferCategory.MINUTES) },
                        MoreMenuItem(Icons.Outlined.CardGiftcard, if (isBn) "বান্ডেল প্যাক" else "Buy Bundles", TeletalkGreenDark, "more_buy_bundles") { onNavigateOffers(OfferCategory.BUNDLE) },
                        MoreMenuItem(Icons.Outlined.CurrencyExchange, if (isBn) "ক্যাশব্যাক অফার" else "Cashback Offers", TeletalkGreen, "more_cashback") { activeModal = ServiceModal.CashbackOffers },
                        MoreMenuItem(Icons.Outlined.LocalOffer, if (isBn) "ফ্রি অফার" else "Free Offers", TeletalkGreenDark, "more_free_offers") { onNavigateOffers(OfferCategory.FREE) },
                        MoreMenuItem(Icons.Outlined.Redeem, if (isBn) "আমার অফার" else "My Offer", TeletalkGreen, "more_my_offer") { onNavigateRoute(Routes.GENZ_OFFERS) },
                        MoreMenuItem(Icons.Outlined.CardGiftcard, if (isBn) "গিফট প্যাক" else "Gift Packs", AlljobsEmerald, "more_gift_packs") { activeModal = ServiceModal.GiftPacks },
                        MoreMenuItem(Icons.Outlined.PlayCircleOutline, if (isBn) "এন্টারটেইনমেন্ট" else "Entertainment", TeletalkGreen, "more_entertainment") { activeModal = ServiceModal.Entertainment },
                        MoreMenuItem(Icons.Outlined.Call, if (isBn) "রেট কাটার" else "Rate Cutter", TeletalkGreenDark, "more_rate_cutter") { activeModal = ServiceModal.RateCutter },
                        MoreMenuItem(Icons.Outlined.Group, if (isBn) "FnF নম্বর" else "FnF", TeletalkGreen, "more_fnf") { activeModal = ServiceModal.FnFManager }
                    )
                )
            }

            // 2. Recharge & Balance (matches uploaded screenshot 2; 6th crossed-out item omitted!)
            item {
                CleanServiceSectionCard(
                    title = if (isBn) "রিচার্জ ও ব্যালেন্স" else "Recharge & Balance",
                    items = listOf(
                        MoreMenuItem(Icons.Outlined.AccountBalanceWallet, if (isBn) "রিচার্জ" else "Recharge", TeletalkGreen, "more_recharge") { onNavigateRoute(Routes.RECHARGE) },
                        MoreMenuItem(Icons.Outlined.SendToMobile, if (isBn) "ব্যালেন্স ট্রান্সফার" else "Balance Transfer", TeletalkGreenDark, "more_transfer") { onNavigateRoute(Routes.BALANCE_TRANSFER) },
                        MoreMenuItem(Icons.Outlined.ReceiptLong, if (isBn) "বিল স্টেটমেন্ট" else "Itemized Bill", TeletalkGreen, "more_itemized_bill") { onNavigateRoute(Routes.USAGE_HISTORY) },
                        MoreMenuItem(Icons.Outlined.AddCard, if (isBn) "ইমার্জেন্সি ব্যালেন্স" else "Emergency Balance", TeletalkGreenDark, "more_emergency_balance") { activeModal = ServiceModal.EmergencyBalance },
                        MoreMenuItem(Icons.Outlined.History, if (isBn) "ব্যবহারের ইতিহাস" else "Usage History", TeletalkGreen, "more_usage_history") { onNavigateRoute(Routes.USAGE_HISTORY) }
                    )
                )
            }

            // 3. SIM Services (matches uploaded screenshot 3; adapted to Teletalk!)
            item {
                CleanServiceSectionCard(
                    title = if (isBn) "সিম সার্ভিসসমূহ" else "SIM Services",
                    items = listOf(
                        MoreMenuItem(Icons.Outlined.ReportProblem, if (isBn) "বন্ধ সিম চেক" else "Check Bondho SIM", TeleplanSms, "more_bondho_sim") {
                            activeModal = ServiceModal.InfoGuide(
                                titleEn = "Check Bondho SIM",
                                titleBn = "বন্ধ সিম চেক",
                                bodyEn = "Inactive Teletalk SIMs may qualify for special reactivation data and call offers.",
                                bodyBn = "দীর্ঘদিন বন্ধ থাকা টেলিটক সিমে স্পেশাল র‍্যাক্টিভেশন অফার থাকতে পারে।",
                                bulletsEn = listOf(
                                    "Insert your SIM and check balance/status via *152#",
                                    "Call 121 from another Teletalk number to verify reactivation offers",
                                    "Keep your NID handy if biometric re-verification is needed"
                                ),
                                bulletsBn = listOf(
                                    "সিমটি ফোনে লাগিয়ে *152# ডায়াল করে স্ট্যাটাস চেক করুন",
                                    "র‍্যাক্টিভেশন অফার জানতে অন্য টেলিটক নম্বর থেকে 121-এ কল করুন",
                                    "বায়োমেট্রিক যাচাই প্রয়োজন হলে NID সাথে রাখুন"
                                ),
                                dialCode = "*152#",
                                dialLabelEn = "Dial *152#",
                                dialLabelBn = "*152# ডায়াল করুন",
                                portalUrl = "https://www.teletalk.com.bd"
                            )
                        },
                        MoreMenuItem(Icons.Outlined.PersonOutline, if (isBn) "আমার সিমসমূহ" else "My SIMs", TeletalkGreen, "more_my_sims") {
                            activeModal = ServiceModal.InfoGuide(
                                titleEn = "My SIMs",
                                titleBn = "আমার সিমসমূহ",
                                bodyEn = "Logged-in SIM: ${account.phoneNumber.ifBlank { "Teletalk SIM" }}",
                                bodyBn = "লগইন নম্বর: ${account.phoneNumber.ifBlank { "টেলিটক সিম" }}",
                                bulletsEn = listOf(
                                    "Dial *551# to check your own Teletalk SIM number",
                                    "Dial *16001# to see all SIMs registered against your NID",
                                    "Visit a Customer Care Point for ownership updates"
                                ),
                                bulletsBn = listOf(
                                    "নিজের টেলিটক নম্বর দেখতে *551# ডায়াল করুন",
                                    "NID দিয়ে নিবন্ধিত সব সিম দেখতে *16001# ডায়াল করুন",
                                    "মালিকানা পরিবর্তনের জন্য কাস্টমার কেয়ার পয়েন্টে যান"
                                ),
                                dialCode = "*551#",
                                dialLabelEn = "Dial *551# (Own Number)",
                                dialLabelBn = "*551# (নিজের নম্বর)",
                                smsTarget = "154",
                                smsBody = "P",
                                smsLabelEn = "SMS 'P' to 154",
                                smsLabelBn = "154-এ 'P' SMS করুন"
                            )
                        },
                        MoreMenuItem(Icons.Outlined.SimCard, if (isBn) "নতুন সিম কিনুন" else "Buy New SIM", TeletalkGreen, "more_buy_sim") {
                            activeModal = ServiceModal.InfoGuide(
                                titleEn = "Buy New Teletalk SIM",
                                titleBn = "নতুন টেলিটক সিম কিনুন",
                                bodyEn = "Purchase a new Teletalk prepaid, Bornomala, Agami, or Gen Z SIM from your nearest center.",
                                bodyBn = "নিকটস্থ কাস্টমার কেয়ার বা রিটেইল পয়েন্ট থেকে নতুন টেলিটক সিম সংগ্রহ করুন।",
                                bulletsEn = listOf(
                                    "Bring your original NID / Smart Card",
                                    "Complete biometric fingerprint registration",
                                    "Activate exciting Gen Z & starter packages"
                                ),
                                bulletsBn = listOf(
                                    "মূল NID বা স্মার্ট কার্ড সাথে রাখুন",
                                    "বায়োমেট্রিক আঙুলের ছাপে রেজিস্ট্রেশন সম্পন্ন করুন",
                                    "জেন জি ও স্টার্টার অফার চালু করুন"
                                ),
                                navigateRoute = Routes.RETAIL_LOCATIONS,
                                navigateLabelEn = "Find Retail Locations",
                                navigateLabelBn = "রিটেইল লোকেশন দেখুন",
                                portalUrl = "https://www.teletalk.com.bd"
                            )
                        },
                        MoreMenuItem(Icons.Outlined.SwapHorizontalCircle, if (isBn) "সিম রিপ্লেস" else "Replace SIM", TeletalkGreenDark, "more_replace_sim") {
                            activeModal = ServiceModal.InfoGuide(
                                titleEn = "Replace Lost or Damaged SIM",
                                titleBn = "সিম রিপ্লেসমেন্ট",
                                bodyEn = "Replace a damaged, lost, or old SIM with a new 4G USIM keeping your same number.",
                                bodyBn = "একই নম্বর রেখে নষ্ট বা হারিয়ে যাওয়া সিম পরিবর্তন করে নতুন 4G সিম নিন।",
                                bulletsEn = listOf(
                                    "Carry the registered owner's NID number",
                                    "Visit your nearest Teletalk Customer Care Point",
                                    "Biometric verification is required for replacement"
                                ),
                                bulletsBn = listOf(
                                    "নিবন্ধিত মালিকের NID নম্বর সাথে রাখুন",
                                    "নিকটস্থ টেলিটক কাস্টমার কেয়ার পয়েন্টে যান",
                                    "রিপ্লেসমেন্টের জন্য বায়োমেট্রিক যাচাই লাগবে"
                                ),
                                navigateRoute = Routes.CARE_POINTS,
                                navigateLabelEn = "Customer Care Points",
                                navigateLabelBn = "কাস্টমার কেয়ার পয়েন্ট",
                                dialCode = "121",
                                dialLabelEn = "Call 121",
                                dialLabelBn = "121-এ কল করুন"
                            )
                        },
                        MoreMenuItem(Icons.Outlined.SimCardDownload, if (isBn) "eSIM মাইগ্রেশন" else "eSIM Migration", InfoBlue, "more_esim") {
                            activeModal = ServiceModal.InfoGuide(
                                titleEn = "eSIM Migration",
                                titleBn = "eSIM মাইগ্রেশন",
                                bodyEn = "Check eSIM availability and compatible devices for Teletalk connections.",
                                bodyBn = "টেলিটক eSIM সুবিধা এবং সমর্থিত ডিভাইসের তথ্য জানুন।",
                                bulletsEn = listOf(
                                    "Ensure your smartphone supports eSIM",
                                    "Confirm availability at your nearest Teletalk Customer Care",
                                    "Bring your original NID for verification"
                                ),
                                bulletsBn = listOf(
                                    "আপনার ফোনে eSIM সাপোর্ট আছে কি না নিশ্চিত করুন",
                                    "নিকটস্থ টেলিটক কাস্টমার কেয়ার থেকে তথ্য জানুন",
                                    "যাচাইয়ের জন্য মূল NID সাথে নিন"
                                ),
                                navigateRoute = Routes.CARE_POINTS,
                                portalUrl = "https://www.teletalk.com.bd"
                            )
                        },
                        MoreMenuItem(Icons.Outlined.SwapHoriz, if (isBn) "টেলিটকে আসুন" else "Migrate to Teletalk", TeletalkGreen, "more_migrate_teletalk") {
                            activeModal = ServiceModal.InfoGuide(
                                titleEn = "Migrate to Teletalk (MNP)",
                                titleBn = "টেলিটকে আসুন (MNP)",
                                bodyEn = "Port your existing mobile number from any operator to Teletalk without changing your digits.",
                                bodyBn = "নম্বর অপরিবর্তিত রেখে যেকোনো অপারেটর থেকে টেলিটকে চলে আসুন।",
                                bulletsEn = listOf(
                                    "Use your current number at least 90 days before porting",
                                    "Visit any Teletalk Customer Care Point with your NID",
                                    "Complete biometric MNP verification"
                                ),
                                bulletsBn = listOf(
                                    "বর্তমান অপারেটরে অন্তত ৯০ দিন ব্যবহার হতে হবে",
                                    "NID নিয়ে নিকটস্থ টেলিটক কাস্টমার কেয়ার পয়েন্টে যান",
                                    "বায়োমেট্রিক যাচাইয়ের মাধ্যমে MNP সম্পন্ন করুন"
                                ),
                                navigateRoute = Routes.CARE_POINTS,
                                dialCode = "121",
                                dialLabelEn = "Call 121 for MNP Help",
                                dialLabelBn = "MNP সহায়তার জন্য 121"
                            )
                        },
                        MoreMenuItem(Icons.Outlined.VerifiedUser, if (isBn) "মালিকানা পরিবর্তন" else "Ownership Transfer", TeletalkGreenDark, "more_ownership_transfer") {
                            activeModal = ServiceModal.InfoGuide(
                                titleEn = "Ownership Transfer",
                                titleBn = "মালিকানা পরিবর্তন",
                                bodyEn = "Transfer a Teletalk SIM legally from the current registered owner to a new owner.",
                                bodyBn = "বর্তমান মালিকের কাছ থেকে নতুন মালিকের নামে বৈধভাবে সিম হস্তান্তর করুন।",
                                bulletsEn = listOf(
                                    "Both current and new owners must visit Customer Care",
                                    "Both must bring valid NID / Smart Card",
                                    "Biometric verification completes the transfer"
                                ),
                                bulletsBn = listOf(
                                    "বর্তমান ও নতুন মালিক উভয়কে কাস্টমার কেয়ারে যেতে হবে",
                                    "উভয়ের বৈধ NID / স্মার্ট কার্ড সাথে থাকতে হবে",
                                    "বায়োমেট্রিক যাচাইয়ে মালিকানা পরিবর্তন সম্পন্ন হবে"
                                ),
                                navigateRoute = Routes.CARE_POINTS
                            )
                        },
                        MoreMenuItem(Icons.Outlined.Description, if (isBn) "সিম সার্টিফিকেট" else "SIM Certificate", InfoBlue, "more_sim_certificate") {
                            activeModal = ServiceModal.InfoGuide(
                                titleEn = "SIM Certificate",
                                titleBn = "সিম সার্টিফিকেট",
                                bodyEn = "Request an official ownership or usage certificate for your Teletalk SIM.",
                                bodyBn = "টেলিটক সিমের অফিসিয়াল মালিকানা বা ব্যবহার সার্টিফিকেটের জন্য আবেদন করুন।",
                                bulletsEn = listOf(
                                    "Visit a Teletalk Customer Care Point with your NID",
                                    "Submit an official certificate request",
                                    "Call 121 to check required documents & fees"
                                ),
                                bulletsBn = listOf(
                                    "NID নিয়ে টেলিটক কাস্টমার কেয়ার পয়েন্টে যান",
                                    "অফিসিয়াল সার্টিফিকেটের আবেদন জমা দিন",
                                    "প্রয়োজনীয় কাগজপত্র জানতে 121-এ কল করুন"
                                ),
                                navigateRoute = Routes.CARE_POINTS,
                                dialCode = "121"
                            )
                        },
                        MoreMenuItem(Icons.Outlined.WifiCalling3, "VoLTE", TeletalkGreen, "more_volte") {
                            activeModal = ServiceModal.InfoGuide(
                                titleEn = "Teletalk 4G VoLTE",
                                titleBn = "টেলিটক 4G VoLTE",
                                bodyEn = "Enjoy HD voice calls and faster call setup on compatible 4G smartphones.",
                                bodyBn = "সাপোর্টেড 4G ফোনে HD ভয়েস কল ও দ্রুত কানেকশন উপভোগ করুন।",
                                bulletsEn = listOf(
                                    "Enable '4G / LTE' and 'VoLTE Calls' in your phone Settings → Mobile Network",
                                    "Use a Teletalk 4G USIM card",
                                    "Call 121 if VoLTE isn't enabled on your number"
                                ),
                                bulletsBn = listOf(
                                    "ফোনের Settings → Mobile Network থেকে 4G এবং VoLTE চালু করুন",
                                    "টেলিটক 4G USIM ব্যবহার নিশ্চিত করুন",
                                    "চালু না থাকলে 121-এ যোগাযোগ করুন"
                                ),
                                dialCode = "121",
                                dialLabelEn = "Call 121",
                                dialLabelBn = "121-এ কল করুন"
                            )
                        }
                    )
                )
            }

            // 4. Help and Support (matches uploaded screenshot 4)
            item {
                CleanServiceSectionCard(
                    title = if (isBn) "হেল্প অ্যান্ড সাপোর্ট" else "Help and Support",
                    items = listOf(
                        MoreMenuItem(Icons.Outlined.ChatBubbleOutline, if (isBn) "লাইভ চ্যাট" else "Live Chat", TeletalkGreen, "more_live_chat") {
                            activeModal = ServiceModal.InfoGuide(
                                titleEn = "Customer Support & Live Chat",
                                titleBn = "সাপোর্ট ও লাইভ চ্যাট",
                                bodyEn = "Reach Teletalk Customer Care quickly by phone, SMS, or official online portal.",
                                bodyBn = "ফোন, SMS বা অফিসিয়াল পোর্টালের মাধ্যমে দ্রুত টেলিটক সাপোর্টে যোগাযোগ করুন।",
                                dialCode = "121",
                                dialLabelEn = "Call 121 Helpline",
                                dialLabelBn = "121 হেল্পলাইনে কল",
                                smsTarget = "121",
                                smsBody = "Help",
                                smsLabelEn = "SMS 121",
                                smsLabelBn = "121-এ SMS পাঠান",
                                portalUrl = "https://www.teletalk.com.bd"
                            )
                        },
                        MoreMenuItem(Icons.Outlined.LocationOn, if (isBn) "স্টোর লোকেটর" else "Store Locator", TeletalkGreenDark, "more_store_locator") { onNavigateRoute(Routes.RETAIL_LOCATIONS) },
                        MoreMenuItem(Icons.Outlined.NetworkCheck, if (isBn) "নেটওয়ার্ক অভিযোগ" else "Network Complaint", InfoBlue, "more_network_complaint") { activeModal = ServiceModal.NetworkComplaint },
                        MoreMenuItem(Icons.Outlined.WavingHand, "SignLine", TeletalkGreen, "more_signline") {
                            activeModal = ServiceModal.InfoGuide(
                                titleEn = "SignLine Support",
                                titleBn = "সাইনলাইন সহায়তা",
                                bodyEn = "Accessible customer support assistance for hearing- and speech-impaired subscribers.",
                                bodyBn = "শ্রবণ ও বাক্‌প্রতিবন্ধী গ্রাহকদের জন্য সহজগম্য কাস্টমার সাপোর্ট।",
                                navigateRoute = Routes.CARE_POINTS,
                                navigateLabelEn = "Nearest Care Center",
                                navigateLabelBn = "নিকটস্থ কেয়ার সেন্টার",
                                smsTarget = "121",
                                smsBody = "Support request"
                            )
                        },
                        MoreMenuItem(Icons.Outlined.Shield, if (isBn) "জরুরি সেবা" else "Emergency Service", AlertRed, "more_emergency_service") { onNavigateRoute(Routes.EMERGENCY_SERVICES) },
                        MoreMenuItem(Icons.Outlined.HelpOutline, if (isBn) "সাধারণ প্রশ্ন" else "FAQ", TeletalkGreenDark, "more_faq") { activeModal = ServiceModal.Faq },
                        MoreMenuItem(Icons.Outlined.RateReview, if (isBn) "মতামত দিন" else "Give Feedback", TeletalkGreen, "more_feedback") { activeModal = ServiceModal.GiveFeedback }
                    )
                )
            }

            // Existing Teletalk Extras (Alljobs, TelePoints, Refer & Win, Weather, Digital, About)
            item {
                CleanServiceSectionCard(
                    title = strings.others,
                    items = listOf(
                        MoreMenuItem(Icons.Rounded.PersonAdd, strings.referAndWin, InfoBlue, "more_refer") { onNavigateRoute(Routes.REFER) },
                        MoreMenuItem(Icons.Rounded.Stars, strings.telePoints, TeleplanMinutes, "more_points") { onNavigateRoute(Routes.TELEPOINTS) },
                        MoreMenuItem(Icons.Rounded.WorkOutline, strings.alljobs, TeletalkGreen, "more_alljobs") { onNavigateRoute(Routes.ALLJOBS) },
                        MoreMenuItem(Icons.Rounded.LocalHospital, strings.emergencyLocation, AlertRed, "more_em_loc") { onNavigateRoute(Routes.EMERGENCY_LOCATIONS) },
                        MoreMenuItem(Icons.Rounded.Cloud, strings.weather, InfoBlue, "more_weather") { onNavigateRoute(Routes.WEATHER) },
                        MoreMenuItem(Icons.Rounded.PhoneAndroid, strings.digitalServices, AlljobsEmerald, "more_digital") { onNavigateRoute(Routes.DIGITAL_SERVICES) },
                        MoreMenuItem(Icons.Outlined.SupportAgent, strings.customerCarePoint, Color(0xFFEC407A), "more_care_points") { onNavigateRoute(Routes.CARE_POINTS) },
                        MoreMenuItem(Icons.Rounded.Info, strings.about, TeletalkGreenDark, "more_about") { onNavigateRoute(Routes.ABOUT) }
                    )
                )
            }

            // Sign Out Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onSignOut)
                        .testTag("sign_out_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PowerSettingsNew,
                            contentDescription = strings.signOut,
                            tint = AlertRed
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = strings.signOut,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = AlertRed
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }

    activeModal?.let { modal ->
        ServiceModalHost(
            modal = modal,
            account = account,
            isBn = isBn,
            onDismiss = { activeModal = null },
            onOfferSelected = onOfferSelected,
            onNavigateRoute = onNavigateRoute
        )
    }
}

@Composable
private fun CleanServiceSectionCard(
    title: String,
    items: List<MoreMenuItem>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 14.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(start = 8.dp, bottom = 12.dp)
            )
            items.chunked(3).forEachIndexed { rowIdx, rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    rowItems.forEach { item ->
                        CircularServiceTile(
                            item = item,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat(3 - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
                if (rowIdx < (items.size - 1) / 3) {
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }
    }
}

@Composable
private fun CircularServiceTile(
    item: MoreMenuItem,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = item.onClick)
            .padding(vertical = 8.dp, horizontal = 2.dp)
            .let { if (item.testTag.isNotEmpty()) it.testTag(item.testTag) else it },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier.size(52.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp,
            border = BorderStroke(1.dp, item.tint.copy(alpha = 0.14f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(item.tint.copy(alpha = 0.06f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = item.label,
                    tint = item.tint,
                    modifier = Modifier.size(25.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = item.label,
            fontSize = 11.5.sp,
            lineHeight = 14.5.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 2.dp)
        )
    }
}
