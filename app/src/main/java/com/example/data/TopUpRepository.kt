package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class TopUpRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Please sign in with Google first.")
    }

    private fun requireAdminUser(): FirebaseUser {
        val user = auth.currentUser ?: throw IllegalStateException("Not signed in.")
        val email = user.email ?: ""
        require(email.equals(ADMIN_BOOTSTRAP_EMAIL, ignoreCase = true)) {
            "Admin permission required ($ADMIN_BOOTSTRAP_EMAIL)."
        }
        return user
    }

    fun observeStoreSettings(): Flow<StoreSettings> = flow {
        val uid = requireUserId()
        val path = "app_config/store_settings"
        emitAll(
            db.collection("app_config").document("store_settings")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(
                        StoreSettings::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ) ?: StoreSettings()
                }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(root, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeActiveCategories(): Flow<List<StoreCategory>> = flow {
        val uid = requireUserId()
        val path = "categories"
        emitAll(
            db.collection("categories")
                .whereEqualTo("active", true)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        StoreCategory::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.sortOrder }
                }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(root, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeActivePackages(): Flow<List<TopUpPackage>> = flow {
        val uid = requireUserId()
        val path = "packages"
        emitAll(
            db.collection("packages")
                .whereEqualTo("active", true)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        TopUpPackage::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedWith(compareBy<TopUpPackage> { it.sortOrder }.thenBy { it.priceBdt })
                }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(root, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeActiveNotices(): Flow<List<StoreNotice>> = flow {
        val uid = requireUserId()
        val path = "notices"
        emitAll(
            db.collection("notices")
                .whereEqualTo("active", true)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        StoreNotice::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.sortOrder }
                }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(root, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(root, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureUserProfile(user: FirebaseUser): Result<Unit> {
        val path = "users/${user.uid}"
        return try {
            val uid = requireUserId()
            check(uid == user.uid) { "Signed-in user mismatch" }
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val safeName = (user.displayName?.takeIf { it.isNotBlank() }
                    ?: user.email?.substringBefore("@")
                    ?: "Player").take(80)
                val safeEmail = (user.email ?: "").take(150)
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "photoUrl" to user.photoUrl?.toString()?.take(500),
                    "walletBalanceBdt" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateDefaultPlayerUid(playerUid: String): Result<Unit> {
        val cleanUid = playerUid.trim()
        val path = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            require(cleanUid.matches(Regex("^[0-9]{6,16}$"))) {
                "Enter a valid 6–16 digit Free Fire Player UID."
            }
            db.collection("users").document(uid)
                .update(
                    mapOf(
                        "defaultPlayerUid" to cleanUid,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeMyOrders(userId: String): Flow<List<TopUpOrder>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "orders"
        emitAll(
            db.collection("orders")
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        TopUpOrder::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(root, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun placeOrder(
        pkg: TopUpPackage,
        playerUid: String,
        paymentMethod: PaymentMethod,
        senderNumber: String,
        transactionId: String,
        userName: String,
        userEmail: String
    ): Result<String> {
        var docPath = "orders"
        return try {
            val uid = requireUserId()
            val cleanPlayerUid = playerUid.trim()
            val cleanSender = senderNumber.trim()
            val cleanTrx = transactionId.trim().uppercase()

            require(pkg.id.isNotBlank()) { "Selected package is invalid." }
            require(cleanPlayerUid.matches(Regex("^[0-9]{6,16}$"))) {
                "Free Fire UID must be 6 to 16 digits."
            }
            require(cleanSender.length in 6..20) {
                "Enter a valid sender number (6–20 characters)."
            }
            require(cleanTrx.length in 4..40) {
                "Transaction ID must be 4 to 40 characters."
            }

            val docRef = db.collection("orders").document()
            docPath = docRef.path

            val payload = mapOf(
                "userId" to uid,
                "userName" to userName.ifBlank { "Customer" }.take(80),
                "userEmail" to userEmail.take(150),
                "packageId" to pkg.id,
                "packageTitle" to pkg.title.take(80),
                "priceBdt" to pkg.priceBdt,
                "playerUid" to cleanPlayerUid,
                "paymentMethod" to paymentMethod.name,
                "senderNumber" to cleanSender,
                "transactionId" to cleanTrx,
                "status" to OrderStatus.PENDING.name,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun cancelPendingOrder(orderId: String): Result<Unit> {
        val docPath = "orders/$orderId"
        return try {
            requireUserId()
            require(orderId.isNotBlank()) { "Order ID missing." }
            db.collection("orders").document(orderId)
                .update(
                    mapOf(
                        "status" to OrderStatus.CANCELLED.name,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    fun observeMyTickets(userId: String): Flow<List<SupportTicket>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "support_tickets"
        emitAll(
            db.collection("support_tickets")
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        SupportTicket::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(root, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun createSupportTicket(
        subject: String,
        message: String,
        orderId: String?,
        userName: String
    ): Result<Unit> {
        var docPath = "support_tickets"
        return try {
            val uid = requireUserId()
            val cleanSubject = subject.trim()
            val cleanMessage = message.trim()
            val cleanOrderId = orderId?.trim()?.takeIf { it.isNotEmpty() }

            require(cleanSubject.length in 2..120) {
                "Subject must be between 2 and 120 characters."
            }
            require(cleanMessage.length in 4..1000) {
                "Message must be between 4 and 1000 characters."
            }

            val docRef = db.collection("support_tickets").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "userName" to userName.ifBlank { "Customer" }.take(80),
                "subject" to cleanSubject,
                "message" to cleanMessage,
                "orderId" to cleanOrderId?.take(128),
                "status" to TicketStatus.OPEN.name,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    // ==================== ADMIN STREAMS ====================

    fun observeAllCategoriesAdmin(): Flow<List<StoreCategory>> = flow {
        val uid = requireAdminUser().uid
        val path = "categories"
        emitAll(
            db.collection("categories")
                .snapshots()
                .map { snap ->
                    snap.toObjects(StoreCategory::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.sortOrder }
                }
                .catch { error ->
                    if (auth.currentUser?.uid == uid) handleFirestoreError(unwrapFirestoreError(error), OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeAllPackagesAdmin(): Flow<List<TopUpPackage>> = flow {
        val uid = requireAdminUser().uid
        val path = "packages"
        emitAll(
            db.collection("packages")
                .snapshots()
                .map { snap ->
                    snap.toObjects(TopUpPackage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareBy<TopUpPackage> { it.sortOrder }.thenBy { it.priceBdt })
                }
                .catch { error ->
                    if (auth.currentUser?.uid == uid) handleFirestoreError(unwrapFirestoreError(error), OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeAllOrdersAdmin(): Flow<List<TopUpOrder>> = flow {
        val uid = requireAdminUser().uid
        val path = "orders"
        emitAll(
            db.collection("orders")
                .snapshots()
                .map { snap ->
                    snap.toObjects(TopUpOrder::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    if (auth.currentUser?.uid == uid) handleFirestoreError(unwrapFirestoreError(error), OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeAllUsersAdmin(): Flow<List<UserProfile>> = flow {
        val uid = requireAdminUser().uid
        val path = "users"
        emitAll(
            db.collection("users")
                .snapshots()
                .map { snap ->
                    snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    if (auth.currentUser?.uid == uid) handleFirestoreError(unwrapFirestoreError(error), OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeAllTicketsAdmin(): Flow<List<SupportTicket>> = flow {
        val uid = requireAdminUser().uid
        val path = "support_tickets"
        emitAll(
            db.collection("support_tickets")
                .snapshots()
                .map { snap ->
                    snap.toObjects(SupportTicket::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    if (auth.currentUser?.uid == uid) handleFirestoreError(unwrapFirestoreError(error), OperationType.LIST, path)
                    throw error
                }
        )
    }

    // ==================== ADMIN MUTATIONS ====================

    suspend fun saveStoreSettingsAdmin(settings: StoreSettings): Result<Unit> {
        val path = "app_config/store_settings"
        return try {
            requireAdminUser()
            val payload = mapOf(
                "bkashNumber" to settings.bkashNumber.trim().take(24),
                "bkashEnabled" to settings.bkashEnabled,
                "rocketNumber" to settings.rocketNumber.trim().take(24),
                "rocketEnabled" to settings.rocketEnabled,
                "nagadNumber" to settings.nagadNumber.trim().take(24),
                "nagadEnabled" to settings.nagadEnabled,
                "supportWhatsapp" to settings.supportWhatsapp.trim().take(30),
                "supportEmail" to settings.supportEmail.trim().take(150),
                "storeNotice" to settings.storeNotice.trim().take(400),
                "maintenanceMode" to settings.maintenanceMode,
                "storeName" to settings.storeName.trim().ifBlank { "AHSAN TOPUP BD" }.take(60),
                "taglineBn" to settings.taglineBn.trim().ifBlank { "কম দামে ভালো সার্ভিস" }.take(80),
                "logoUrl" to (settings.logoUrl?.trim()?.take(1000) ?: ""),
                "heroBannerUrl" to (settings.heroBannerUrl?.trim()?.take(1000) ?: ""),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("app_config").document("store_settings").set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertCategoryAdmin(
        existingId: String?,
        title: String,
        bannerLabel: String,
        subtitleTag: String,
        deliveryBadge: String,
        serverType: String,
        imageUrl: String?,
        active: Boolean,
        sortOrder: Long,
        existingCreatedAt: Timestamp?
    ): Result<Unit> {
        val cleanTitle = title.trim()
        val cleanBanner = bannerLabel.trim().ifBlank { cleanTitle }.take(40)
        val cleanTag = subtitleTag.trim().ifBlank { "FREE-FIRE" }.take(40)
        val cleanBadge = deliveryBadge.trim().ifBlank { "১০ সেকেন্ডে ডেলিভারি" }.take(40)
        val safeServer = if (serverType in listOf("BANGLADESH", "INDONESIA", "GLOBAL")) serverType else "BANGLADESH"
        val docId = existingId?.takeIf { it.isNotBlank() }
            ?: "cat_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        val path = "categories/$docId"

        return try {
            requireAdminUser()
            require(cleanTitle.length in 2..80) { "Category title must be 2–80 characters." }
            val payload = mutableMapOf<String, Any>(
                "title" to cleanTitle,
                "bannerLabel" to cleanBanner,
                "subtitleTag" to cleanTag,
                "deliveryBadge" to cleanBadge,
                "serverType" to safeServer,
                "imageUrl" to (imageUrl?.trim()?.take(1000) ?: ""),
                "active" to active,
                "sortOrder" to sortOrder.coerceIn(0L, 10000L),
                "createdAt" to (existingCreatedAt ?: FieldValue.serverTimestamp()),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("categories").document(docId).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCategoryAdmin(categoryId: String): Result<Unit> {
        val path = "categories/$categoryId"
        return try {
            requireAdminUser()
            db.collection("categories").document(categoryId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertPackageAdmin(
        existingId: String?,
        title: String,
        categoryId: String,
        diamondsCount: Long,
        bonusLabel: String?,
        priceBdt: Long,
        active: Boolean,
        sortOrder: Long,
        description: String,
        existingCreatedAt: Timestamp?
    ): Result<Unit> {
        val cleanTitle = title.trim()
        val cleanCat = categoryId.trim()
        val docId = existingId?.takeIf { it.isNotBlank() }
            ?: "pkg_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        val path = "packages/$docId"

        return try {
            requireAdminUser()
            require(cleanTitle.length in 2..80) { "Package title must be 2–80 characters." }
            require(cleanCat.matches(Regex("^[a-zA-Z0-9_\\-]{2,64}$"))) { "Invalid category ID." }
            require(priceBdt in 1L..500000L) { "Price must be between 1 and 500000 TK." }
            val payload = mutableMapOf<String, Any>(
                "title" to cleanTitle,
                "category" to cleanCat,
                "diamondsCount" to diamondsCount.coerceIn(0L, 1000000L),
                "priceBdt" to priceBdt,
                "active" to active,
                "sortOrder" to sortOrder.coerceIn(0L, 10000L),
                "description" to description.trim().take(300),
                "createdAt" to (existingCreatedAt ?: FieldValue.serverTimestamp()),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val cleanBonus = bonusLabel?.trim()?.takeIf { it.isNotEmpty() }?.take(40)
            if (cleanBonus != null) payload["bonusLabel"] = cleanBonus
            db.collection("packages").document(docId).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deletePackageAdmin(packageId: String): Result<Unit> {
        val path = "packages/$packageId"
        return try {
            requireAdminUser()
            db.collection("packages").document(packageId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun updateOrderStatusAdmin(orderId: String, status: OrderStatus, adminNote: String?): Result<Unit> {
        val path = "orders/$orderId"
        return try {
            requireAdminUser()
            val updates = mutableMapOf<String, Any>(
                "status" to status.name,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val cleanNote = adminNote?.trim()?.takeIf { it.isNotEmpty() }?.take(300)
            if (cleanNote != null) updates["adminNote"] = cleanNote
            db.collection("orders").document(orderId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateUserWalletAdmin(userId: String, newBalanceBdt: Long): Result<Unit> {
        val path = "users/$userId"
        return try {
            requireAdminUser()
            require(newBalanceBdt in 0L..10000000L) { "Wallet balance out of bounds." }
            db.collection("users").document(userId).update(
                mapOf(
                    "walletBalanceBdt" to newBalanceBdt,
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

    suspend fun replyTicketAdmin(ticketId: String, status: TicketStatus, adminReply: String): Result<Unit> {
        val path = "support_tickets/$ticketId"
        return try {
            requireAdminUser()
            val updates = mutableMapOf<String, Any>(
                "status" to status.name,
                "adminReply" to adminReply.trim().take(1000),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("support_tickets").document(ticketId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun seedDefaultCatalogIfAdmin(): Result<Unit> {
        return try {
            requireAdminUser()
            val batch = db.batch()

            val settingsRef = db.collection("app_config").document("store_settings")
            batch.set(
                settingsRef,
                mapOf(
                    "bkashNumber" to "01719503009",
                    "bkashEnabled" to true,
                    "rocketNumber" to "01719503009",
                    "rocketEnabled" to true,
                    "nagadNumber" to "01719503009",
                    "nagadEnabled" to true,
                    "supportWhatsapp" to "+8801766154110",
                    "supportEmail" to ADMIN_BOOTSTRAP_EMAIL,
                    "storeNotice" to "এখানে ২৪ ঘন্টাই টপআপ চালু থাকে। ১০ সেকেন্ডে অটো ডেলিভারি সিস্টেম। যে কোনো সমস্যার মেসেঞ্জারে যোগাযোগ করুন",
                    "maintenanceMode" to false,
                    "storeName" to "AHSAN TOPUP BD",
                    "taglineBn" to "কম দামে ভালো সার্ভিস",
                    "logoUrl" to "",
                    "heroBannerUrl" to "",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            StarterCatalog.categories.forEach { cat ->
                val catMap = mapOf(
                    "title" to cat.title,
                    "bannerLabel" to cat.bannerLabel,
                    "subtitleTag" to cat.subtitleTag,
                    "deliveryBadge" to cat.deliveryBadge,
                    "serverType" to cat.serverType,
                    "imageUrl" to "",
                    "active" to true,
                    "sortOrder" to cat.sortOrder,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                batch.set(db.collection("categories").document(cat.id), catMap)
            }

            StarterCatalog.packages.forEach { pkg ->
                val pkgMap = mapOf(
                    "title" to pkg.title,
                    "category" to pkg.category,
                    "diamondsCount" to pkg.diamondsCount,
                    "bonusLabel" to pkg.bonusLabel,
                    "priceBdt" to pkg.priceBdt,
                    "active" to true,
                    "sortOrder" to pkg.sortOrder,
                    "description" to pkg.description,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                batch.set(db.collection("packages").document(pkg.id), pkgMap)
            }

            batch.set(
                db.collection("notices").document("notice_welcome"),
                mapOf(
                    "title" to "AHSAN TOPUP BD - ২৪ ঘন্টা সার্ভিস",
                    "message" to "এখানে ২৪ ঘন্টাই টপআপ চালু থাকে। ১০ সেকেন্ডে অটো ডেলিভারি সিস্টেম। যে কোনো সমস্যার মেসেঞ্জারে যোগাযোগ করুন",
                    "tag" to "OFFER",
                    "active" to true,
                    "sortOrder" to 1L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "app_config/store_settings")
            Result.failure(e)
        }
    }

    companion object {
        const val ADMIN_BOOTSTRAP_EMAIL = "admintopupbd.com@gmail.com"
    }
}
