package com.example.data.local

import android.content.Context
import android.database.sqlite.SQLiteConstraintException
import androidx.room.withTransaction
import com.example.data.ActivePack
import com.example.data.OfferCategory
import com.example.data.OfferItem
import com.example.data.ParsedSimBalance
import com.example.data.TelecomTransaction
import com.example.data.UserAccount
import com.example.data.UserNotification
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.UUID
import kotlin.math.max
import kotlin.math.roundToInt

class LocalTeletalkRepository(
    context: Context
) {
    private val db = TeletalkDatabase.getInstance(context)
    private val dao = db.teletalkDao()
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    @Volatile
    private var failedAttempts = 0

    @Volatile
    private var lockoutUntilMillis = 0L

    fun getSavedSessionUserId(): String? = prefs.getString(KEY_ACTIVE_USER_ID, null)?.takeIf { it.isNotBlank() }

    fun saveSessionUserId(userId: String, persist: Boolean) {
        if (persist) {
            prefs.edit().putString(KEY_ACTIVE_USER_ID, userId).apply()
        } else {
            prefs.edit().remove(KEY_ACTIVE_USER_ID).apply()
        }
    }

    fun clearSession() {
        prefs.edit().remove(KEY_ACTIVE_USER_ID).apply()
    }

    fun normalizePhone(raw: String): String {
        val digits = raw.filter { it.isDigit() }
        return when {
            digits.startsWith("8801") && digits.length == 13 -> digits.removePrefix("88")
            digits.startsWith("1") && digits.length == 10 -> "0$digits"
            else -> digits.take(15)
        }
    }

    suspend fun isPhoneRegistered(rawPhone: String): Boolean = withContext(Dispatchers.IO) {
        val phone = normalizePhone(rawPhone)
        phone.length >= 10 && dao.getAccountByPhone(phone) != null
    }

    suspend fun registerAccount(
        rawPhone: String,
        password: String,
        displayName: String,
        gender: String = "Male",
        birthday: String = "",
        address: String = "Dhaka, Bangladesh",
        languageCode: String = "en"
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val phone = normalizePhone(rawPhone)
            require(phone.length in 10..15) { "Please enter a valid mobile number (e.g. 015XXXXXXXX)." }
            require(password.length >= 6) { "Password must be at least 6 characters." }
            if (dao.getAccountByPhone(phone) != null) {
                return@withContext Result.failure(IllegalStateException("This mobile number is already registered. Please login."))
            }

            val now = System.currentTimeMillis()
            val userId = "tt_" + UUID.randomUUID().toString().replace("-", "").take(20)
            val safeName = displayName.trim().take(80).ifEmpty { "Teletalk Subscriber" }
            val safeGender = if (gender in listOf("Male", "Female", "Other")) gender else "Male"
            val safeAddress = address.trim().take(160).ifEmpty { "Dhaka, Bangladesh" }
            val safeLang = if (languageCode == "bn") "bn" else "en"
            val referral = "TT-" + phone.takeLast(4) + userId.takeLast(2).uppercase()
            val passwordHash = PasswordSecurity.hashPassword(password)

            db.withTransaction {
                dao.insertAccount(
                    UserAccountEntity(
                        userId = userId,
                        phoneNumber = phone,
                        passwordHash = passwordHash,
                        displayName = safeName,
                        email = "",
                        gender = safeGender,
                        birthday = birthday.trim().take(40),
                        address = safeAddress,
                        balance = 0.0,
                        dataMb = 0.0,
                        minutes = 0.0,
                        smsCount = 0L,
                        telePoints = 0L,
                        languageCode = safeLang,
                        referralCode = referral,
                        createdAtMillis = now,
                        updatedAtMillis = now
                    )
                )
                dao.insertNotification(
                    NotificationEntity(
                        id = newId("ntf"),
                        userId = userId,
                        title = "Welcome to My Teletalk",
                        body = "Number $phone registered. Tap Sync SIM (*152#) on the Home screen to check your real Teletalk SIM balance.",
                        category = "SYSTEM",
                        seen = false,
                        createdAtMillis = now
                    )
                )
            }
            Result.success(phone)
        } catch (e: CancellationException) {
            throw e
        } catch (_: SQLiteConstraintException) {
            Result.failure(IllegalStateException("This mobile number is already registered. Please login."))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun loginWithPassword(
        rawPhone: String,
        password: String,
        keepLoggedIn: Boolean
    ): Result<UserAccount> = withContext(Dispatchers.IO) {
        try {
            val now = System.currentTimeMillis()
            if (now < lockoutUntilMillis) {
                val waitSec = ((lockoutUntilMillis - now) / 1000L).coerceAtLeast(1L)
                return@withContext Result.failure(
                    IllegalStateException("Too many failed attempts. Try again in ${waitSec}s.")
                )
            }
            val phone = normalizePhone(rawPhone)
            require(phone.length in 10..15) { "Enter a valid registered mobile number." }
            require(password.isNotEmpty()) { "Enter your password." }

            val account = dao.getAccountByPhone(phone)
            if (account == null || !PasswordSecurity.verifyPassword(password, account.passwordHash)) {
                failedAttempts += 1
                if (failedAttempts >= MAX_FAILED_ATTEMPTS) {
                    lockoutUntilMillis = System.currentTimeMillis() + LOCKOUT_DURATION_MS
                    failedAttempts = 0
                }
                return@withContext Result.failure(
                    IllegalArgumentException("Incorrect mobile number or password.")
                )
            }

            failedAttempts = 0
            lockoutUntilMillis = 0L
            saveSessionUserId(account.userId, persist = keepLoggedIn)
            Result.success(account.toModel())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun resetPasswordByPhone(rawPhone: String, newPassword: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val phone = normalizePhone(rawPhone)
            require(phone.length in 10..15) { "Enter a valid mobile number." }
            require(newPassword.length >= 6) { "New password must be at least 6 characters." }
            val newHash = PasswordSecurity.hashPassword(newPassword)
            val rows = dao.updatePasswordByPhone(phone, newHash, System.currentTimeMillis())
            if (rows == 0) {
                return@withContext Result.failure(IllegalStateException("No account found for this mobile number."))
            }
            failedAttempts = 0
            lockoutUntilMillis = 0L
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun accountExists(userId: String): Boolean = withContext(Dispatchers.IO) {
        dao.getAccountById(userId) != null
    }

    fun observeAccount(userId: String): Flow<UserAccount?> =
        dao.observeAccount(userId).map { it?.toModel() }

    fun observeTransactions(userId: String): Flow<List<TelecomTransaction>> =
        dao.observeTransactions(userId).map { list -> list.map { it.toModel() } }

    fun observeActivePacks(userId: String): Flow<List<ActivePack>> =
        dao.observeActivePacks(userId).map { list -> list.map { it.toModel() } }

    fun observeNotifications(userId: String): Flow<List<UserNotification>> =
        dao.observeNotifications(userId).map { list -> list.map { it.toModel() } }

    suspend fun updateProfile(
        userId: String,
        displayName: String,
        phoneNumber: String,
        email: String,
        gender: String,
        birthday: String,
        address: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val cleanName = displayName.trim().take(80)
            require(cleanName.isNotEmpty()) { "Display name cannot be empty." }
            val cleanPhone = normalizePhone(phoneNumber).take(20)
            require(cleanPhone.length in 10..15) { "Enter a valid phone number." }
            val existingByPhone = dao.getAccountByPhone(cleanPhone)
            if (existingByPhone != null && existingByPhone.userId != userId) {
                return@withContext Result.failure(IllegalStateException("Another account already uses this mobile number."))
            }
            val cleanGender = if (gender in listOf("Male", "Female", "Other", "")) gender else "Other"
            dao.updateProfile(
                userId = userId,
                displayName = cleanName,
                phoneNumber = cleanPhone,
                email = email.trim().take(120),
                gender = cleanGender,
                birthday = birthday.trim().take(40),
                address = address.trim().take(160),
                updatedAtMillis = System.currentTimeMillis()
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateLanguage(userId: String, languageCode: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val code = if (languageCode == "bn") "bn" else "en"
            dao.updateLanguage(userId, code, System.currentTimeMillis())
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun syncSimBalance(
        userId: String,
        parsed: ParsedSimBalance
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            require(parsed.hasAnyValue) { "No balance, MB, minute, or SMS values found." }
            val now = System.currentTimeMillis()
            db.withTransaction {
                val fresh = dao.getAccountById(userId)
                    ?: throw IllegalStateException("Account not found.")
                val newBalance = parsed.balanceTk?.let { roundCurrency(it.coerceAtLeast(0.0)) } ?: fresh.balance
                val newDataMb = parsed.dataMb?.let { roundCurrency(it.coerceAtLeast(0.0)) } ?: fresh.dataMb
                val newMinutes = parsed.minutes?.let { roundCurrency(it.coerceAtLeast(0.0)) } ?: fresh.minutes
                val newSms = parsed.smsCount?.coerceAtLeast(0L) ?: fresh.smsCount
                dao.updateBalances(
                    userId = fresh.userId,
                    balance = newBalance,
                    dataMb = newDataMb,
                    minutes = newMinutes,
                    smsCount = newSms,
                    telePoints = fresh.telePoints,
                    updatedAtMillis = now
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun performRecharge(
        account: UserAccount,
        phoneNumber: String,
        amount: Int
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            require(amount in 10..50000) { "Recharge amount must be between ৳10 and ৳50,000." }
            val cleanPhone = normalizePhone(phoneNumber).take(20)
            require(cleanPhone.length >= 10) { "Enter a valid phone number." }
            val now = System.currentTimeMillis()
            val earnedPoints = max(1L, (amount / 5).toLong())

            db.withTransaction {
                val fresh = dao.getAccountById(account.userId)
                    ?: throw IllegalStateException("Account not found.")
                dao.updateBalances(
                    userId = fresh.userId,
                    balance = roundCurrency(fresh.balance + amount),
                    dataMb = fresh.dataMb,
                    minutes = fresh.minutes,
                    smsCount = fresh.smsCount,
                    telePoints = fresh.telePoints + earnedPoints,
                    updatedAtMillis = now
                )
                dao.insertTransaction(
                    TransactionEntity(
                        id = newId("tx"),
                        userId = fresh.userId,
                        type = "RECHARGE",
                        title = "Telecharge ৳$amount",
                        subtitle = "Recharged to $cleanPhone • +$earnedPoints Pts",
                        amount = amount.toDouble(),
                        pointsDelta = earnedPoints,
                        targetPhone = cleanPhone,
                        dataMbDelta = 0.0,
                        minutesDelta = 0.0,
                        smsDelta = 0L,
                        validityDays = 0L,
                        createdAtMillis = now
                    )
                )
                dao.insertNotification(
                    NotificationEntity(
                        id = newId("ntf"),
                        userId = fresh.userId,
                        title = "Recharge Successful",
                        body = "৳$amount has been added to $cleanPhone. You earned $earnedPoints TelePoints.",
                        category = "TRANSACTION",
                        seen = false,
                        createdAtMillis = now
                    )
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun performBalanceTransfer(
        account: UserAccount,
        recipientPhone: String,
        amount: Int
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            require(amount in 10..5000) { "Transfer amount must be between ৳10 and ৳5,000." }
            val cleanPhone = normalizePhone(recipientPhone).take(20)
            require(cleanPhone.length >= 10) { "Enter a valid recipient phone number." }
            val now = System.currentTimeMillis()

            db.withTransaction {
                val fresh = dao.getAccountById(account.userId)
                    ?: throw IllegalStateException("Account not found.")
                check(fresh.balance >= amount) { "Insufficient balance for this transfer." }

                dao.updateBalances(
                    userId = fresh.userId,
                    balance = roundCurrency(fresh.balance - amount),
                    dataMb = fresh.dataMb,
                    minutes = fresh.minutes,
                    smsCount = fresh.smsCount,
                    telePoints = fresh.telePoints,
                    updatedAtMillis = now
                )
                dao.insertTransaction(
                    TransactionEntity(
                        id = newId("tx"),
                        userId = fresh.userId,
                        type = "TRANSFER",
                        title = "Balance Transfer ৳$amount",
                        subtitle = "Sent to $cleanPhone",
                        amount = amount.toDouble(),
                        pointsDelta = 0L,
                        targetPhone = cleanPhone,
                        dataMbDelta = 0.0,
                        minutesDelta = 0.0,
                        smsDelta = 0L,
                        validityDays = 0L,
                        createdAtMillis = now
                    )
                )
                dao.insertNotification(
                    NotificationEntity(
                        id = newId("ntf"),
                        userId = fresh.userId,
                        title = "Balance Transferred",
                        body = "৳$amount transferred to $cleanPhone successfully.",
                        category = "SECURITY",
                        seen = false,
                        createdAtMillis = now
                    )
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun purchaseOffer(
        account: UserAccount,
        offer: OfferItem
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val isPointsOffer = offer.category == OfferCategory.FREE
            val packSummary = buildPackSummary(offer.dataLabel, offer.minutes, offer.sms)
            val now = System.currentTimeMillis()

            db.withTransaction {
                val fresh = dao.getAccountById(account.userId)
                    ?: throw IllegalStateException("Account not found.")
                if (isPointsOffer) {
                    check(fresh.telePoints >= offer.pointsCost) { "Not enough TelePoints to redeem this offer." }
                } else {
                    check(fresh.balance >= offer.priceBdt) { "Insufficient balance. Recharge first to activate." }
                }

                val newBalance = if (isPointsOffer) fresh.balance else roundCurrency(fresh.balance - offer.priceBdt)
                val newPoints = if (isPointsOffer) {
                    fresh.telePoints - offer.pointsCost
                } else {
                    fresh.telePoints + offer.bonusPoints
                }

                dao.updateBalances(
                    userId = fresh.userId,
                    balance = newBalance,
                    dataMb = roundCurrency(fresh.dataMb + offer.dataMb),
                    minutes = roundCurrency(fresh.minutes + offer.minutes),
                    smsCount = fresh.smsCount + offer.sms,
                    telePoints = newPoints,
                    updatedAtMillis = now
                )
                dao.insertActivePack(
                    ActivePackEntity(
                        id = newId("pk"),
                        userId = fresh.userId,
                        name = packSummary.take(120),
                        category = when (offer.category) {
                            OfferCategory.INTERNET -> "Internet"
                            OfferCategory.MINUTES -> "Minutes"
                            OfferCategory.SMS -> "SMS"
                            OfferCategory.BUNDLE -> "Bundle"
                            OfferCategory.FREE -> "Free"
                            OfferCategory.ALL -> "Bundle"
                        },
                        dataMb = offer.dataMb,
                        minutes = offer.minutes.toDouble(),
                        smsCount = offer.sms.toLong(),
                        validityLabel = offer.validityLabel.take(40),
                        price = offer.priceBdt.toDouble(),
                        activatedAtMillis = now
                    )
                )
                dao.insertTransaction(
                    TransactionEntity(
                        id = newId("tx"),
                        userId = fresh.userId,
                        type = if (isPointsOffer) "POINTS_REDEEM" else "OFFER",
                        title = packSummary.take(120),
                        subtitle = if (isPointsOffer) "Redeemed ${offer.pointsCost} Pts • ${offer.validityLabel}" else "${offer.validityLabel} • +${offer.bonusPoints} Pts",
                        amount = offer.priceBdt.toDouble(),
                        pointsDelta = if (isPointsOffer) -offer.pointsCost.toLong() else offer.bonusPoints.toLong(),
                        targetPhone = fresh.phoneNumber,
                        dataMbDelta = offer.dataMb,
                        minutesDelta = offer.minutes.toDouble(),
                        smsDelta = offer.sms.toLong(),
                        validityDays = offer.validityDays.toLong(),
                        createdAtMillis = now
                    )
                )
                dao.insertNotification(
                    NotificationEntity(
                        id = newId("ntf"),
                        userId = fresh.userId,
                        title = if (isPointsOffer) "Reward Redeemed" else "Pack Activated",
                        body = "$packSummary (${offer.validityLabel}) is now active on your account.",
                        category = "OFFER",
                        seen = false,
                        createdAtMillis = now
                    )
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun purchaseTeleplan(
        account: UserAccount,
        dataMb: Double,
        dataLabel: String,
        minutes: Int,
        sms: Int,
        validityDays: Int,
        price: Double
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            require(price > 0.0) { "Select at least one data, minute, or SMS option." }
            val earnedPoints = max(1L, (price / 5.0).roundToInt().toLong())
            val summary = "Teleplan: " + buildPackSummary(dataLabel, minutes, sms)
            val validityLabel = "$validityDays DAY"
            val now = System.currentTimeMillis()

            db.withTransaction {
                val fresh = dao.getAccountById(account.userId)
                    ?: throw IllegalStateException("Account not found.")
                check(fresh.balance >= price) { "Insufficient balance. Recharge first to activate." }

                dao.updateBalances(
                    userId = fresh.userId,
                    balance = roundCurrency(fresh.balance - price),
                    dataMb = roundCurrency(fresh.dataMb + dataMb),
                    minutes = roundCurrency(fresh.minutes + minutes),
                    smsCount = fresh.smsCount + sms,
                    telePoints = fresh.telePoints + earnedPoints,
                    updatedAtMillis = now
                )
                dao.insertActivePack(
                    ActivePackEntity(
                        id = newId("pk"),
                        userId = fresh.userId,
                        name = summary.take(120),
                        category = "Teleplan",
                        dataMb = dataMb,
                        minutes = minutes.toDouble(),
                        smsCount = sms.toLong(),
                        validityLabel = validityLabel,
                        price = price,
                        activatedAtMillis = now
                    )
                )
                dao.insertTransaction(
                    TransactionEntity(
                        id = newId("tx"),
                        userId = fresh.userId,
                        type = "TELEPLAN",
                        title = summary.take(120),
                        subtitle = "Custom Plan • $validityLabel • +$earnedPoints Pts",
                        amount = price,
                        pointsDelta = earnedPoints,
                        targetPhone = fresh.phoneNumber,
                        dataMbDelta = dataMb,
                        minutesDelta = minutes.toDouble(),
                        smsDelta = sms.toLong(),
                        validityDays = validityDays.toLong(),
                        createdAtMillis = now
                    )
                )
                dao.insertNotification(
                    NotificationEntity(
                        id = newId("ntf"),
                        userId = fresh.userId,
                        title = "Teleplan Activated",
                        body = "Your custom $validityLabel plan is active ($summary).",
                        category = "OFFER",
                        seen = false,
                        createdAtMillis = now
                    )
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun markNotificationSeen(userId: String, notificationId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            dao.markNotificationSeen(userId, notificationId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteNotification(userId: String, notificationId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            dao.deleteNotification(userId, notificationId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteTransaction(userId: String, transactionId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            dao.deleteTransaction(userId, transactionId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun newId(prefix: String): String =
        "${prefix}_" + UUID.randomUUID().toString().replace("-", "").take(16)

    private fun buildPackSummary(dataLabel: String, minutes: Int, sms: Int): String {
        val parts = mutableListOf<String>()
        if (dataLabel != "0 GB" && dataLabel != "0 MB") parts.add(dataLabel)
        if (minutes > 0) parts.add("$minutes Min")
        if (sms > 0) parts.add("$sms SMS")
        return if (parts.isEmpty()) "Custom Pack" else parts.joinToString(" + ")
    }

    private fun roundCurrency(value: Double): Double = (value * 100.0).roundToInt() / 100.0

    private companion object {
        const val PREFS_NAME = "teletalk_session"
        const val KEY_ACTIVE_USER_ID = "active_user_id"
        const val MAX_FAILED_ATTEMPTS = 5
        const val LOCKOUT_DURATION_MS = 30_000L
    }
}
