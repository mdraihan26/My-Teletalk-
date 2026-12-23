package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.math.max
import kotlin.math.roundToInt

class TeletalkRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(expectedUid: String? = null): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to continue.")
        if (expectedUid != null && uid != expectedUid) {
            throw IllegalStateException("Active account changed; refusing cross-user operation.")
        }
        return uid
    }

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    fun observeAccount(userId: String): Flow<UserAccount?> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid"
        emitAll(
            userDoc(uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(UserAccount::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.GET, path, uid)
                    throw error
                }
        )
    }

    fun observeTransactions(userId: String): Flow<List<TelecomTransaction>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/transactions"
        emitAll(
            userDoc(uid).collection("transactions")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(100)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(TelecomTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeActivePacks(userId: String): Flow<List<ActivePack>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/activePacks"
        emitAll(
            userDoc(uid).collection("activePacks")
                .orderBy("activatedAt", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(ActivePack::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeNotifications(userId: String): Flow<List<UserNotification>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/notifications"
        emitAll(
            userDoc(uid).collection("notifications")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(UserNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    private fun logStreamErrorIfActive(
        error: Throwable,
        op: OperationType,
        path: String,
        uid: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
    }

    suspend fun ensureAccountProvisioned(
        user: FirebaseUser,
        pendingProfile: PendingLoginProfile? = null
    ): Result<Unit> {
        val uid = user.uid
        val path = "users/$uid"
        return try {
            requireUserId(uid)
            val snap = userDoc(uid).get().await()
            val cleanPhone = pendingProfile?.phoneNumber?.trim()?.filter { it.isDigit() }?.take(20).orEmpty()
            val cleanName = pendingProfile?.displayName?.trim()?.take(80).orEmpty()
            val cleanGender = pendingProfile?.gender?.trim().orEmpty()
            val cleanBirthday = pendingProfile?.birthday?.trim()?.take(40).orEmpty()
            val cleanAddress = pendingProfile?.address?.trim()?.take(160).orEmpty()
            val cleanLang = if (pendingProfile?.languageCode == "bn") "bn" else "en"

            if (!snap.exists()) {
                val finalName = cleanName.ifEmpty {
                    user.displayName?.trim()?.take(80)?.takeIf { it.isNotEmpty() } ?: "Teletalk Subscriber"
                }
                val finalPhone = cleanPhone.ifEmpty { "01575880456" }
                val finalGender = if (cleanGender in listOf("Male", "Female", "Other")) cleanGender else "Male"
                val finalAddress = cleanAddress.ifEmpty { "Dhaka, Bangladesh" }
                val safeEmail = user.email?.trim()?.take(120) ?: ""
                val referral = "TT-" + uid.take(6).uppercase()
                val batch = db.batch()
                val accountPayload = mapOf(
                    "userId" to uid,
                    "displayName" to finalName,
                    "phoneNumber" to finalPhone,
                    "email" to safeEmail,
                    "gender" to finalGender,
                    "birthday" to cleanBirthday,
                    "address" to finalAddress,
                    "balance" to 250.0,
                    "dataMb" to 1263.91,
                    "minutes" to 45.0,
                    "smsCount" to 20L,
                    "telePoints" to 650L,
                    "languageCode" to cleanLang,
                    "referralCode" to referral,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                batch.set(userDoc(uid), accountPayload)

                val notifRef = userDoc(uid).collection("notifications").document()
                batch.set(
                    notifRef,
                    mapOf(
                        "userId" to uid,
                        "title" to "Welcome to My Teletalk",
                        "body" to "Number $finalPhone connected with ৳250 starter balance, 1.2 GB data, and 650 TelePoints.",
                        "category" to "SYSTEM",
                        "seen" to false,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )

                val txRef = userDoc(uid).collection("transactions").document()
                batch.set(
                    txRef,
                    mapOf(
                        "userId" to uid,
                        "type" to "BONUS",
                        "title" to "Welcome Starter Bonus",
                        "subtitle" to "1.2 GB + 45 Min + 20 SMS + 650 Pts",
                        "amount" to 250.0,
                        "pointsDelta" to 650L,
                        "targetPhone" to finalPhone,
                        "dataMbDelta" to 1263.91,
                        "minutesDelta" to 45.0,
                        "smsDelta" to 20L,
                        "validityDays" to 30L,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.commit().await()
            } else if (pendingProfile != null) {
                val updates = mutableMapOf<String, Any>()
                if (cleanPhone.length >= 10) updates["phoneNumber"] = cleanPhone
                if (cleanName.isNotEmpty()) updates["displayName"] = cleanName
                if (cleanGender in listOf("Male", "Female", "Other")) updates["gender"] = cleanGender
                if (cleanBirthday.isNotEmpty()) updates["birthday"] = cleanBirthday
                if (cleanAddress.isNotEmpty()) updates["address"] = cleanAddress
                if (updates.isNotEmpty()) {
                    updates["updatedAt"] = FieldValue.serverTimestamp()
                    userDoc(uid).update(updates).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfile(
        userId: String,
        displayName: String,
        phoneNumber: String,
        email: String,
        gender: String,
        birthday: String,
        address: String
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val cleanName = displayName.trim().take(80)
            require(cleanName.isNotEmpty()) { "Display name cannot be empty." }
            val cleanGender = if (gender in listOf("Male", "Female", "Other", "")) gender else "Other"
            userDoc(uid).update(
                mapOf(
                    "displayName" to cleanName,
                    "phoneNumber" to phoneNumber.trim().take(20),
                    "email" to email.trim().take(120),
                    "gender" to cleanGender,
                    "birthday" to birthday.trim().take(40),
                    "address" to address.trim().take(160),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateLanguage(userId: String, languageCode: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val code = if (languageCode == "bn") "bn" else "en"
            userDoc(uid).update(
                mapOf(
                    "languageCode" to code,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun performRecharge(
        account: UserAccount,
        phoneNumber: String,
        amount: Int
    ): Result<Unit> {
        val uid = account.userId
        val path = "users/$uid"
        return try {
            requireUserId(uid)
            require(amount in 10..50000) { "Recharge amount must be between ৳10 and ৳50,000." }
            val cleanPhone = phoneNumber.trim().take(20)
            require(cleanPhone.length >= 10) { "Enter a valid phone number." }

            val earnedPoints = max(1L, (amount / 5).toLong())
            val batch = db.batch()
            batch.update(
                userDoc(uid),
                mapOf(
                    "balance" to roundCurrency(account.balance + amount),
                    "telePoints" to account.telePoints + earnedPoints,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val txRef = userDoc(uid).collection("transactions").document()
            batch.set(
                txRef,
                mapOf(
                    "userId" to uid,
                    "type" to "RECHARGE",
                    "title" to "Telecharge ৳$amount",
                    "subtitle" to "Recharged to $cleanPhone • +$earnedPoints Pts",
                    "amount" to amount.toDouble(),
                    "pointsDelta" to earnedPoints,
                    "targetPhone" to cleanPhone,
                    "dataMbDelta" to 0.0,
                    "minutesDelta" to 0.0,
                    "smsDelta" to 0L,
                    "validityDays" to 0L,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            val notifRef = userDoc(uid).collection("notifications").document()
            batch.set(
                notifRef,
                mapOf(
                    "userId" to uid,
                    "title" to "Recharge Successful",
                    "body" to "৳$amount has been added to $cleanPhone. You earned $earnedPoints TelePoints.",
                    "category" to "TRANSACTION",
                    "seen" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun performBalanceTransfer(
        account: UserAccount,
        recipientPhone: String,
        amount: Int
    ): Result<Unit> {
        val uid = account.userId
        val path = "users/$uid"
        return try {
            requireUserId(uid)
            require(amount in 10..5000) { "Transfer amount must be between ৳10 and ৳5,000." }
            val cleanPhone = recipientPhone.trim().take(20)
            require(cleanPhone.length >= 10) { "Enter a valid recipient phone number." }
            check(account.balance >= amount) { "Insufficient balance for this transfer." }

            val batch = db.batch()
            batch.update(
                userDoc(uid),
                mapOf(
                    "balance" to roundCurrency(account.balance - amount),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val txRef = userDoc(uid).collection("transactions").document()
            batch.set(
                txRef,
                mapOf(
                    "userId" to uid,
                    "type" to "TRANSFER",
                    "title" to "Balance Transfer ৳$amount",
                    "subtitle" to "Sent to $cleanPhone",
                    "amount" to amount.toDouble(),
                    "pointsDelta" to 0L,
                    "targetPhone" to cleanPhone,
                    "dataMbDelta" to 0.0,
                    "minutesDelta" to 0.0,
                    "smsDelta" to 0L,
                    "validityDays" to 0L,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            val notifRef = userDoc(uid).collection("notifications").document()
            batch.set(
                notifRef,
                mapOf(
                    "userId" to uid,
                    "title" to "Balance Transferred",
                    "body" to "৳$amount transferred to $cleanPhone successfully.",
                    "category" to "SECURITY",
                    "seen" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun purchaseOffer(
        account: UserAccount,
        offer: OfferItem
    ): Result<Unit> {
        val uid = account.userId
        val path = "users/$uid"
        return try {
            requireUserId(uid)
            val isPointsOffer = offer.category == OfferCategory.FREE
            if (isPointsOffer) {
                check(account.telePoints >= offer.pointsCost) { "Not enough TelePoints to redeem this offer." }
            } else {
                check(account.balance >= offer.priceBdt) { "Insufficient balance. Recharge first to activate." }
            }

            val newBalance = if (isPointsOffer) account.balance else roundCurrency(account.balance - offer.priceBdt)
            val newPoints = if (isPointsOffer) {
                account.telePoints - offer.pointsCost
            } else {
                account.telePoints + offer.bonusPoints
            }
            val packSummary = buildPackSummary(offer.dataLabel, offer.minutes, offer.sms)

            val batch = db.batch()
            batch.update(
                userDoc(uid),
                mapOf(
                    "balance" to newBalance,
                    "dataMb" to roundCurrency(account.dataMb + offer.dataMb),
                    "minutes" to roundCurrency(account.minutes + offer.minutes),
                    "smsCount" to account.smsCount + offer.sms,
                    "telePoints" to newPoints,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val packRef = userDoc(uid).collection("activePacks").document()
            batch.set(
                packRef,
                mapOf(
                    "userId" to uid,
                    "name" to packSummary.take(120),
                    "category" to when (offer.category) {
                        OfferCategory.INTERNET -> "Internet"
                        OfferCategory.MINUTES -> "Minutes"
                        OfferCategory.SMS -> "SMS"
                        OfferCategory.BUNDLE -> "Bundle"
                        OfferCategory.FREE -> "Free"
                        OfferCategory.ALL -> "Bundle"
                    },
                    "dataMb" to offer.dataMb,
                    "minutes" to offer.minutes.toDouble(),
                    "smsCount" to offer.sms.toLong(),
                    "validityLabel" to offer.validityLabel.take(40),
                    "price" to offer.priceBdt.toDouble(),
                    "activatedAt" to FieldValue.serverTimestamp()
                )
            )
            val txRef = userDoc(uid).collection("transactions").document()
            batch.set(
                txRef,
                mapOf(
                    "userId" to uid,
                    "type" to if (isPointsOffer) "POINTS_REDEEM" else "OFFER",
                    "title" to packSummary.take(120),
                    "subtitle" to if (isPointsOffer) "Redeemed ${offer.pointsCost} Pts • ${offer.validityLabel}" else "${offer.validityLabel} • +${offer.bonusPoints} Pts",
                    "amount" to offer.priceBdt.toDouble(),
                    "pointsDelta" to if (isPointsOffer) -offer.pointsCost.toLong() else offer.bonusPoints.toLong(),
                    "targetPhone" to account.phoneNumber,
                    "dataMbDelta" to offer.dataMb,
                    "minutesDelta" to offer.minutes.toDouble(),
                    "smsDelta" to offer.sms.toLong(),
                    "validityDays" to offer.validityDays.toLong(),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            val notifRef = userDoc(uid).collection("notifications").document()
            batch.set(
                notifRef,
                mapOf(
                    "userId" to uid,
                    "title" to if (isPointsOffer) "Reward Redeemed" else "Pack Activated",
                    "body" to "$packSummary (${offer.validityLabel}) is now active on your account.",
                    "category" to "OFFER",
                    "seen" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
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
    ): Result<Unit> {
        val uid = account.userId
        val path = "users/$uid"
        return try {
            requireUserId(uid)
            require(price > 0.0) { "Select at least one data, minute, or SMS option." }
            check(account.balance >= price) { "Insufficient balance. Recharge first to activate." }
            val earnedPoints = max(1L, (price / 5.0).roundToInt().toLong())
            val summary = "Teleplan: " + buildPackSummary(dataLabel, minutes, sms)
            val validityLabel = "$validityDays DAY"

            val batch = db.batch()
            batch.update(
                userDoc(uid),
                mapOf(
                    "balance" to roundCurrency(account.balance - price),
                    "dataMb" to roundCurrency(account.dataMb + dataMb),
                    "minutes" to roundCurrency(account.minutes + minutes),
                    "smsCount" to account.smsCount + sms,
                    "telePoints" to account.telePoints + earnedPoints,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val packRef = userDoc(uid).collection("activePacks").document()
            batch.set(
                packRef,
                mapOf(
                    "userId" to uid,
                    "name" to summary.take(120),
                    "category" to "Teleplan",
                    "dataMb" to dataMb,
                    "minutes" to minutes.toDouble(),
                    "smsCount" to sms.toLong(),
                    "validityLabel" to validityLabel,
                    "price" to price,
                    "activatedAt" to FieldValue.serverTimestamp()
                )
            )
            val txRef = userDoc(uid).collection("transactions").document()
            batch.set(
                txRef,
                mapOf(
                    "userId" to uid,
                    "type" to "TELEPLAN",
                    "title" to summary.take(120),
                    "subtitle" to "Custom Plan • $validityLabel • +$earnedPoints Pts",
                    "amount" to price,
                    "pointsDelta" to earnedPoints,
                    "targetPhone" to account.phoneNumber,
                    "dataMbDelta" to dataMb,
                    "minutesDelta" to minutes.toDouble(),
                    "smsDelta" to sms.toLong(),
                    "validityDays" to validityDays.toLong(),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            val notifRef = userDoc(uid).collection("notifications").document()
            batch.set(
                notifRef,
                mapOf(
                    "userId" to uid,
                    "title" to "Teleplan Activated",
                    "body" to "Your custom $validityLabel plan is active ($summary).",
                    "category" to "OFFER",
                    "seen" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun markNotificationSeen(userId: String, notificationId: String): Result<Unit> {
        val path = "users/$userId/notifications/$notificationId"
        return try {
            val uid = requireUserId(userId)
            userDoc(uid).collection("notifications").document(notificationId)
                .update(mapOf("seen" to true))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteNotification(userId: String, notificationId: String): Result<Unit> {
        val path = "users/$userId/notifications/$notificationId"
        return try {
            val uid = requireUserId(userId)
            userDoc(uid).collection("notifications").document(notificationId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteTransaction(userId: String, transactionId: String): Result<Unit> {
        val path = "users/$userId/transactions/$transactionId"
        return try {
            val uid = requireUserId(userId)
            userDoc(uid).collection("transactions").document(transactionId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    private fun buildPackSummary(dataLabel: String, minutes: Int, sms: Int): String {
        val parts = mutableListOf<String>()
        if (dataLabel != "0 GB" && dataLabel != "0 MB") parts.add(dataLabel)
        if (minutes > 0) parts.add("$minutes Min")
        if (sms > 0) parts.add("$sms SMS")
        return if (parts.isEmpty()) "Custom Pack" else parts.joinToString(" + ")
    }

    private fun roundCurrency(value: Double): Double = (value * 100.0).roundToInt() / 100.0
}
