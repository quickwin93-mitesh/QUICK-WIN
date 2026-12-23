package com.example.data.repository

import com.example.data.model.ContactInquiry
import com.example.data.model.CustomerDetailsSubmission
import com.example.data.model.DemoTransaction
import com.example.data.model.TaskStep
import com.example.data.model.UserProfile
import kotlinx.coroutines.flow.StateFlow

/**
 * Contract for Quick Win data operations.
 * Backed by an in-memory demo prototype repository today, and structured so
 * a secure online REST/Auth backend can be swapped in later without changing UI code.
 */
interface QuickWinRepository {
    val currentUser: StateFlow<UserProfile?>
    val walletCoins: StateFlow<Int>
    val transactions: StateFlow<List<DemoTransaction>>
    val completedCycles: StateFlow<Int>
    val sampleDataLoaded: StateFlow<Boolean>

    suspend fun registerDemoUser(profile: UserProfile): Result<UserProfile>
    suspend fun loginDemoUser(mobileNumber: String): Result<UserProfile>
    suspend fun logoutDemoUser()
    fun beginNewCycle()
    fun getSequentialTasks(): List<TaskStep>
    suspend fun completeTaskCycleAndSubmitForm(submission: CustomerDetailsSubmission): Result<Int>
    suspend fun submitDemoWithdrawal(amountCoins: Int, upiMobileNumber: String): Result<DemoTransaction>
    suspend fun submitContactInquiry(inquiry: ContactInquiry): Result<String>
    fun toggleSampleDemoTransactions(enabled: Boolean)
    fun resetDemoWallet()
}
