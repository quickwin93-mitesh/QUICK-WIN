package com.example.data.repository

import com.example.data.model.ContactInquiry
import com.example.data.model.CustomerDetailsSubmission
import com.example.data.model.DemoTransaction
import com.example.data.model.QuickWinConstants
import com.example.data.model.TaskStep
import com.example.data.model.TransactionStatus
import com.example.data.model.TransactionType
import com.example.data.model.UserProfile
import com.example.QuickWinLocalStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID
import java.time.LocalDate
import org.json.JSONArray
import org.json.JSONObject

/**
 * In-memory prototype repository using clearly labelled demo data.
 * Does NOT connect to a live database, store real passwords, or process real payments.
 */
class DemoQuickWinRepository : QuickWinRepository {

    private var registeredSessionUser: UserProfile? = null
    private val preferences get() = QuickWinLocalStore.preferences()
    private var cycleSubmitted: Boolean = preferences?.getBoolean("cycle_submitted", false) ?: false
    private var lastWithdrawalDate: String? = preferences?.getString("last_withdrawal_date", null)

    private val _currentUser = MutableStateFlow<UserProfile?>(null)
    override val currentUser: StateFlow<UserProfile?> = _currentUser.asStateFlow()

    // New users always start at 0 Coins as specified
    private val _walletCoins = MutableStateFlow(preferences?.getInt("wallet_cents", 0) ?: 0)
    override val walletCoins: StateFlow<Int> = _walletCoins.asStateFlow()

    private val _transactions = MutableStateFlow<List<DemoTransaction>>(loadTransactions())
    override val transactions: StateFlow<List<DemoTransaction>> = _transactions.asStateFlow()

    private val _completedCycles = MutableStateFlow(preferences?.getInt("completed_cycles", 0) ?: 0)
    override val completedCycles: StateFlow<Int> = _completedCycles.asStateFlow()

    private val _sampleDataLoaded = MutableStateFlow(preferences?.getBoolean("sample_data_loaded", false) ?: false)
    override val sampleDataLoaded: StateFlow<Boolean> = _sampleDataLoaded.asStateFlow()

    override suspend fun registerDemoUser(profile: UserProfile): Result<UserProfile> {
        val cleanProfile = profile.copy(isNewUser = true)
        registeredSessionUser = cleanProfile
        _currentUser.value = cleanProfile
        _walletCoins.value = 0
        _completedCycles.value = 0
        _transactions.value = emptyList()
        _sampleDataLoaded.value = false
        persistTransactions()
        preferences?.edit()?.putBoolean("sample_data_loaded", false)?.apply()
        cycleSubmitted = false
        lastWithdrawalDate = null
        preferences?.edit()?.putString("profile_mobile", cleanProfile.mobileNumber)
            ?.putString("profile_full_name", cleanProfile.fullName)
            ?.putString("profile_address", cleanProfile.address)
            ?.putString("profile_pin", cleanProfile.pinCode)
            ?.putString("profile_upi", cleanProfile.upiMobileNumber)
            ?.putInt("wallet_cents", 0)?.putInt("completed_cycles", 0)
            ?.putBoolean("cycle_submitted", false)?.remove("last_withdrawal_date")?.apply()
        return Result.success(cleanProfile)
    }

    override suspend fun loginDemoUser(mobileNumber: String): Result<UserProfile> {
        val existing = registeredSessionUser
        val user = if (existing != null && existing.mobileNumber == mobileNumber) {
            existing
        } else {
            val savedMobile = preferences?.getString("profile_mobile", null)
            if (savedMobile != mobileNumber) {
                _walletCoins.value = 0
                _completedCycles.value = 0
                _transactions.value = emptyList()
                persistTransactions()
                cycleSubmitted = false
                lastWithdrawalDate = null
                preferences?.edit()?.putString("profile_mobile", mobileNumber)
                    ?.remove("profile_full_name")?.remove("profile_address")
                    ?.remove("profile_pin")?.remove("profile_upi")
                    ?.putString("completed_task_numbers", "")
                    ?.putInt("wallet_cents", 0)?.putInt("completed_cycles", 0)
                    ?.putBoolean("cycle_submitted", false)?.remove("last_withdrawal_date")?.apply()
            }
            // Create an in-memory demo profile for prototype login without storing passwords
            UserProfile(
                fullName = preferences?.getString("profile_full_name", "Demo Member") ?: "Demo Member",
                mobileNumber = mobileNumber,
                address = preferences?.getString("profile_address", "") ?: "",
                pinCode = preferences?.getString("profile_pin", "") ?: "",
                upiMobileNumber = preferences?.getString("profile_upi", mobileNumber) ?: mobileNumber,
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
        preferences?.edit()?.putBoolean("cycle_submitted", false)?.apply()
    }

    override fun getSequentialTasks(): List<TaskStep> = listOf(
        TaskStep(
            stepNumber = 1,
            title = "Welcome Check-In",
            badge = "TASK 1 OF 7",
            description = "Confirm your daily check-in to start the 7-task QUICK WIN cycle.",
            actionPrompt = "Select your focus goal for this demo session:",
            options = listOf("Explore UI Flow", "Test Wallet Ledger", "Preview Task Rewards"),
            previewBonusCoins = 10,
            youtubeVideoUrl = "https://youtube.com/shorts/FncJUroBoVA",
            secondYoutubeVideoUrl = "https://youtube.com/shorts/cmb28SRCCc8?si=B_-uhOl7_Rx0ko15"
        ),
        TaskStep(
            stepNumber = 2,
            title = "Profile Readiness",
            badge = "TASK 2 OF 7",
            description = "Your registered profile details are already saved for the final confirmation.",
            actionPrompt = "Choose your preferred communication mode (demo):",
            options = listOf("SMS Updates", "In-App Alerts", "Email Summary"),
            previewBonusCoins = 10,
            youtubeVideoUrl = "https://youtube.com/shorts/T9lrJZ20eyI",
            secondYoutubeVideoUrl = "https://youtube.com/shorts/LNpzvbs0TfY?si=8xo83LdjdgJEvJsW"
        ),
        TaskStep(
            stepNumber = 3,
            title = "Feature Discovery",
            badge = "TASK 3 OF 7",
            description = "Review how QUICK WIN tracks Pending Rewards and Available Balance in your Dollar Wallet.",
            actionPrompt = "Pick the dashboard insight you value most:",
            options = listOf("Instant Balance Card", "Clear Activity Feed", "Bilingual Policy Access"),
            previewBonusCoins = 15,
            youtubeVideoUrl = "https://youtube.com/shorts/k7M0DwiroXM",
            secondYoutubeVideoUrl = "https://youtube.com/shorts/HmziCEL5uZg?si=oTI_RdKcebF5m8Aw"
        ),
        TaskStep(
            stepNumber = 4,
            title = "Quick Preference Poll",
            badge = "TASK 4 OF 7",
            description = "Complete this short participation task to continue your QUICK WIN cycle.",
            actionPrompt = "Which app time slot fits your daily routine?",
            options = listOf("Morning (8 AM - 11 AM)", "Afternoon (1 PM - 4 PM)", "Evening (6 PM - 9 PM)"),
            previewBonusCoins = 15,
            youtubeVideoUrl = "https://youtube.com/shorts/UnKP-mrtpaw",
            secondYoutubeVideoUrl = "https://youtube.com/shorts/2UI90TxroX8?si=3S9qZ9_QxstlXZu7"
        ),
        TaskStep(
            stepNumber = 5,
            title = "Account Safety Pledge",
            badge = "TASK 5 OF 7",
            description = "QUICK WIN never asks for your bank PIN or OTP. Keep your account information safe.",
            actionPrompt = "Acknowledge the demo security guideline:",
            options = listOf("Never Share OTP / PIN", "Verify UPI Number Only", "Prototype Demo Mode"),
            previewBonusCoins = 15,
            youtubeVideoUrl = "https://youtube.com/shorts/NMLbi5m9FlU",
            secondYoutubeVideoUrl = "https://youtube.com/shorts/UgOig3RloGE?si=J9C_1FKPgXw95XBx"
        ),
        TaskStep(
            stepNumber = 6,
            title = "Withdrawal Rules Check",
            badge = "TASK 6 OF 7",
            description = "Review the withdrawal limits: minimum \$20 and maximum \$100 per calendar day.",
            actionPrompt = "Confirm the allowed demo request range:",
            options = listOf("50 - 5000 Demo Coins", "No Real Cash Payouts", "Review Before Submit"),
            previewBonusCoins = 15,
            youtubeVideoUrl = "https://youtube.com/shorts/LNpzvbs0TfY",
            secondYoutubeVideoUrl = "https://youtube.com/shorts/Tmoz5ctgn7Q?si=-LIL5jjJYneQRicf"
        ),
        TaskStep(
            stepNumber = 7,
            title = "Final Pre-Submit Check",
            badge = "TASK 7 OF 7",
            description = "You have reached the final task. Submit your cycle to move \$0.07 to Available Balance.",
            actionPrompt = "Select completion readiness status:",
            options = listOf("Ready for Details Form", "Double-Checked Info", "Complete Demo Cycle"),
            previewBonusCoins = 20,
            youtubeVideoUrl = "https://youtube.com/shorts/pgSAzg3nna0",
            secondYoutubeVideoUrl = "https://youtube.com/shorts/PEseMaQzja8?si=UrKCCRF9zYq8HgdZ"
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
        preferences?.edit()?.putBoolean("cycle_submitted", true)
            ?.putInt("wallet_cents", _walletCoins.value)
            ?.putInt("completed_cycles", _completedCycles.value)?.apply()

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
        persistTransactions()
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
                    "Request must be between ${com.example.data.model.formatUsd(QuickWinConstants.MIN_WITHDRAWAL_COINS)} and ${com.example.data.model.formatUsd(QuickWinConstants.MAX_WITHDRAWAL_COINS)}."
                )
            )
        }
        val today = LocalDate.now().toString()
        if (lastWithdrawalDate == today) {
            return Result.failure(IllegalStateException("Only one withdrawal request is allowed per calendar day."))
        }
        if (amountCoins > _walletCoins.value) {
            return Result.failure(
                IllegalStateException("Insufficient Available Balance.")
            )
        }

        _walletCoins.value = _walletCoins.value - amountCoins
        lastWithdrawalDate = today
        preferences?.edit()?.putInt("wallet_cents", _walletCoins.value)
            ?.putString("last_withdrawal_date", today)?.apply()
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
        persistTransactions()
        return Result.success(tx)
    }

    override suspend fun submitContactInquiry(inquiry: ContactInquiry): Result<String> {
        val ticketId = "QW-DEMO-${UUID.randomUUID().toString().take(5).uppercase()}"
        return Result.success(ticketId)
    }

    override fun toggleSampleDemoTransactions(enabled: Boolean) {
        _sampleDataLoaded.value = enabled
        preferences?.edit()?.putBoolean("sample_data_loaded", enabled)?.apply()
        val userGenerated = _transactions.value.filterNot { it.isSampleDemo }
        _transactions.value = if (enabled) {
            userGenerated + sampleTransactions()
        } else {
            userGenerated
        }
        persistTransactions()
    }

    override fun resetDemoWallet() {
        _walletCoins.value = 0
        _completedCycles.value = 0
        preferences?.edit()?.putInt("wallet_cents", 0)?.putInt("completed_cycles", 0)?.apply()
        _transactions.value = emptyList()
        _sampleDataLoaded.value = false
        persistTransactions()
        preferences?.edit()?.putBoolean("sample_data_loaded", false)?.apply()
    }

    private fun loadTransactions(): List<DemoTransaction> {
        val array = runCatching { JSONArray(preferences?.getString("transactions_json", "[]") ?: "[]") }.getOrNull() ?: return emptyList()
        return (0 until array.length()).mapNotNull { index ->
            runCatching {
                val item = array.getJSONObject(index)
                DemoTransaction(
                    id = item.getString("id"),
                    title = item.getString("title"),
                    subtitle = item.getString("subtitle"),
                    amountCoins = item.getInt("amount"),
                    type = TransactionType.valueOf(item.getString("type")),
                    status = TransactionStatus.valueOf(item.getString("status")),
                    timestampLabel = item.getString("timestamp"),
                    isSampleDemo = item.optBoolean("sample", false)
                )
            }.getOrNull()
        }
    }

    private fun persistTransactions() {
        val array = JSONArray()
        _transactions.value.forEach { tx ->
            array.put(JSONObject().put("id", tx.id).put("title", tx.title)
                .put("subtitle", tx.subtitle).put("amount", tx.amountCoins)
                .put("type", tx.type.name).put("status", tx.status.name)
                .put("timestamp", tx.timestampLabel).put("sample", tx.isSampleDemo))
        }
        preferences?.edit()?.putString("transactions_json", array.toString())?.apply()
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
