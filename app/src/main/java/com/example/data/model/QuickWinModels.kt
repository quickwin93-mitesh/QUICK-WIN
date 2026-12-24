package com.example.data.model

object QuickWinConstants {
    const val MIN_WITHDRAWAL_COINS = 2000 // $20.00 in cents
    const val MAX_WITHDRAWAL_COINS = 10000 // $100.00 in cents
    const val DEMO_CYCLE_REWARD_COINS = 7 // $0.07 in cents
    const val TASK_REWARD_CENTS = 1
    const val TOTAL_TASKS = 7
}

fun formatUsd(cents: Int): String = String.format(java.util.Locale.US, "$%.2f", cents / 100.0)


data class UserProfile(
    val fullName: String,
    val mobileNumber: String,
    val address: String,
    val pinCode: String,
    val upiMobileNumber: String,
    val isNewUser: Boolean = true
)

enum class TransactionType {
    EARNED,
    WITHDRAWAL
}

enum class TransactionStatus(val label: String) {
    DEMO_CREDITED("Available"),
    DEMO_PENDING("Pending Review"),
    DEMO_COMPLETED("Sample")
}

data class DemoTransaction(
    val id: String,
    val title: String,
    val subtitle: String,
    val amountCoins: Int,
    val type: TransactionType,
    val status: TransactionStatus,
    val timestampLabel: String,
    val isSampleDemo: Boolean = false
)

data class TaskStep(
    val stepNumber: Int,
    val title: String,
    val badge: String,
    val description: String,
    val actionPrompt: String,
    val options: List<String>,
    val previewBonusCoins: Int,
    val youtubeVideoUrl: String = "",
    val secondYoutubeVideoUrl: String = ""
)

data class CustomerDetailsSubmission(
    val fullName: String,
    val mobileNumber: String,
    val address: String,
    val pinCode: String,
    val upiMobileNumber: String,
    val remarks: String
)

data class ContactInquiry(
    val name: String,
    val contactInfo: String,
    val subject: String,
    val message: String
)


enum class TermsLanguage(val displayName: String) {
    ENGLISH("English"),
    HINDI("हिन्दी (Hindi)"),
    GUJARATI("ગુજરાતી (Gujarati)")
}

