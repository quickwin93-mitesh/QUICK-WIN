package com.example.ui.navigation

import android.app.Activity
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import com.example.ui.components.QuickWinAdManager

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.model.QuickWinConstants
import com.example.QuickWinLocalStore
import com.example.ui.screens.ContactUsScreen
import com.example.ui.screens.CustomerDetailsFormScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.RegistrationScreen
import com.example.ui.screens.SequentialTaskScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.TermsAndConditionsScreen
import com.example.ui.screens.TransactionHistoryScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.screens.WithdrawalScreen
import com.example.ui.state.QuickWinViewModel

@Composable
fun QuickWinNavHost(
    navController: NavHostController = rememberNavController(),
    viewModel: QuickWinViewModel = viewModel(factory = QuickWinViewModel.Factory),
    startDestination: String = QuickWinRoutes.SPLASH
) {
    val activity = LocalContext.current as? Activity
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val walletCoins by viewModel.walletCoins.collectAsStateWithLifecycle()
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val completedCycles by viewModel.completedCycles.collectAsStateWithLifecycle()
    val sampleDataLoaded by viewModel.sampleDataLoaded.collectAsStateWithLifecycle()
    val selectedTaskAnswers by viewModel.selectedTaskAnswers.collectAsStateWithLifecycle()
    val cycleFeedback by viewModel.cycleFeedback.collectAsStateWithLifecycle()
    val withdrawalFeedback by viewModel.withdrawalFeedback.collectAsStateWithLifecycle()
    val contactFeedback by viewModel.contactFeedback.collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(QuickWinRoutes.SPLASH) {
            SplashScreen(
                onSplashFinished = {
                    navController.navigate(QuickWinRoutes.LOGIN) {
                        popUpTo(QuickWinRoutes.SPLASH) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(QuickWinRoutes.LOGIN) {
            LoginScreen(
                onLoginSuccess = { mobile ->
                    viewModel.loginUser(mobile) {
                        navController.navigate(QuickWinRoutes.HOME) {
                            popUpTo(QuickWinRoutes.LOGIN) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(QuickWinRoutes.REGISTER) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(QuickWinRoutes.REGISTER) {
            RegistrationScreen(
                onRegisterSuccess = { fullName, mobile, address, pinCode, upiMobile ->
                    viewModel.registerUser(
                        fullName = fullName,
                        mobileNumber = mobile,
                        address = address,
                        pinCode = pinCode,
                        upiMobileNumber = upiMobile
                    ) {
                        navController.navigate(QuickWinRoutes.HOME) {
                            popUpTo(QuickWinRoutes.LOGIN) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }

        composable(QuickWinRoutes.HOME) {
            HomeScreen(
                user = currentUser,
                walletCoins = walletCoins,
                completedCycles = completedCycles,
                onStartTasksClick = {
                    val startTaskOne = {
                        runCatching {
                            val nextTask = (selectedTaskAnswers.size + 1).coerceIn(1, QuickWinConstants.TOTAL_TASKS)
                            val destination = if (selectedTaskAnswers.size >= QuickWinConstants.TOTAL_TASKS) {
                                QuickWinRoutes.CUSTOMER_FORM
                            } else {
                                QuickWinRoutes.taskRoute(nextTask)
                            }
                            if (selectedTaskAnswers.isEmpty()) viewModel.resetTaskSession()
                            navController.navigate(destination) {
                                launchSingleTop = true
                            }
                        }.onFailure { error ->
                            android.util.Log.e("QuickWinFlow", "Unable to resume task progress", error)
                        }
                        Unit
                    }
                    if (activity != null) {
                        QuickWinAdManager.showGoAds(activity) { shown ->
                            if (shown) startTaskOne() else Toast.makeText(activity, "Ads are not available. Please tap GO again.", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        startTaskOne()
                    }
                },
                onOpenWalletClick = {
                    navController.navigate(QuickWinRoutes.WALLET)
                },
                onNavigateRoute = { route ->
                    navController.navigate(route) {
                        launchSingleTop = true
                    }
                },
                onLogout = {
                    viewModel.logout {
                        navController.navigate(QuickWinRoutes.LOGIN) {
                            popUpTo(QuickWinRoutes.HOME) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                }
            )
        }

        composable(
            route = QuickWinRoutes.TASK_PATTERN,
            arguments = listOf(navArgument("stepNumber") { type = NavType.IntType })
        ) { backStackEntry ->
            val stepNumber = (backStackEntry.arguments?.getInt("stepNumber") ?: 1)
                .coerceIn(1, QuickWinConstants.TOTAL_TASKS)
            val task = viewModel.tasks[stepNumber - 1]
            var completedTaskAds by rememberSaveable(stepNumber, completedCycles) { mutableStateOf(QuickWinLocalStore.preferences()?.getInt("task_${completedCycles}_${stepNumber}_ads_v2", 0) ?: 0) }
            var taskAdLoading by rememberSaveable(stepNumber) { mutableStateOf(false) }
            val startSingleTaskAd: (Int) -> Unit = { adIndex ->
                if (adIndex == completedTaskAds && completedTaskAds < 3 && !taskAdLoading && activity != null) {
                    taskAdLoading = true
                    // Each WATCH AD button requests exactly ONE Unity ad.
                    // After ad 1/video 1, ad 2/video 2, and ad 3, the UI gates
                    // the next step on the matching ad completion and video timer.
                    val showTaskAd: ((Boolean) -> Unit) -> Unit = { callback ->
                        if (adIndex == 1) QuickWinAdManager.showTaskRewardedInterstitial(activity, callback)
                        else QuickWinAdManager.showTaskRewardedVideo(activity, callback)
                    }
                    showTaskAd { shown ->
                        activity.runOnUiThread {
                            taskAdLoading = false
                            if (shown && adIndex == completedTaskAds) {
                                completedTaskAds = (adIndex + 1).coerceAtMost(3)
                                QuickWinLocalStore.preferences()?.edit()?.putInt("task_${completedCycles}_${stepNumber}_ads_v2", completedTaskAds)?.apply()
                                android.util.Log.i("QuickWinFlow", "Task $stepNumber ad ${adIndex + 1}/3 marked complete")
                            } else if (!shown) {
                                android.util.Log.w("QuickWinFlow", "Task $stepNumber ad ${adIndex + 1}/3 not completed; keeping step locked")
                                Toast.makeText(activity, "Ad ${adIndex + 1} of 3 was not completed. Please retry this ad.", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
            }
            SequentialTaskScreen(
                task = task,
                cycleNumber = completedCycles,
                walletBalanceCents = walletCoins,
                pendingRewardCents = selectedTaskAnswers.size,
                selectedOption = selectedTaskAnswers[stepNumber],
                onSelectOption = { option ->
                    viewModel.selectTaskOption(stepNumber, option)
                },
                completedTaskAds = completedTaskAds,
                taskAdLoading = taskAdLoading,
                onStartTaskAd = startSingleTaskAd,
                onNextClick = {
                    val continueToNext = {
                        task.options.firstOrNull()?.let { option ->
                            viewModel.selectTaskOption(stepNumber, option)
                        }
                        if (stepNumber < QuickWinConstants.TOTAL_TASKS) {
                            navController.navigate(QuickWinRoutes.taskRoute(stepNumber + 1))
                        } else {
                            navController.navigate(QuickWinRoutes.CUSTOMER_FORM)
                        }
                    }
                    if (completedTaskAds == 3) continueToNext()
                },
                onMenuNavigate = { route ->
                    navController.navigate(route) { launchSingleTop = true }
                }
            )
        }

        composable(QuickWinRoutes.CUSTOMER_FORM) {
            CustomerDetailsFormScreen(
                user = currentUser,
                feedback = cycleFeedback,
                onSubmitForm = { submission, onAdsReady ->
                    if (activity != null) {
                        QuickWinAdManager.showSingleTaskAd(activity) { shown ->
                            if (shown) {
                                viewModel.submitCustomerDetails(submission)
                                onAdsReady(true)
                            } else {
                                onAdsReady(false)
                                Toast.makeText(activity, "Submit ad was not completed. Please try again.", Toast.LENGTH_LONG).show()
                            }
                        }
                    } else {
                        onAdsReady(false)
                    }
                },
                onCycleCompleted = {
                    viewModel.resetTaskSession()
                    navController.navigate(QuickWinRoutes.taskRoute(1)) {
                        popUpTo(QuickWinRoutes.HOME) { inclusive = false }
                        launchSingleTop = true
                    }
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(QuickWinRoutes.WALLET) {
            WalletScreen(
                walletCoins = walletCoins,
                pendingCents = selectedTaskAnswers.size,
                completedCycles = completedCycles,
                recentTransactions = transactions,
                onWithdrawalClick = {
                    navController.navigate(QuickWinRoutes.WITHDRAWAL)
                },
                onHistoryClick = {
                    navController.navigate(QuickWinRoutes.TRANSACTION_HISTORY)
                },
                onResetDemoWallet = {
                    viewModel.resetDemoWallet()
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(QuickWinRoutes.TRANSACTION_HISTORY) {
            TransactionHistoryScreen(
                transactions = transactions,
                sampleDataLoaded = sampleDataLoaded,
                onToggleSampleData = { enabled ->
                    viewModel.toggleSampleTransactions(enabled)
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(QuickWinRoutes.WITHDRAWAL) {
            WithdrawalScreen(
                user = currentUser,
                walletCoins = walletCoins,
                feedback = withdrawalFeedback,
                onSubmitWithdrawal = { amount, upi ->
                    viewModel.submitWithdrawalRequest(amount, upi)
                },
                onClearFeedback = {
                    viewModel.clearWithdrawalFeedback()
                },
                onNavigateToHistory = {
                    navController.navigate(QuickWinRoutes.TRANSACTION_HISTORY) {
                        launchSingleTop = true
                    }
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(QuickWinRoutes.TERMS) {
            TermsAndConditionsScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(QuickWinRoutes.CONTACT) {
            ContactUsScreen(
                user = currentUser,
                feedback = contactFeedback,
                onSubmitInquiry = { inquiry ->
                    viewModel.submitContactInquiry(inquiry)
                },
                onClearFeedback = {
                    viewModel.clearContactFeedback()
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}
