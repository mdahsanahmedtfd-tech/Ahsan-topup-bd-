package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.OrderStatus
import com.example.data.PaymentMethod
import com.example.data.StarterCatalog
import com.example.data.StoreCategory
import com.example.data.StoreNotice
import com.example.data.StoreSettings
import com.example.data.SupportTicket
import com.example.data.TicketStatus
import com.example.data.TopUpOrder
import com.example.data.TopUpPackage
import com.example.data.TopUpRepository
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.unwrapFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.auth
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

class TopUpViewModel(
    private val repository: TopUpRepository,
    val currentUserId: String?,
    val userName: String,
    val userEmail: String
) : ViewModel() {

    val isSignedIn: Boolean = !currentUserId.isNullOrBlank()

    val isOwnerAccount: Boolean =
        isSignedIn && userEmail.equals(TopUpRepository.ADMIN_BOOTSTRAP_EMAIL, ignoreCase = true)

    val categoriesState: StateFlow<UiState<List<StoreCategory>>> =
        if (!isSignedIn) {
            MutableStateFlow<UiState<List<StoreCategory>>>(UiState.Success(StarterCatalog.categories))
        } else {
            repository.observeActiveCategories()
                .map<List<StoreCategory>, UiState<List<StoreCategory>>> { list ->
                    UiState.Success(list)
                }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    Log.w(TAG, "Error observing categories", root)
                    emit(UiState.Error(root.localizedMessage ?: "Failed to load categories"))
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                    initialValue = UiState.Loading
                )
        }

    val packagesState: StateFlow<UiState<List<TopUpPackage>>> =
        if (!isSignedIn) {
            MutableStateFlow<UiState<List<TopUpPackage>>>(UiState.Success(StarterCatalog.packages))
        } else {
            repository.observeActivePackages()
                .map<List<TopUpPackage>, UiState<List<TopUpPackage>>> { list ->
                    UiState.Success(list)
                }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    Log.w(TAG, "Error observing packages", root)
                    emit(UiState.Error(root.localizedMessage ?: "Failed to load packages"))
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                    initialValue = UiState.Loading
                )
        }

    val noticesState: StateFlow<UiState<List<StoreNotice>>> =
        if (!isSignedIn) {
            MutableStateFlow<UiState<List<StoreNotice>>>(UiState.Success(emptyList()))
        } else {
            repository.observeActiveNotices()
                .map<List<StoreNotice>, UiState<List<StoreNotice>>> { UiState.Success(it) }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    Log.w(TAG, "Error observing notices", root)
                    emit(UiState.Error(root.localizedMessage ?: "Failed to load notices"))
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                    initialValue = UiState.Loading
                )
        }

    val settingsState: StateFlow<UiState<StoreSettings>> =
        if (!isSignedIn) {
            MutableStateFlow<UiState<StoreSettings>>(UiState.Success(StoreSettings()))
        } else {
            repository.observeStoreSettings()
                .map<StoreSettings, UiState<StoreSettings>> { UiState.Success(it) }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    Log.w(TAG, "Error observing settings", root)
                    emit(UiState.Error(root.localizedMessage ?: "Failed to load payment settings"))
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                    initialValue = UiState.Loading
                )
        }

    val profileState: StateFlow<UiState<UserProfile?>> =
        if (currentUserId == null) {
            MutableStateFlow<UiState<UserProfile?>>(UiState.Success(null))
        } else {
            repository.observeUserProfile(currentUserId)
                .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    Log.w(TAG, "Error observing profile", root)
                    emit(UiState.Error(root.localizedMessage ?: "Failed to load profile"))
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                    initialValue = UiState.Loading
                )
        }

    val ordersState: StateFlow<UiState<List<TopUpOrder>>> =
        if (currentUserId == null) {
            MutableStateFlow<UiState<List<TopUpOrder>>>(UiState.Success(emptyList()))
        } else {
            repository.observeMyOrders(currentUserId)
                .map<List<TopUpOrder>, UiState<List<TopUpOrder>>> { UiState.Success(it) }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    Log.w(TAG, "Error observing orders", root)
                    emit(UiState.Error(root.localizedMessage ?: "Failed to load orders"))
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                    initialValue = UiState.Loading
                )
        }

    val ticketsState: StateFlow<UiState<List<SupportTicket>>> =
        if (currentUserId == null) {
            MutableStateFlow<UiState<List<SupportTicket>>>(UiState.Success(emptyList()))
        } else {
            repository.observeMyTickets(currentUserId)
                .map<List<SupportTicket>, UiState<List<SupportTicket>>> { UiState.Success(it) }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    Log.w(TAG, "Error observing support tickets", root)
                    emit(UiState.Error(root.localizedMessage ?: "Failed to load support tickets"))
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                    initialValue = UiState.Loading
                )
        }

    // ==================== ADMIN STREAMS ====================

    val adminCategoriesState: StateFlow<UiState<List<StoreCategory>>> =
        if (!isOwnerAccount) {
            MutableStateFlow<UiState<List<StoreCategory>>>(UiState.Success(emptyList()))
        } else {
            repository.observeAllCategoriesAdmin()
                .map<List<StoreCategory>, UiState<List<StoreCategory>>> { UiState.Success(it) }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    Log.w(TAG, "Error observing admin categories", root)
                    emit(UiState.Error(root.localizedMessage ?: "Failed to load admin categories"))
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                    initialValue = UiState.Loading
                )
        }

    val adminPackagesState: StateFlow<UiState<List<TopUpPackage>>> =
        if (!isOwnerAccount) {
            MutableStateFlow<UiState<List<TopUpPackage>>>(UiState.Success(emptyList()))
        } else {
            repository.observeAllPackagesAdmin()
                .map<List<TopUpPackage>, UiState<List<TopUpPackage>>> { UiState.Success(it) }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    Log.w(TAG, "Error observing admin packages", root)
                    emit(UiState.Error(root.localizedMessage ?: "Failed to load admin packages"))
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                    initialValue = UiState.Loading
                )
        }

    val adminOrdersState: StateFlow<UiState<List<TopUpOrder>>> =
        if (!isOwnerAccount) {
            MutableStateFlow<UiState<List<TopUpOrder>>>(UiState.Success(emptyList()))
        } else {
            repository.observeAllOrdersAdmin()
                .map<List<TopUpOrder>, UiState<List<TopUpOrder>>> { UiState.Success(it) }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    Log.w(TAG, "Error observing admin orders", root)
                    emit(UiState.Error(root.localizedMessage ?: "Failed to load admin orders"))
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                    initialValue = UiState.Loading
                )
        }

    val adminUsersState: StateFlow<UiState<List<UserProfile>>> =
        if (!isOwnerAccount) {
            MutableStateFlow<UiState<List<UserProfile>>>(UiState.Success(emptyList()))
        } else {
            repository.observeAllUsersAdmin()
                .map<List<UserProfile>, UiState<List<UserProfile>>> { UiState.Success(it) }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    Log.w(TAG, "Error observing admin users", root)
                    emit(UiState.Error(root.localizedMessage ?: "Failed to load users"))
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                    initialValue = UiState.Loading
                )
        }

    val adminTicketsState: StateFlow<UiState<List<SupportTicket>>> =
        if (!isOwnerAccount) {
            MutableStateFlow<UiState<List<SupportTicket>>>(UiState.Success(emptyList()))
        } else {
            repository.observeAllTicketsAdmin()
                .map<List<SupportTicket>, UiState<List<SupportTicket>>> { UiState.Success(it) }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    Log.w(TAG, "Error observing admin tickets", root)
                    emit(UiState.Error(root.localizedMessage ?: "Failed to load tickets"))
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                    initialValue = UiState.Loading
                )
        }

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val events: SharedFlow<String> = _events.asSharedFlow()

    init {
        if (isSignedIn) {
            viewModelScope.launch {
                Firebase.auth.currentUser?.let { user ->
                    repository.ensureUserProfile(user)
                }
            }
        }
    }

    fun submitOrder(
        pkg: TopUpPackage,
        playerUid: String,
        paymentMethod: PaymentMethod,
        senderNumber: String,
        transactionId: String,
        onSuccess: () -> Unit
    ) {
        if (!isSignedIn) {
            _events.tryEmit("অর্ডার করতে অনুগ্রহ করে আগে Login করুন।")
            return
        }
        if (_isSubmitting.value) return
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.placeOrder(
                pkg = pkg,
                playerUid = playerUid,
                paymentMethod = paymentMethod,
                senderNumber = senderNumber,
                transactionId = transactionId,
                userName = userName,
                userEmail = userEmail
            )
            _isSubmitting.value = false
            result.onSuccess {
                repository.updateDefaultPlayerUid(playerUid)
                _events.tryEmit("অর্ডার সফলভাবে সাবমিট হয়েছে! অ্যাডমিন ভেরিফিকেশনের পর ডায়মন্ড পাঠানো হবে।")
                onSuccess()
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "অর্ডার সাবমিট করা যায়নি")
            }
        }
    }

    fun cancelOrder(orderId: String) {
        if (!isSignedIn) return
        viewModelScope.launch {
            repository.cancelPendingOrder(orderId)
                .onSuccess { _events.tryEmit("অর্ডার বাতিল করা হয়েছে।") }
                .onFailure { err -> _events.tryEmit(err.localizedMessage ?: "অর্ডার বাতিল করা যায়নি") }
        }
    }

    fun saveDefaultPlayerUid(playerUid: String) {
        if (!isSignedIn || _isSubmitting.value) return
        viewModelScope.launch {
            _isSubmitting.value = true
            repository.updateDefaultPlayerUid(playerUid)
                .onSuccess { _events.tryEmit("ডিফল্ট Player UID সেভ করা হয়েছে।") }
                .onFailure { err -> _events.tryEmit(err.localizedMessage ?: "সঠিক ৬–১৬ ডিজিটের UID দিন") }
            _isSubmitting.value = false
        }
    }

    fun submitSupportTicket(
        subject: String,
        message: String,
        orderId: String?,
        onSuccess: () -> Unit
    ) {
        if (!isSignedIn) {
            _events.tryEmit("অভিযোগ/সাপোর্ট টিকেট পাঠাতে আগে Login করুন।")
            return
        }
        if (_isSubmitting.value) return
        viewModelScope.launch {
            _isSubmitting.value = true
            repository.createSupportTicket(subject, message, orderId, userName)
                .onSuccess {
                    _events.tryEmit("আপনার অভিযোগ/টিকেট সফলভাবে পাঠানো হয়েছে।")
                    onSuccess()
                }
                .onFailure { err ->
                    _events.tryEmit(err.localizedMessage ?: "টিকেট পাঠানো যায়নি")
                }
            _isSubmitting.value = false
        }
    }

    fun publishStarterCatalog() {
        if (!isSignedIn || _isSubmitting.value || !isOwnerAccount) return
        viewModelScope.launch {
            _isSubmitting.value = true
            repository.seedDefaultCatalogIfAdmin()
                .onSuccess { _events.tryEmit("সকল ৬টি ক্যাটাগরির প্যাকেজ এবং 01719503009 পেমেন্ট সেটিংস পাবলিশ হয়েছে!") }
                .onFailure { err -> _events.tryEmit(err.localizedMessage ?: "পাবলিশ ব্যর্থ হয়েছে") }
            _isSubmitting.value = false
        }
    }

    // ==================== ADMIN MUTATIONS ====================

    fun saveStoreSettingsAdmin(settings: StoreSettings, onDone: () -> Unit = {}) {
        if (!isOwnerAccount || _isSubmitting.value) return
        viewModelScope.launch {
            _isSubmitting.value = true
            repository.saveStoreSettingsAdmin(settings)
                .onSuccess {
                    _events.tryEmit("স্টোর সেটিংস, লোগো ও ব্র্যান্ডিং আপডেট হয়েছে!")
                    onDone()
                }
                .onFailure { err ->
                    _events.tryEmit(err.localizedMessage ?: "সেটিংস সেভ করা যায়নি")
                }
            _isSubmitting.value = false
        }
    }

    fun upsertCategoryAdmin(
        existingId: String?,
        title: String,
        bannerLabel: String,
        subtitleTag: String,
        deliveryBadge: String,
        serverType: String,
        imageUrl: String?,
        active: Boolean,
        sortOrder: Long,
        existingCreatedAt: Timestamp?,
        onDone: () -> Unit = {}
    ) {
        if (!isOwnerAccount || _isSubmitting.value) return
        viewModelScope.launch {
            _isSubmitting.value = true
            repository.upsertCategoryAdmin(
                existingId = existingId,
                title = title,
                bannerLabel = bannerLabel,
                subtitleTag = subtitleTag,
                deliveryBadge = deliveryBadge,
                serverType = serverType,
                imageUrl = imageUrl,
                active = active,
                sortOrder = sortOrder,
                existingCreatedAt = existingCreatedAt
            ).onSuccess {
                _events.tryEmit("ক্যাটাগরি সেভ হয়েছে!")
                onDone()
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "ক্যাটাগরি সেভ করা যায়নি")
            }
            _isSubmitting.value = false
        }
    }

    fun deleteCategoryAdmin(categoryId: String) {
        if (!isOwnerAccount || _isSubmitting.value) return
        viewModelScope.launch {
            _isSubmitting.value = true
            repository.deleteCategoryAdmin(categoryId)
                .onSuccess { _events.tryEmit("ক্যাটাগরি মুছে ফেলা হয়েছে।") }
                .onFailure { err -> _events.tryEmit(err.localizedMessage ?: "ক্যাটাগরি ডিলিট করা যায়নি") }
            _isSubmitting.value = false
        }
    }

    fun upsertPackageAdmin(
        existingId: String?,
        title: String,
        categoryId: String,
        diamondsCount: Long,
        bonusLabel: String?,
        priceBdt: Long,
        active: Boolean,
        sortOrder: Long,
        description: String,
        existingCreatedAt: Timestamp?,
        onDone: () -> Unit = {}
    ) {
        if (!isOwnerAccount || _isSubmitting.value) return
        viewModelScope.launch {
            _isSubmitting.value = true
            repository.upsertPackageAdmin(
                existingId = existingId,
                title = title,
                categoryId = categoryId,
                diamondsCount = diamondsCount,
                bonusLabel = bonusLabel,
                priceBdt = priceBdt,
                active = active,
                sortOrder = sortOrder,
                description = description,
                existingCreatedAt = existingCreatedAt
            ).onSuccess {
                _events.tryEmit("প্যাকেজ সেভ হয়েছে!")
                onDone()
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "প্যাকেজ সেভ করা যায়নি")
            }
            _isSubmitting.value = false
        }
    }

    fun deletePackageAdmin(packageId: String) {
        if (!isOwnerAccount || _isSubmitting.value) return
        viewModelScope.launch {
            _isSubmitting.value = true
            repository.deletePackageAdmin(packageId)
                .onSuccess { _events.tryEmit("প্যাকেজ মুছে ফেলা হয়েছে।") }
                .onFailure { err -> _events.tryEmit(err.localizedMessage ?: "প্যাকেজ ডিলিট করা যায়নি") }
            _isSubmitting.value = false
        }
    }

    fun updateOrderStatusAdmin(orderId: String, status: OrderStatus, adminNote: String?, onDone: () -> Unit = {}) {
        if (!isOwnerAccount || _isSubmitting.value) return
        viewModelScope.launch {
            _isSubmitting.value = true
            repository.updateOrderStatusAdmin(orderId, status, adminNote)
                .onSuccess {
                    _events.tryEmit("অর্ডার স্ট্যাটাস আপডেট হয়েছে: ${status.label}")
                    onDone()
                }
                .onFailure { err ->
                    _events.tryEmit(err.localizedMessage ?: "অর্ডার আপডেট করা যায়নি")
                }
            _isSubmitting.value = false
        }
    }

    fun updateUserWalletAdmin(userId: String, newBalanceBdt: Long, onDone: () -> Unit = {}) {
        if (!isOwnerAccount || _isSubmitting.value) return
        viewModelScope.launch {
            _isSubmitting.value = true
            repository.updateUserWalletAdmin(userId, newBalanceBdt)
                .onSuccess {
                    _events.tryEmit("ইউজার ওয়ালেট ব্যালেন্স ৳$newBalanceBdt সেট করা হয়েছে!")
                    onDone()
                }
                .onFailure { err ->
                    _events.tryEmit(err.localizedMessage ?: "ওয়ালেট আপডেট করা যায়নি")
                }
            _isSubmitting.value = false
        }
    }

    fun replyTicketAdmin(ticketId: String, status: TicketStatus, adminReply: String, onDone: () -> Unit = {}) {
        if (!isOwnerAccount || _isSubmitting.value) return
        viewModelScope.launch {
            _isSubmitting.value = true
            repository.replyTicketAdmin(ticketId, status, adminReply)
                .onSuccess {
                    _events.tryEmit("টিকেট রিপ্লাই পাঠানো হয়েছে!")
                    onDone()
                }
                .onFailure { err ->
                    _events.tryEmit(err.localizedMessage ?: "টিকেট আপডেট করা যায়নি")
                }
            _isSubmitting.value = false
        }
    }

    private companion object {
        const val TAG = "TopUpVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
