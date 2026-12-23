
package com.example.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.ContactInquiry
import com.example.data.model.CustomerDetailsSubmission
import com.example.data.model.DemoTransaction
import com.example.data.model.TaskStep
import com.example.data.model.UserProfile
import com.example.QuickWinLocalStore
import com.example.data.repository.DemoQuickWinRepository
import com.example.data.repository.QuickWinRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface UiActionFeedback {
    data object Idle : UiActionFeedback
    data class Success(val message: String) : UiActionFeedback
    data class Error(val message: String) : UiActionFeedback
}

class QuickWinViewModel(
    private val repository: QuickWinRepository = DemoQuickWinRepository()
) : ViewModel() {

    val currentUser: StateFlow<UserProfile?> = repository.currentUser
    val walletCoins: StateFlow<Int> = repository.walletCoins
    val transactions: StateFlow<List<DemoTransaction>> = repository.transactions
    val completedCycles: StateFlow<Int> = repository.completedCycles
    val sampleDataLoaded: StateFlow<Boolean> = repository.sampleDataLoaded

    val tasks: List<TaskStep> = repository.getSequentialTasks()

    private fun loadSavedTaskAnswers(): Map<Int, String> {
        val saved = QuickWinLocalStore.preferences()?.getString("completed_task_numbers", "").orEmpty()
        return saved.split(",")
            .mapNotNull { it.toIntOrNull() }
            .filter { it in 1..7 }
            .associateWith { step -> tasks.firstOrNull { it.stepNumber == step }?.options?.firstOrNull().orEmpty() }
    }

    private fun persistTaskAnswers(answers: Map<Int, String>) {
        QuickWinLocalStore.preferences()?.edit()
            ?.putString("completed_task_numbers", answers.keys.sorted().joinToString(","))
            ?.apply()
    }

    private val _selectedTaskAnswers =
        MutableStateFlow<Map<Int, String>>(loadSavedTaskAnswers())

    val selectedTaskAnswers: StateFlow<Map<Int, String>> =
        _selectedTaskAnswers.asStateFlow()

    private val _cycleFeedback =
        MutableStateFlow<UiActionFeedback>(UiActionFeedback.Idle)

    val cycleFeedback: StateFlow<UiActionFeedback> =
        _cycleFeedback.asStateFlow()

    private val _withdrawalFeedback =
        MutableStateFlow<UiActionFeedback>(UiActionFeedback.Idle)

    val withdrawalFeedback: StateFlow<UiActionFeedback> =
        _withdrawalFeedback.asStateFlow()

    private val _contactFeedback =
        MutableStateFlow<UiActionFeedback>(UiActionFeedback.Idle)

    val contactFeedback: StateFlow<UiActionFeedback> =
        _contactFeedback.asStateFlow()

    fun registerUser(
        fullName: String,
        mobileNumber: String,
        address: String,
        pinCode: String,
        upiMobileNumber: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val profile = UserProfile(
                fullName = fullName.trim(),
                mobileNumber = mobileNumber.trim(),
                address = address.trim(),
                pinCode = pinCode.trim(),
                upiMobileNumber = upiMobileNumber.trim(),
                isNewUser = true
            )

            repository.registerDemoUser(profile).onSuccess {
                _selectedTaskAnswers.value = emptyMap()
                persistTaskAnswers(emptyMap())
                onSuccess()
            }
        }
    }

    fun loginUser(
        mobileNumber: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            repository.loginDemoUser(mobileNumber.trim()).onSuccess {
                _selectedTaskAnswers.value = loadSavedTaskAnswers()
                onSuccess()
            }
        }
    }

    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            repository.logoutDemoUser()
            _selectedTaskAnswers.value = loadSavedTaskAnswers()
            onLoggedOut()
        }
    }

    fun selectTaskOption(stepNumber: Int, option: String) {
        if (stepNumber !in 1..7 || option.isBlank()) return

        val validOption = tasks
            .firstOrNull { it.stepNumber == stepNumber }
            ?.options
            ?.contains(option) == true

        if (!validOption) return

        _selectedTaskAnswers.value =
            _selectedTaskAnswers.value + (stepNumber to option)
        persistTaskAnswers(_selectedTaskAnswers.value)
    }

    fun resetTaskSession() {
        repository.beginNewCycle()
        _selectedTaskAnswers.value = emptyMap()
        persistTaskAnswers(emptyMap())
        _cycleFeedback.value = UiActionFeedback.Idle
    }

    fun submitCustomerDetails(submission: CustomerDetailsSubmission) {

        val answers = _selectedTaskAnswers.value

        val allTasksCompleted = (1..7).all { stepNumber ->
            val answer = answers[stepNumber]

            val task = tasks.firstOrNull {
                it.stepNumber == stepNumber
            }

            !answer.isNullOrBlank() &&
                task?.options?.contains(answer) == true
        }

        if (!allTasksCompleted) {
            _cycleFeedback.value = UiActionFeedback.Error(
                "Please complete all 7 tasks before submitting."
            )
            return
        }

        viewModelScope.launch {
            repository.completeTaskCycleAndSubmitForm(submission)
                .onSuccess { awarded ->
                    _selectedTaskAnswers.value = emptyMap()
                    persistTaskAnswers(emptyMap())

                    _cycleFeedback.value = UiActionFeedback.Success(
                        "Transfer Successful! ${com.example.data.model.formatUsd(awarded)} added to your Available Balance."
                    )
                }
                .onFailure { err ->
                    _cycleFeedback.value = UiActionFeedback.Error(
                        err.message ?: "Unable to submit demo form."
                    )
                }
        }
    }

    fun clearCycleFeedback() {
        _cycleFeedback.value = UiActionFeedback.Idle
    }

    fun submitWithdrawalRequest(
        amountCoins: Int,
        upiMobileNumber: String
    ) {
        viewModelScope.launch {
            repository.submitDemoWithdrawal(
                amountCoins,
                upiMobileNumber.trim()
            ).onSuccess { tx ->
                _withdrawalFeedback.value = UiActionFeedback.Success(
                    "Request ${tx.id} submitted for ${com.example.data.model.formatUsd(tx.amountCoins)}. Status: Pending review."
                )
            }.onFailure { err ->
                _withdrawalFeedback.value = UiActionFeedback.Error(
                    err.message ?: "Unable to submit demo withdrawal request."
                )
            }
        }
    }

    fun clearWithdrawalFeedback() {
        _withdrawalFeedback.value = UiActionFeedback.Idle
    }

    fun submitContactInquiry(inquiry: ContactInquiry) {
        viewModelScope.launch {
            repository.submitContactInquiry(inquiry)
                .onSuccess { ticketId ->
                    _contactFeedback.value = UiActionFeedback.Success(
                        "Your message has been received ($ticketId). Thank you for contacting QUICK WIN!"
                    )
                }
                .onFailure { err ->
                    _contactFeedback.value = UiActionFeedback.Error(
                        err.message ?: "Could not send your message. Please try again."
                    )
                }
        }
    }

    fun clearContactFeedback() {
        _contactFeedback.value = UiActionFeedback.Idle
    }

    fun toggleSampleTransactions(enabled: Boolean) {
        repository.toggleSampleDemoTransactions(enabled)
    }

    fun resetDemoWallet() {
        repository.resetDemoWallet()
    }

    companion object {
        val Factory: ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {

                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(
                    modelClass: Class<T>
                ): T {
                    return QuickWinViewModel(
                        DemoQuickWinRepository()
                    ) as T
                }
            }
    }
}
