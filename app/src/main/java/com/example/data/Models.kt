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

enum class VideoType(val label: String, val tagline: String) {
    GAMING("Gaming Videos", "Montages, kill-syncs, 3D intros & sound design"),
    YOUTUBE("YouTube Videos", "Retention cuts, motion graphics & clean pacing"),
    VLOG("Vlogs", "Storytelling flow, cinematic color & music beds"),
    SHORT("Shorts", "High-energy vertical edits built to stop the scroll"),
    REEL("Reels", "Dynamic captions, beat-synced transitions & polish"),
    TIKTOK("TikToks", "Trend-ready hooks, punchy zooms & viral audio"),
    LONG_FORM("Long-Form", "Documentaries, podcasts & multi-cam master edits");

    companion object {
        fun fromRaw(raw: String): VideoType =
            entries.firstOrNull { it.name == raw } ?: YOUTUBE
    }
}

enum class PriceTier(
    val title: String,
    val priceDisplay: String,
    val amountUsd: Long,
    val subtitle: String
) {
    FIRST_FREE(
        title = "1st Video",
        priceDisplay = "FREE",
        amountUsd = 0L,
        subtitle = "Try our studio quality on your very first edit at zero cost."
    ),
    SHORT_2(
        title = "Short Video",
        priceDisplay = "$2",
        amountUsd = 2L,
        subtitle = "Ideal for Shorts, Reels, TikToks, and snappy clips."
    ),
    LONG_6(
        title = "Long Video",
        priceDisplay = "$6",
        amountUsd = 6L,
        subtitle = "Full YouTube, gaming, vlog, and long-form productions."
    );

    companion object {
        fun fromRaw(raw: String): PriceTier =
            entries.firstOrNull { it.name == raw } ?: SHORT_2
    }
}

enum class OrderStatus(val label: String) {
    PENDING("Pending"),
    IN_PROGRESS("In Progress"),
    IN_REVIEW("In Review"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled");

    companion object {
        fun fromRaw(raw: String): OrderStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

enum class PaymentStatus(val label: String) {
    FREE_CLAIM("Free 1st Video"),
    PAID_SUBMITTED("Google Pay Sent"),
    VERIFIED("Verified"),
    PENDING("Awaiting Check");

    companion object {
        fun fromRaw(raw: String): PaymentStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

enum class ProPlanType(
    val title: String,
    val priceDisplay: String,
    val cadenceNote: String,
    val highlightTag: String?
) {
    WEEKLY("Weekly", "$2/week", "Flexible sprint priority", null),
    MONTHLY("Monthly", "$5.99/month", "Best for active creators", "POPULAR"),
    YEARLY("Yearly", "$20/year", "Save over 70% vs monthly", "BEST VALUE");

    companion object {
        fun fromRaw(raw: String): ProPlanType =
            entries.firstOrNull { it.name == raw } ?: MONTHLY
    }
}

enum class InquiryType(val label: String) {
    CUSTOM_PRICING("Custom Pricing"),
    BULK_WORK("Bulk Work"),
    GENERAL("General"),
    SUPPORT("Support");

    companion object {
        fun fromRaw(raw: String): InquiryType =
            entries.firstOrNull { it.name == raw } ?: CUSTOM_PRICING
    }
}

enum class MessageStatus(val label: String) {
    NEW("New"),
    REPLIED("Replied"),
    RESOLVED("Resolved");

    companion object {
        fun fromRaw(raw: String): MessageStatus =
            entries.firstOrNull { it.name == raw } ?: NEW
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val firstVideoUsed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class EditingOrder(
    @DocumentId val id: String = "",
    val userId: String = "",
    val clientName: String = "",
    val clientEmail: String = "",
    val videoType: String = VideoType.YOUTUBE.name,
    val priceTier: String = PriceTier.SHORT_2.name,
    val amountUsd: Long = 2L,
    val videoLink: String = "",
    val details: String = "",
    val paymentMethod: String = "GOOGLE_PAY",
    val paymentRef: String = "",
    val paymentStatus: String = PaymentStatus.PENDING.name,
    val status: String = OrderStatus.PENDING.name,
    val deliveryTime: String = "",
    val teamRemarks: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ProSubscription(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val userEmail: String = "",
    val planType: String = ProPlanType.MONTHLY.name,
    val priceDisplay: String = ProPlanType.MONTHLY.priceDisplay,
    val paymentMethod: String = "GOOGLE_PAY",
    val paymentRef: String = "",
    val planStatus: String = "ACTIVE",
    val prioritySupport: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ContactMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val senderName: String = "",
    val senderEmail: String = "",
    val subject: String = "",
    val message: String = "",
    val inquiryType: String = InquiryType.CUSTOM_PRICING.name,
    val msgStatus: String = MessageStatus.NEW.name,
    val adminNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminMember(
    @DocumentId val id: String = "",
    val adminUid: String = "",
    val label: String = "",
    val addedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ProSupportConfig(
    @DocumentId val id: String = "",
    val urgentEmail: String = "",
    val slaNote: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)
