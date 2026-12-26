package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdminMember
import com.example.data.ContactMessage
import com.example.data.EditingOrder
import com.example.data.EpdsRepository
import com.example.data.InquiryType
import com.example.data.MessageStatus
import com.example.data.OrderStatus
import com.example.data.PaymentStatus
import com.example.data.PriceTier
import com.example.data.ProPlanType
import com.example.data.ProSubscription
import com.example.data.ProSupportConfig
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.VideoType
import com.example.data.unwrapFirestoreError
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class EpdsAuthenticatedViewModel(
    private val repository: EpdsRepository,
    val currentUserId: String,
    val userDisplayName: String,
    val userEmail: String
) : ViewModel() {

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(currentUserId, userDisplayName, userEmail)
        }
    }

    val userProfile: StateFlow<UserProfile?> = repository.observeUserProfile(currentUserId)
        .catch { error ->
            error.unwrapFirestoreError()
            emit(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), null)

    val isAdmin: StateFlow<Boolean> = repository.observeIsAdmin(currentUserId)
        .catch { error ->
            error.unwrapFirestoreError()
            emit(repository.isBootstrapAdmin())
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(STOP_TIMEOUT),
            repository.isBootstrapAdmin()
        )

    val userOrders: StateFlow<UiState<List<EditingOrder>>> = repository.observeUserOrders(currentUserId)
        .map<List<EditingOrder>, UiState<List<EditingOrder>>> { UiState.Success(it) }
        .catch { error ->
            val root = error.unwrapFirestoreError()
            emit(UiState.Error(root.localizedMessage ?: "Unable to load your orders."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), UiState.Loading)

    val userProSubscription: StateFlow<ProSubscription?> = repository.observeUserProSubscription(currentUserId)
        .catch { error ->
            error.unwrapFirestoreError()
            emit(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), null)

    val userMessages: StateFlow<UiState<List<ContactMessage>>> = repository.observeUserMessages(currentUserId)
        .map<List<ContactMessage>, UiState<List<ContactMessage>>> { UiState.Success(it) }
        .catch { error ->
            val root = error.unwrapFirestoreError()
            emit(UiState.Error(root.localizedMessage ?: "Unable to load messages."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), UiState.Loading)

    val isActivePro: StateFlow<Boolean> = userProSubscription
        .map { it?.planStatus == "ACTIVE" }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), false)

    val proSupportConfig: StateFlow<ProSupportConfig?> = combine(isAdmin, isActivePro) { admin, pro ->
        admin || pro
    }.flatMapLatest { allowed ->
        if (allowed) {
            repository.observeProSupportConfig(currentUserId)
        } else {
            flowOf(null)
        }
    }.catch { error ->
        error.unwrapFirestoreError()
        emit(null)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), null)

    // Admin-only real-time streams (strictly gated so non-admins never run unfiltered list queries)
    val allOrders: StateFlow<UiState<List<EditingOrder>>> = isAdmin
        .flatMapLatest { admin ->
            if (admin) {
                repository.observeAllOrders(currentUserId)
                    .map<List<EditingOrder>, UiState<List<EditingOrder>>> { UiState.Success(it) }
            } else {
                flowOf(UiState.Success(emptyList()))
            }
        }
        .catch { error ->
            val root = error.unwrapFirestoreError()
            emit(UiState.Error(root.localizedMessage ?: "Unable to load team orders."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), UiState.Loading)

    val allProSubscriptions: StateFlow<UiState<List<ProSubscription>>> = isAdmin
        .flatMapLatest { admin ->
            if (admin) {
                repository.observeAllProSubscriptions(currentUserId)
                    .map<List<ProSubscription>, UiState<List<ProSubscription>>> { UiState.Success(it) }
            } else {
                flowOf(UiState.Success(emptyList()))
            }
        }
        .catch { error ->
            val root = error.unwrapFirestoreError()
            emit(UiState.Error(root.localizedMessage ?: "Unable to load Pro members."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), UiState.Loading)

    val allMessages: StateFlow<UiState<List<ContactMessage>>> = isAdmin
        .flatMapLatest { admin ->
            if (admin) {
                repository.observeAllMessages(currentUserId)
                    .map<List<ContactMessage>, UiState<List<ContactMessage>>> { UiState.Success(it) }
            } else {
                flowOf(UiState.Success(emptyList()))
            }
        }
        .catch { error ->
            val root = error.unwrapFirestoreError()
            emit(UiState.Error(root.localizedMessage ?: "Unable to load contact messages."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), UiState.Loading)

    val adminMembers: StateFlow<UiState<List<AdminMember>>> = isAdmin
        .flatMapLatest { admin ->
            if (admin) {
                repository.observeAdmins(currentUserId)
                    .map<List<AdminMember>, UiState<List<AdminMember>>> { UiState.Success(it) }
            } else {
                flowOf(UiState.Success(emptyList()))
            }
        }
        .catch { error ->
            val root = error.unwrapFirestoreError()
            emit(UiState.Error(root.localizedMessage ?: "Unable to load admin roster."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), UiState.Loading)

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun showFeedback(message: String) {
        _feedbackMessage.value = message
    }

    fun submitOrder(
        videoType: VideoType,
        priceTier: PriceTier,
        videoLink: String,
        details: String,
        paymentRef: String,
        onSuccess: () -> Unit
    ) {
        if (_isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.submitOrder(videoType, priceTier, videoLink, details, paymentRef)
            _isBusy.value = false
            result.onSuccess {
                _feedbackMessage.value = if (priceTier == PriceTier.FIRST_FREE) {
                    "Order placed! Your FREE 1st Video is in our queue."
                } else {
                    "Order placed with Google Pay! Track progress in Order History."
                }
                onSuccess()
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Could not submit order."
            }
        }
    }

    fun cancelOrder(orderId: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.cancelOrder(orderId)
            _isBusy.value = false
            result.onSuccess {
                _feedbackMessage.value = "Order cancelled."
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Could not cancel order."
            }
        }
    }

    fun updateOrderByAdmin(
        orderId: String,
        status: OrderStatus,
        paymentStatus: PaymentStatus,
        deliveryTime: String,
        teamRemarks: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.updateOrderByAdmin(orderId, status, paymentStatus, deliveryTime, teamRemarks)
            _isBusy.value = false
            result.onSuccess {
                _feedbackMessage.value = "Order updated — synced to client Order History."
                onSuccess()
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Failed to update order."
            }
        }
    }

    fun activateProPlan(
        planType: ProPlanType,
        paymentRef: String,
        onSuccess: () -> Unit
    ) {
        if (_isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.activateProPlan(planType, paymentRef)
            _isBusy.value = false
            result.onSuccess {
                _feedbackMessage.value = "Welcome to EPD'S OFFICIAL Pro (${planType.title})! Priority support unlocked."
                onSuccess()
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Failed to activate Pro Plan."
            }
        }
    }

    fun updateProStatusByAdmin(targetUid: String, status: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.updateProStatusByAdmin(targetUid, status)
            _isBusy.value = false
            result.onSuccess {
                _feedbackMessage.value = "Pro membership updated to $status."
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Failed to update Pro membership."
            }
        }
    }

    fun submitContactMessage(
        subject: String,
        message: String,
        inquiryType: InquiryType,
        onSuccess: () -> Unit
    ) {
        if (_isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.submitContactMessage(subject, message, inquiryType)
            _isBusy.value = false
            result.onSuccess {
                _feedbackMessage.value = "Message sent! Our team will reply in your Dashboard."
                onSuccess()
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Could not send message."
            }
        }
    }

    fun updateMessageByAdmin(
        messageId: String,
        status: MessageStatus,
        adminNote: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.updateMessageByAdmin(messageId, status, adminNote)
            _isBusy.value = false
            result.onSuccess {
                _feedbackMessage.value = "Inquiry reply saved."
                onSuccess()
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Could not save reply."
            }
        }
    }

    fun saveProSupportConfig(urgentEmail: String, slaNote: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.saveProSupportConfig(urgentEmail, slaNote)
            _isBusy.value = false
            result.onSuccess {
                _feedbackMessage.value = "Pro urgent support email updated."
                onSuccess()
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Could not save support email."
            }
        }
    }

    fun addAdminMember(targetUid: String, label: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.addAdminMember(targetUid, label)
            _isBusy.value = false
            result.onSuccess {
                _feedbackMessage.value = "Team member granted Admin Panel access."
                onSuccess()
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Could not add admin."
            }
        }
    }

    fun removeAdminMember(targetUid: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.removeAdminMember(targetUid)
            _isBusy.value = false
            result.onSuccess {
                _feedbackMessage.value = "Admin access revoked."
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Could not remove admin."
            }
        }
    }

    companion object {
        private const val STOP_TIMEOUT = 5000L
    }
}
