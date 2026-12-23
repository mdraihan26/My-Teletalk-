package com.example.ui.navigation

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ActivePack
import com.example.data.OfferItem
import com.example.data.ParsedSimBalance
import com.example.data.SimBalanceHelper
import com.example.data.SimSyncStatus
import com.example.data.TelecomTransaction
import com.example.data.UiState
import com.example.data.UserAccount
import com.example.data.UserNotification
import com.example.data.local.LocalTeletalkRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TeletalkViewModel(
    private val repository: LocalTeletalkRepository,
    private val currentUserId: String
) : ViewModel() {

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    private val _simSyncStatus = MutableStateFlow<SimSyncStatus>(SimSyncStatus.Idle)
    val simSyncStatus: StateFlow<SimSyncStatus> = _simSyncStatus.asStateFlow()

    private var autoSyncAttemptedForSession = false

    val accountState: StateFlow<UiState<UserAccount?>> = repository.observeAccount(currentUserId)
        .map<UserAccount?, UiState<UserAccount?>> { UiState.Success(it) }
        .catch { error ->
            handleStreamError("observeAccount", error) { emit(UiState.Error(it)) }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading
        )

    val transactionsState: StateFlow<UiState<List<TelecomTransaction>>> = repository.observeTransactions(currentUserId)
        .map<List<TelecomTransaction>, UiState<List<TelecomTransaction>>> { UiState.Success(it) }
        .catch { error ->
            handleStreamError("observeTransactions", error) { emit(UiState.Error(it)) }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading
        )

    val activePacksState: StateFlow<UiState<List<ActivePack>>> = repository.observeActivePacks(currentUserId)
        .map<List<ActivePack>, UiState<List<ActivePack>>> { UiState.Success(it) }
        .catch { error ->
            handleStreamError("observeActivePacks", error) { emit(UiState.Error(it)) }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading
        )

    val notificationsState: StateFlow<UiState<List<UserNotification>>> = repository.observeNotifications(currentUserId)
        .map<List<UserNotification>, UiState<List<UserNotification>>> { UiState.Success(it) }
        .catch { error ->
            handleStreamError("observeNotifications", error) { emit(UiState.Error(it)) }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading
        )

    private suspend fun handleStreamError(
        name: String,
        error: Throwable,
        emitError: suspend (String) -> Unit
    ) {
        if (error is CancellationException) throw error
        Log.w(TAG, "Stream error in $name", error)
        emitError(error.message ?: "Unable to read local account data.")
    }

    fun toggleLanguage(currentCode: String) {
        val target = if (currentCode == "bn") "en" else "bn"
        viewModelScope.launch {
            repository.updateLanguage(currentUserId, target).onFailure {
                _toastMessage.tryEmit(it.localizedMessage ?: "Failed to update language")
            }
        }
    }

    fun updateProfile(
        displayName: String,
        phoneNumber: String,
        email: String,
        gender: String,
        birthday: String,
        address: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.updateProfile(
                currentUserId, displayName, phoneNumber, email, gender, birthday, address
            ).onSuccess {
                _toastMessage.tryEmit("Profile updated successfully")
                onSuccess()
            }.onFailure {
                _toastMessage.tryEmit(it.localizedMessage ?: "Failed to update profile")
            }
            _isBusy.value = false
        }
    }

    fun recharge(account: UserAccount, phone: String, amount: Int, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.performRecharge(account, phone, amount)
                .onSuccess {
                    _toastMessage.tryEmit("Recharged ৳$amount to $phone")
                    onSuccess()
                }
                .onFailure {
                    _toastMessage.tryEmit(it.localizedMessage ?: "Recharge failed")
                }
            _isBusy.value = false
        }
    }

    fun transferBalance(account: UserAccount, recipientPhone: String, amount: Int, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.performBalanceTransfer(account, recipientPhone, amount)
                .onSuccess {
                    _toastMessage.tryEmit("Transferred ৳$amount to $recipientPhone")
                    onSuccess()
                }
                .onFailure {
                    _toastMessage.tryEmit(it.localizedMessage ?: "Transfer failed")
                }
            _isBusy.value = false
        }
    }

    fun purchaseOffer(account: UserAccount, offer: OfferItem, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.purchaseOffer(account, offer)
                .onSuccess {
                    val label = if (offer.pointsCost > 0) "Reward redeemed!" else "Offer activated!"
                    _toastMessage.tryEmit(label)
                    onSuccess()
                }
                .onFailure {
                    _toastMessage.tryEmit(it.localizedMessage ?: "Could not activate offer")
                }
            _isBusy.value = false
        }
    }

    fun purchaseTeleplan(
        account: UserAccount,
        dataMb: Double,
        dataLabel: String,
        minutes: Int,
        sms: Int,
        validityDays: Int,
        price: Double,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.purchaseTeleplan(account, dataMb, dataLabel, minutes, sms, validityDays, price)
                .onSuccess {
                    _toastMessage.tryEmit("Teleplan activated for ৳$price")
                    onSuccess()
                }
                .onFailure {
                    _toastMessage.tryEmit(it.localizedMessage ?: "Could not activate Teleplan")
                }
            _isBusy.value = false
        }
    }

    fun markNotificationSeen(notificationId: String) {
        viewModelScope.launch {
            repository.markNotificationSeen(currentUserId, notificationId)
        }
    }

    fun deleteNotification(notificationId: String) {
        viewModelScope.launch {
            repository.deleteNotification(currentUserId, notificationId).onFailure {
                _toastMessage.tryEmit(it.localizedMessage ?: "Delete failed")
            }
        }
    }

    fun deleteTransaction(transactionId: String) {
        viewModelScope.launch {
            repository.deleteTransaction(currentUserId, transactionId).onFailure {
                _toastMessage.tryEmit(it.localizedMessage ?: "Delete failed")
            }
        }
    }

    fun autoSyncSimBalanceOnLogin(context: android.content.Context) {
        if (autoSyncAttemptedForSession) return
        autoSyncAttemptedForSession = true
        if (SimBalanceHelper.hasCallPhonePermission(context)) {
            syncLiveSimBalance(context, silentOnFailure = true)
        } else {
            _simSyncStatus.value = SimSyncStatus.NeedsPermission
        }
    }

    fun syncLiveSimBalance(context: android.content.Context, silentOnFailure: Boolean = false) {
        if (_simSyncStatus.value is SimSyncStatus.Syncing) return
        if (!SimBalanceHelper.hasCallPhonePermission(context)) {
            _simSyncStatus.value = SimSyncStatus.NeedsPermission
            return
        }
        _simSyncStatus.value = SimSyncStatus.Syncing
        SimBalanceHelper.fetchLiveSimBalance(context.applicationContext) { result ->
            result.onSuccess { responseText ->
                val parsed = SimBalanceHelper.parseTeletalkBalanceResponse(responseText)
                if (!parsed.hasAnyValue) {
                    val msg = "SIM replied, but balance format was unrecognized. Paste the SMS inside Sync Options."
                    _simSyncStatus.value = SimSyncStatus.Unavailable(msg)
                    if (!silentOnFailure) _toastMessage.tryEmit(msg)
                } else {
                    viewModelScope.launch {
                        repository.syncSimBalance(currentUserId, parsed).onSuccess {
                            val summary = buildString {
                                parsed.balanceTk?.let { append("৳$it") }
                                parsed.dataMb?.let {
                                    if (isNotEmpty()) append(" • ")
                                    append(if (it >= 1024.0) String.format("%.1f GB", it / 1024.0) else "${it.toInt()} MB")
                                }
                            }.ifBlank { "Updated" }
                            _simSyncStatus.value = SimSyncStatus.Synced("Live SIM synced ($summary)")
                            _toastMessage.tryEmit("Live SIM balance synced: $summary")
                        }.onFailure { err ->
                            val msg = err.localizedMessage ?: "Failed to save synced balance."
                            _simSyncStatus.value = SimSyncStatus.Unavailable(msg)
                            if (!silentOnFailure) _toastMessage.tryEmit(msg)
                        }
                    }
                }
            }.onFailure { error ->
                val msg = error.localizedMessage ?: "Unable to fetch *152# balance."
                _simSyncStatus.value = SimSyncStatus.Unavailable(msg)
                if (!silentOnFailure) _toastMessage.tryEmit(msg)
            }
        }
    }

    fun syncBalanceFromSmsText(rawText: String, onSuccess: () -> Unit) {
        val parsed = SimBalanceHelper.parseTeletalkBalanceResponse(rawText)
        if (!parsed.hasAnyValue) {
            _toastMessage.tryEmit("Could not find Tk, MB, Min, or SMS in that message.")
            return
        }
        viewModelScope.launch {
            repository.syncSimBalance(currentUserId, parsed).onSuccess {
                _simSyncStatus.value = SimSyncStatus.Synced("Updated from *152# SMS")
                _toastMessage.tryEmit("Phone balance updated from *152# SMS!")
                onSuccess()
            }.onFailure {
                _toastMessage.tryEmit(it.localizedMessage ?: "Update failed")
            }
        }
    }

    fun updateManualBalance(balanceTk: Double, onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.syncSimBalance(currentUserId, ParsedSimBalance(balanceTk = balanceTk)).onSuccess {
                _simSyncStatus.value = SimSyncStatus.Synced("Updated manually")
                _toastMessage.tryEmit("Balance updated to ৳$balanceTk")
                onSuccess()
            }.onFailure {
                _toastMessage.tryEmit(it.localizedMessage ?: "Update failed")
            }
        }
    }

    private companion object {
        const val TAG = "TeletalkVM"
        const val STOP_TIMEOUT_MS = 5000L
    }
}
