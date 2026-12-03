package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class PackageCategory(
    val title: String,
    val bannerLabelBn: String,
    val subtitleTag: String,
    val deliveryBadgeBn: String = "১০ সেকেন্ডে ডেলিভারি",
    val serverType: String = "BANGLADESH"
) {
    FF_BD_SERVER(
        title = "Free Fire (BD SERVER)",
        bannerLabelBn = "আইডি কোড টপআপ",
        subtitleTag = "FREE-FIRE",
        serverType = "BANGLADESH"
    ),
    FF_MEMBERSHIP(
        title = "Free Fire Membership",
        bannerLabelBn = "ডায়মন্ড মেম্বারশিপ",
        subtitleTag = "MEMBERSHIP",
        serverType = "BANGLADESH"
    ),
    FF_WEEKLY_LITE(
        title = "Weekly Lite Membership",
        bannerLabelBn = "উইকলি লাইট",
        subtitleTag = "WEEKLY-LITE",
        serverType = "BANGLADESH"
    ),
    LEVEL_UP_BD(
        title = "Free Fire Level Up Pass BD",
        bannerLabelBn = "লেভেল আপ পাস",
        subtitleTag = "LEVEL-UP-BD",
        serverType = "BANGLADESH"
    ),
    ID_SERVER_TOPUP(
        title = "Free Fire Indonesia",
        bannerLabelBn = "ইন্দোনেশিয়া টপআপ",
        subtitleTag = "INDONESIA-UID",
        serverType = "INDONESIA"
    ),
    ID_LEVEL_UP(
        title = "Level Up Pass Indonesia",
        bannerLabelBn = "ইন্দো লেভেল আপ",
        subtitleTag = "INDONESIA-PASS",
        serverType = "INDONESIA"
    );

    companion object {
        fun fromRaw(raw: String?): PackageCategory = when (raw) {
            FF_BD_SERVER.name, "DIAMONDS" -> FF_BD_SERVER
            FF_MEMBERSHIP.name, "MEMBERSHIP" -> FF_MEMBERSHIP
            FF_WEEKLY_LITE.name, "SPECIAL" -> FF_WEEKLY_LITE
            LEVEL_UP_BD.name, "LEVEL_UP" -> LEVEL_UP_BD
            ID_SERVER_TOPUP.name -> ID_SERVER_TOPUP
            ID_LEVEL_UP.name -> ID_LEVEL_UP
            else -> FF_BD_SERVER
        }
    }
}

@Keep
@IgnoreExtraProperties
data class StoreCategory(
    @DocumentId val id: String = "",
    val title: String = "",
    val bannerLabel: String = "",
    val subtitleTag: String = "FREE-FIRE",
    val deliveryBadge: String = "১০ সেকেন্ডে ডেলিভারি",
    val serverType: String = "BANGLADESH",
    val imageUrl: String? = null,
    val active: Boolean = true,
    val sortOrder: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val styleEnum: PackageCategory get() = PackageCategory.fromRaw(id)
    val isIndonesiaServer: Boolean get() = serverType.equals("INDONESIA", ignoreCase = true)
}

enum class OrderStatus(val label: String) {
    PENDING("PROCESSING"),
    PROCESSING("PROCESSING"),
    DELIVERED("COMPLETED"),
    REJECTED("REJECTED"),
    CANCELLED("CANCELLED");

    companion object {
        fun fromRaw(raw: String?): OrderStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

enum class PaymentMethod(val label: String, val shortHint: String) {
    BKASH("bKash", "Send Money (Personal)"),
    ROCKET("Rocket", "Send Money (Personal)"),
    NAGAD("Nagad", "Send Money (Personal)");

    companion object {
        fun fromRaw(raw: String?): PaymentMethod =
            entries.firstOrNull { it.name == raw } ?: BKASH
    }
}

enum class NoticeTag(val label: String) {
    OFFER("OFFER"),
    NOTICE("NOTICE"),
    URGENT("URGENT");

    companion object {
        fun fromRaw(raw: String?): NoticeTag =
            entries.firstOrNull { it.name == raw } ?: NOTICE
    }
}

enum class TicketStatus(val label: String) {
    OPEN("Open"),
    REPLIED("Replied"),
    CLOSED("Closed");

    companion object {
        fun fromRaw(raw: String?): TicketStatus =
            entries.firstOrNull { it.name == raw } ?: OPEN
    }
}

@Keep
@IgnoreExtraProperties
data class TopUpPackage(
    @DocumentId val id: String = "",
    val title: String = "",
    val category: String = PackageCategory.FF_BD_SERVER.name,
    val diamondsCount: Long = 0L,
    val bonusLabel: String? = null,
    val priceBdt: Long = 0L,
    val active: Boolean = true,
    val sortOrder: Long = 0L,
    val description: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val categoryEnum: PackageCategory get() = PackageCategory.fromRaw(category)

    fun matchesCategory(categoryId: String): Boolean {
        if (category == categoryId) return true
        return when (categoryId) {
            PackageCategory.FF_BD_SERVER.name -> category == "DIAMONDS"
            PackageCategory.FF_MEMBERSHIP.name -> category == "MEMBERSHIP"
            PackageCategory.FF_WEEKLY_LITE.name -> category == "SPECIAL"
            PackageCategory.LEVEL_UP_BD.name -> category == "LEVEL_UP"
            else -> false
        }
    }
}

@Keep
@IgnoreExtraProperties
data class StoreNotice(
    @DocumentId val id: String = "",
    val title: String = "",
    val message: String = "",
    val tag: String = NoticeTag.NOTICE.name,
    val active: Boolean = true,
    val sortOrder: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val tagEnum: NoticeTag get() = NoticeTag.fromRaw(tag)
}

@Keep
@IgnoreExtraProperties
data class StoreSettings(
    @DocumentId val id: String = "store_settings",
    val bkashNumber: String = "01719503009",
    val bkashEnabled: Boolean = true,
    val rocketNumber: String = "01719503009",
    val rocketEnabled: Boolean = true,
    val nagadNumber: String = "01719503009",
    val nagadEnabled: Boolean = true,
    val supportWhatsapp: String = "+8801766154110",
    val supportEmail: String = "admintopupbd.com@gmail.com",
    val storeNotice: String = "এখানে ২৪ ঘন্টাই টপআপ চালু থাকে। ১০ সেকেন্ডে অটো ডেলিভারি সিস্টেম। যে কোনো সমস্যার মেসেঞ্জারে যোগাযোগ করুন",
    val maintenanceMode: Boolean = false,
    val storeName: String = "AHSAN TOPUP BD",
    val taglineBn: String = "কম দামে ভালো সার্ভিস",
    val logoUrl: String? = null,
    val heroBannerUrl: String? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun enabledMethods(): List<PaymentMethod> = buildList {
        if (bkashEnabled && bkashNumber.isNotBlank()) add(PaymentMethod.BKASH)
        if (rocketEnabled && rocketNumber.isNotBlank()) add(PaymentMethod.ROCKET)
        if (nagadEnabled && nagadNumber.isNotBlank()) add(PaymentMethod.NAGAD)
    }

    fun numberFor(method: PaymentMethod): String = when (method) {
        PaymentMethod.BKASH -> bkashNumber
        PaymentMethod.ROCKET -> rocketNumber
        PaymentMethod.NAGAD -> nagadNumber
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String? = null,
    val walletBalanceBdt: Long = 0L,
    val defaultPlayerUid: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TopUpOrder(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val userEmail: String = "",
    val packageId: String = "",
    val packageTitle: String = "",
    val priceBdt: Long = 0L,
    val playerUid: String = "",
    val paymentMethod: String = PaymentMethod.BKASH.name,
    val senderNumber: String = "",
    val transactionId: String = "",
    val status: String = OrderStatus.PENDING.name,
    val adminNote: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val statusEnum: OrderStatus get() = OrderStatus.fromRaw(status)
    val paymentMethodEnum: PaymentMethod get() = PaymentMethod.fromRaw(paymentMethod)
}

@Keep
@IgnoreExtraProperties
data class SupportTicket(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val subject: String = "",
    val message: String = "",
    val orderId: String? = null,
    val status: String = TicketStatus.OPEN.name,
    val adminReply: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val statusEnum: TicketStatus get() = TicketStatus.fromRaw(status)
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
