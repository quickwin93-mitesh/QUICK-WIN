package com.example.data.model

object QuickWinConstants {
    const val MIN_WITHDRAWAL_COINS = 50
    const val MAX_WITHDRAWAL_COINS = 5000
    const val DEMO_CYCLE_REWARD_COINS = 10
    const val TOTAL_TASKS = 7
}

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
    DEMO_CREDITED("Demo Credited"),
    DEMO_PENDING("Demo Pending"),
    DEMO_COMPLETED("Demo Sample")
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
    val youtubeVideoUrl: String = ""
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

