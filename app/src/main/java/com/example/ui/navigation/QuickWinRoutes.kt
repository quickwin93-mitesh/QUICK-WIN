package com.example.ui.navigation

object QuickWinRoutes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val TASK_PATTERN = "task/{stepNumber}"
    const val CUSTOMER_FORM = "customer_form"
    const val WALLET = "wallet"
    const val TRANSACTION_HISTORY = "transaction_history"
    const val WITHDRAWAL = "withdrawal"
    const val TERMS = "terms"
    const val CONTACT = "contact"

    fun taskRoute(stepNumber: Int): String = "task/$stepNumber"
}
