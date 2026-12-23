package com.example.data.repository

import com.example.data.model.ContactInquiry
import com.example.data.model.CustomerDetailsSubmission
import com.example.data.model.DemoTransaction
import com.example.data.model.QuickWinConstants
import com.example.data.model.TaskStep
import com.example.data.model.TransactionStatus
import com.example.data.model.TransactionType
import com.example.data.model.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID
import java.time.LocalDate

/**
 * In-memory prototype repository using clearly labelled demo data.
 * Does NOT connect to a live database, store real passwords, or process real payments.
 */
class DemoQuickWinRepository : QuickWinRepository {

    private var registeredSessionUser: UserProfile? = null
    private var cycleSubmitted: Boolean = false
    private var lastWithdrawalDate: String? = null

    private val _currentUser = MutableStateFlow<UserProfile?>(null)
    override val currentUser: StateFlow<UserProfile?> = _currentUser.asStateFlow()

    // New users always start at 0 Coins as specified
    private val _walletCoins = MutableStateFlow(0)
    override val walletCoins: StateFlow<Int> = _walletCoins.asStateFlow()

    private val _transactions = MutableStateFlow<List<DemoTransaction>>(emptyList())
    override val transactions: StateFlow<List<DemoTransaction>> = _transactions.asStateFlow()

    private val _completedCycles = MutableStateFlow(0)
    override val completedCycles: StateFlow<Int> = _completedCycles.asStateFlow()

    private val _sampleDataLoaded = MutableStateFlow(false)
    override val sampleDataLoaded: StateFlow<Boolean> = _sampleDataLoaded.asStateFlow()

    override suspend fun registerDemoUser(profile: UserProfile): Result<UserProfile> {
        val cleanProfile = profile.copy(isNewUser = true)
        registeredSessionUser = cleanProfile
        _currentUser.value = cleanProfile
        _walletCoins.value = 0
        _completedCycles.value = 0
        _transactions.value = emptyList()
        _sampleDataLoaded.value = false
        cycleSubmitted = false
        lastWithdrawalDate = null
        return Result.success(cleanProfile)
    }

    override suspend fun loginDemoUser(mobileNumber: String): Result<UserProfile> {
        val existing = registeredSessionUser
        val user = if (existing != null && existing.mobileNumber == mobileNumber) {
            existing
        } else {
            // Create an in-memory demo profile for prototype login without storing passwords
            UserProfile(
                fullName = "Demo Member",
                mobileNumber = mobileNumber,
                address = "Demo Street, Sector 14",
                pinCode = "110001",
                upiMobileNumber = mobileNumber,
                isNewUser = true
            ).also {
                registeredSessionUser = it
                _walletCoins.value = 0
                _completedCycles.value = 0
                _transactions.value = emptyList()
                _sampleDataLoaded.value = false
            }
        }
        _currentUser.value = user
        return Result.success(user)
    }

    override suspend fun logoutDemoUser() {
        _currentUser.value = null
    }

    override fun beginNewCycle() {
        cycleSubmitted = false
    }

    override fun getSequentialTasks(): List<TaskStep> = listOf(
        TaskStep(
            stepNumber = 1,
            title = "Welcome Check-In",
            badge = "DEMO STEP 1 OF 7",
            description = "Confirm your daily prototype check-in to start the 7-step Quick Win walkthrough.",
            actionPrompt = "Select your focus goal for this demo session:",
            options = listOf("Explore UI Flow", "Test Wallet Ledger", "Preview Task Rewards"),
            previewBonusCoins = 10,
            youtubeVideoUrl = "https://youtube.com/shorts/FncJUroBoVA"
        ),
        TaskStep(
            stepNumber = 2,
            title = "Profile Readiness",
            badge = "DEMO STEP 2 OF 7",
            description = "Verify that your demo contact and PIN details are ready before submitting at the end.",
            actionPrompt = "Choose your preferred communication mode (demo):",
            options = listOf("SMS Updates (Demo)", "In-App Alerts (Demo)", "Email Summary (Demo)"),
            previewBonusCoins = 10,
            youtubeVideoUrl = "https://youtube.com/shorts/T9lrJZ20eyI"
        ),
        TaskStep(
            stepNumber = 3,
            title = "Feature Discovery",
            badge = "DEMO STEP 3 OF 7",
            description = "Review how Quick Win tracks non-cash demo coins transparently inside the in-app Wallet.",
            actionPrompt = "Pick the dashboard insight you value most:",
            options = listOf("Instant Balance Card", "Clear Activity Feed", "Bilingual Policy Access"),
            previewBonusCoins = 15,
            youtubeVideoUrl = "https://youtube.com/shorts/k7M0DwiroXM"
        ),
        TaskStep(
            stepNumber = 4,
            title = "Quick Preference Poll",
            badge = "DEMO STEP 4 OF 7",
            description = "Participate in a brief interactive prototype poll. No external links or ads are shown.",
            actionPrompt = "Which app time slot fits your daily routine?",
            options = listOf("Morning (8 AM - 11 AM)", "Afternoon (1 PM - 4 PM)", "Evening (6 PM - 9 PM)"),
            previewBonusCoins = 15,
            youtubeVideoUrl = "https://youtube.com/shorts/UnKP-mrtpaw"
        ),
        TaskStep(
            stepNumber = 5,
            title = "Account Safety Pledge",
            badge = "DEMO STEP 5 OF 7",
            description = "Quick Win never asks for bank PINs or OTPs. Confirm you understand prototype safety rules.",
            actionPrompt = "Acknowledge the demo security guideline:",
            options = listOf("Never Share OTP / PIN", "Verify UPI Number Only", "Prototype Demo Mode"),
            previewBonusCoins = 15,
            youtubeVideoUrl = "https://youtube.com/shorts/NMLbi5m9FlU"
        ),
        TaskStep(
            stepNumber = 6,
            title = "Withdrawal Rules Check",
            badge = "DEMO STEP 6 OF 7",
            description = "Review demo request thresholds: minimum 50 coins and maximum 5000 coins per simulated request.",
            actionPrompt = "Confirm the allowed demo request range:",
            options = listOf("50 - 5000 Demo Coins", "No Real Cash Payouts", "Review Before Submit"),
            previewBonusCoins = 15,
            youtubeVideoUrl = "https://youtube.com/shorts/LNpzvbs0TfY"
        ),
        TaskStep(
            stepNumber = 7,
            title = "Final Pre-Submit Check",
            badge = "DEMO STEP 7 OF 7",
            description = "You have reached the final task! Proceed to the Customer Details Form to submit your cycle.",
            actionPrompt = "Select completion readiness status:",
            options = listOf("Ready for Details Form", "Double-Checked Info", "Complete Demo Cycle"),
            previewBonusCoins = 20,
            youtubeVideoUrl = "https://youtube.com/shorts/pgSAzg3nna0"
        )
    )

    override suspend fun completeTaskCycleAndSubmitForm(
        submission: CustomerDetailsSubmission
    ): Result<Int> {
        val current = _currentUser.value
        if (current != null) {
            val updatedProfile = current.copy(
                fullName = submission.fullName,
                mobileNumber = submission.mobileNumber,
                address = submission.address,
                pinCode = submission.pinCode,
                upiMobileNumber = submission.upiMobileNumber,
                isNewUser = false
            )
            registeredSessionUser = updatedProfile
            _currentUser.value = updatedProfile
        }

        if (cycleSubmitted) return Result.failure(IllegalStateException("This task cycle has already been submitted."))
        val reward = QuickWinConstants.DEMO_CYCLE_REWARD_COINS
        cycleSubmitted = true
        _walletCoins.value = _walletCoins.value + reward
        _completedCycles.value = _completedCycles.value + 1

        val newTx = DemoTransaction(
            id = "DEMO-TASK-${UUID.randomUUID().toString().take(6).uppercase()}",
            title = "7-Task Cycle Completed",
            subtitle = "Available reward after successful cycle submission",
            amountCoins = reward,
            type = TransactionType.EARNED,
            status = TransactionStatus.DEMO_CREDITED,
            timestampLabel = "Just now • Demo",
            isSampleDemo = false
        )
        _transactions.value = listOf(newTx) + _transactions.value
        return Result.success(reward)
    }

    override suspend fun submitDemoWithdrawal(
        amountCoins: Int,
        upiMobileNumber: String
    ): Result<DemoTransaction> {
        if (amountCoins < QuickWinConstants.MIN_WITHDRAWAL_COINS ||
            amountCoins > QuickWinConstants.MAX_WITHDRAWAL_COINS
        ) {
            return Result.failure(
                IllegalArgumentException(
                    "Request must be between ${QuickWinConstants.MIN_WITHDRAWAL_COINS} and ${QuickWinConstants.MAX_WITHDRAWAL_COINS} coins."
                )
            )
        }
        val today = LocalDate.now().toString()
        if (lastWithdrawalDate == today) {
            return Result.failure(IllegalStateException("Only one withdrawal request is allowed per calendar day."))
        }
        if (amountCoins > _walletCoins.value) {
            return Result.failure(
                IllegalStateException("Insufficient demo coins in your wallet.")
            )
        }

        _walletCoins.value = _walletCoins.value - amountCoins
        lastWithdrawalDate = today
        val tx = DemoTransaction(
            id = "DEMO-WD-${UUID.randomUUID().toString().take(6).uppercase()}",
            title = "Withdrawal Request",
            subtitle = "UPI reference: $upiMobileNumber • Pending manual review",
            amountCoins = amountCoins,
            type = TransactionType.WITHDRAWAL,
            status = TransactionStatus.DEMO_PENDING,
            timestampLabel = "Just now • Demo",
            isSampleDemo = false
        )
        _transactions.value = listOf(tx) + _transactions.value
        return Result.success(tx)
    }

    override suspend fun submitContactInquiry(inquiry: ContactInquiry): Result<String> {
        val ticketId = "QW-DEMO-${UUID.randomUUID().toString().take(5).uppercase()}"
        return Result.success(ticketId)
    }

    override fun toggleSampleDemoTransactions(enabled: Boolean) {
        _sampleDataLoaded.value = enabled
        val userGenerated = _transactions.value.filterNot { it.isSampleDemo }
        _transactions.value = if (enabled) {
            userGenerated + sampleTransactions()
        } else {
            userGenerated
        }
    }

    override fun resetDemoWallet() {
        _walletCoins.value = 0
        _completedCycles.value = 0
        _transactions.value = emptyList()
        _sampleDataLoaded.value = false
    }

    private fun sampleTransactions(): List<DemoTransaction> = listOf(
        DemoTransaction(
            id = "SAMPLE-101",
            title = "[Sample] Daily Task Cycle #1",
            subtitle = "Illustrative demo credit entry",
            amountCoins = 100,
            type = TransactionType.EARNED,
            status = TransactionStatus.DEMO_COMPLETED,
            timestampLabel = "Sample • Yesterday",
            isSampleDemo = true
        ),
        DemoTransaction(
            id = "SAMPLE-102",
            title = "[Sample] Demo Bonus Streak",
            subtitle = "Illustrative prototype reward",
            amountCoins = 50,
            type = TransactionType.EARNED,
            status = TransactionStatus.DEMO_COMPLETED,
            timestampLabel = "Sample • 2 days ago",
            isSampleDemo = true
        ),
        DemoTransaction(
            id = "SAMPLE-103",
            title = "[Sample] Simulated Withdrawal",
            subtitle = "Demo UPI preview • Non-cash",
            amountCoins = 50,
            type = TransactionType.WITHDRAWAL,
            status = TransactionStatus.DEMO_COMPLETED,
            timestampLabel = "Sample • 3 days ago",
            isSampleDemo = true
        )
    )
}
