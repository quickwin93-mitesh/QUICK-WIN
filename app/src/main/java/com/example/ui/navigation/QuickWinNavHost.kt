package com.example.ui.navigation

import android.app.Activity
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import com.example.ui.components.QuickWinAdManager

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.model.QuickWinConstants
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
                        val enterHome = {
                            navController.navigate(QuickWinRoutes.HOME) {
                                popUpTo(QuickWinRoutes.LOGIN) { inclusive = true }
                                launchSingleTop = true
                            }
                            Unit
                        }
                        if (activity != null) {
                            QuickWinAdManager.showLoginAd(activity) { shown ->
                                if (shown) {
                                    enterHome()
                                } else {
                                    Toast.makeText(activity, "Unity ad is unavailable. Please try again.", Toast.LENGTH_SHORT).show()
                                }
                            }
                        } else {
                            enterHome()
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
                        val enterHome = {
                            navController.navigate(QuickWinRoutes.HOME) {
                                popUpTo(QuickWinRoutes.LOGIN) { inclusive = true }
                                launchSingleTop = true
                            }
                            Unit
                        }
                        if (activity != null) {
                            QuickWinAdManager.showLoginAd(activity) { shown ->
                                if (shown) {
                                    enterHome()
                                } else {
                                    Toast.makeText(activity, "Account created, but the Unity ad was unavailable. Please log in and try again.", Toast.LENGTH_LONG).show()
                                    navController.navigate(QuickWinRoutes.LOGIN) {
                                        popUpTo(QuickWinRoutes.REGISTER) { inclusive = true }
                                        launchSingleTop = true
                                    }
                                }
                            }
                        } else {
                            enterHome()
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
                            viewModel.resetTaskSession()
                            navController.navigate(QuickWinRoutes.taskRoute(1)) {
                                launchSingleTop = true
                            }
                        }.onFailure { error ->
                            android.util.Log.e("QuickWinFlow", "Unable to open Task 1", error)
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
            var transitionAdsCompleted by rememberSaveable(stepNumber) { mutableStateOf(false) }
            var transitionAdsLoading by rememberSaveable(stepNumber) { mutableStateOf(false) }
            val startTaskAds = {
                if (!transitionAdsCompleted && !transitionAdsLoading) {
                    if (activity != null) {
                        transitionAdsLoading = true
                        QuickWinAdManager.showTaskTransitionAds(activity) { shown ->
                            transitionAdsLoading = false
                            transitionAdsCompleted = shown
                            if (!shown) Toast.makeText(activity, "3 Unity ads could not be completed. Please retry.", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Toast.makeText(context, "Ads require an active app session. Please try again.", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            SequentialTaskScreen(
                task = task,
                selectedOption = selectedTaskAnswers[stepNumber],
                onSelectOption = { option ->
                    viewModel.selectTaskOption(stepNumber, option)
                },
                onPreviousClick = {
                    navController.popBackStack()
                },
                transitionAdsCompleted = transitionAdsCompleted,
                transitionAdsLoading = transitionAdsLoading,
                onRetryTransitionAds = startTaskAds,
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
                    if (transitionAdsCompleted) continueToNext()
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(QuickWinRoutes.CUSTOMER_FORM) {
            CustomerDetailsFormScreen(
                user = currentUser,
                feedback = cycleFeedback,
                onSubmitForm = { submission, onAdsReady ->
                    val submitAfterAds = {
                        viewModel.submitCustomerDetails(submission)
                        onAdsReady(true)
                        Unit
                    }
                    if (activity != null) {
                        QuickWinAdManager.showSubmitAds(activity) { shown ->
                            if (shown) {
                                submitAfterAds()
                            } else {
                                onAdsReady(false)
                                Toast.makeText(activity, "Submit ads are not available. Please try again.", Toast.LENGTH_SHORT).show()
                            }
                        }
                    } else {
                        submitAfterAds()
                    }
                },
                onCycleCompleted = {
                    if (activity != null) {
                        QuickWinAdManager.showTaskTransitionAds(activity) { shown ->
                            if (shown) {
                                viewModel.resetTaskSession()
                                navController.navigate(QuickWinRoutes.taskRoute(1)) {
                                    popUpTo(QuickWinRoutes.HOME) { inclusive = false }
                                    launchSingleTop = true
                                }
                            } else {
                                Toast.makeText(activity, "The next cycle needs 3 completed Unity ads. Please tap Start Next Cycle again.", Toast.LENGTH_LONG).show()
                            }
                        }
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
