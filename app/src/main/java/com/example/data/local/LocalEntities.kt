package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.data.ActivePack
import com.example.data.TelecomTransaction
import com.example.data.UserAccount
import com.example.data.UserNotification
import com.google.firebase.Timestamp
import java.util.Date

@Entity(
    tableName = "user_accounts",
    indices = [Index(value = ["phoneNumber"], unique = true)]
)
data class UserAccountEntity(
    @PrimaryKey val userId: String,
    val phoneNumber: String,
    val passwordHash: String,
    val displayName: String,
    val email: String,
    val gender: String,
    val birthday: String,
    val address: String,
    val balance: Double,
    val dataMb: Double,
    val minutes: Double,
    val smsCount: Long,
    val telePoints: Long,
    val languageCode: String,
    val referralCode: String,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
) {
    fun toModel(): UserAccount = UserAccount(
        id = userId,
        userId = userId,
        displayName = displayName,
        phoneNumber = phoneNumber,
        email = email,
        gender = gender,
        birthday = birthday,
        address = address,
        balance = balance,
        dataMb = dataMb,
        minutes = minutes,
        smsCount = smsCount,
        telePoints = telePoints,
        languageCode = languageCode,
        referralCode = referralCode,
        createdAt = Timestamp(Date(createdAtMillis)),
        updatedAt = Timestamp(Date(updatedAtMillis))
    )
}

@Entity(
    tableName = "transactions",
    indices = [Index(value = ["userId", "createdAtMillis"])]
)
data class TransactionEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val type: String,
    val title: String,
    val subtitle: String,
    val amount: Double,
    val pointsDelta: Long,
    val targetPhone: String,
    val dataMbDelta: Double,
    val minutesDelta: Double,
    val smsDelta: Long,
    val validityDays: Long,
    val createdAtMillis: Long
) {
    fun toModel(): TelecomTransaction = TelecomTransaction(
        id = id,
        userId = userId,
        type = type,
        title = title,
        subtitle = subtitle,
        amount = amount,
        pointsDelta = pointsDelta,
        targetPhone = targetPhone,
        dataMbDelta = dataMbDelta,
        minutesDelta = minutesDelta,
        smsDelta = smsDelta,
        validityDays = validityDays,
        createdAt = Timestamp(Date(createdAtMillis))
    )
}

@Entity(
    tableName = "active_packs",
    indices = [Index(value = ["userId", "activatedAtMillis"])]
)
data class ActivePackEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val name: String,
    val category: String,
    val dataMb: Double,
    val minutes: Double,
    val smsCount: Long,
    val validityLabel: String,
    val price: Double,
    val activatedAtMillis: Long
) {
    fun toModel(): ActivePack = ActivePack(
        id = id,
        userId = userId,
        name = name,
        category = category,
        dataMb = dataMb,
        minutes = minutes,
        smsCount = smsCount,
        validityLabel = validityLabel,
        price = price,
        activatedAt = Timestamp(Date(activatedAtMillis))
    )
}

@Entity(
    tableName = "notifications",
    indices = [Index(value = ["userId", "createdAtMillis"])]
)
data class NotificationEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val title: String,
    val body: String,
    val category: String,
    val seen: Boolean,
    val createdAtMillis: Long
) {
    fun toModel(): UserNotification = UserNotification(
        id = id,
        userId = userId,
        title = title,
        body = body,
        category = category,
        seen = seen,
        createdAt = Timestamp(Date(createdAtMillis))
    )
}
