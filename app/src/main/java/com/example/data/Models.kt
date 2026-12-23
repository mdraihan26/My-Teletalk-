package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class PendingLoginProfile(
    val phoneNumber: String = "",
    val displayName: String = "",
    val gender: String = "",
    val birthday: String = "",
    val address: String = "",
    val languageCode: String = "en"
)

@Keep
@IgnoreExtraProperties
data class UserAccount(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val phoneNumber: String = "",
    val email: String = "",
    val gender: String = "Male",
    val birthday: String = "",
    val address: String = "Dhaka, Bangladesh",
    val balance: Double = 0.0,
    val dataMb: Double = 0.0,
    val minutes: Double = 0.0,
    val smsCount: Long = 0L,
    val telePoints: Long = 0L,
    val languageCode: String = "en",
    val referralCode: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TelecomTransaction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val type: String = "RECHARGE",
    val title: String = "",
    val subtitle: String = "",
    val amount: Double = 0.0,
    val pointsDelta: Long = 0L,
    val targetPhone: String = "",
    val dataMbDelta: Double = 0.0,
    val minutesDelta: Double = 0.0,
    val smsDelta: Long = 0L,
    val validityDays: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ActivePack(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val category: String = "Internet",
    val dataMb: Double = 0.0,
    val minutes: Double = 0.0,
    val smsCount: Long = 0L,
    val validityLabel: String = "7 DAY",
    val price: Double = 0.0,
    @ServerTimestamp val activatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserNotification(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = "SYSTEM",
    val seen: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

enum class OfferCategory(val labelKey: String) {
    ALL("All"),
    INTERNET("Internet"),
    MINUTES("Minutes"),
    SMS("SMS"),
    BUNDLE("Bundle"),
    FREE("Free Offers")
}

data class OfferItem(
    val id: String,
    val category: OfferCategory,
    val dataLabel: String,
    val dataMb: Double,
    val minutes: Int,
    val sms: Int,
    val validityDays: Int,
    val validityLabel: String,
    val priceBdt: Int,
    val pointsCost: Int = 0,
    val bonusPoints: Int = 0,
    val isFeatured: Boolean = false
)

data class JobOrganization(
    val id: String,
    val name: String,
    val shortCode: String,
    val category: String,
    val openings: Int,
    val deadline: String,
    val roles: List<String>
)

data class ServiceLocation(
    val id: String,
    val name: String,
    val city: String,
    val address: String,
    val hours: String,
    val phone: String,
    val type: String
)

data class EmergencyServiceItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val hotline: String
)

data class WeatherForecastItem(
    val day: String,
    val condition: String,
    val tempRange: String,
    val rainChance: String
)

data class DigitalServiceItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val url: String
)
