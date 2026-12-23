package com.example.ui.screens

import com.example.ui.state.QuickWinLanguage

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.QuickWinConstants
import com.example.data.model.UserProfile
import com.example.ui.components.DemoPrototypeBanner
import com.example.ui.components.EmeraldPrimaryButton
import com.example.ui.components.NavyTextField
import com.example.ui.components.QuickWinBackTopBar
import com.example.ui.state.UiActionFeedback
import com.example.ui.theme.CoralError
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavySurface
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SlateLight

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WithdrawalScreen(
    user: UserProfile?,
    walletCoins: Int,
    feedback: UiActionFeedback,
    onSubmitWithdrawal: (amountCoins: Int, upiMobileNumber: String) -> Unit,
    onClearFeedback: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onBackClick: () -> Unit
) {
    var coinsInput by rememberSaveable { mutableStateOf("") }
    var upiMobile by rememberSaveable { mutableStateOf(user?.upiMobileNumber.orEmpty()) }
    var amountError by remember { mutableStateOf<String?>(null) }
    var upiError by remember { mutableStateOf<String?>(null) }

    val presetAmounts = listOf("20", "25", "50", "75", "100")

    fun attemptSubmit() {
        val parsedAmount = coinsInput.toBigDecimalOrNull()?.let { runCatching { it.movePointRight(2).intValueExact() }.getOrNull() }
        val cleanUpi = upiMobile.filter { it.isDigit() }

        amountError = when {
            parsedAmount == null -> "Enter a valid dollar amount (example: 20.00)"
            parsedAmount < QuickWinConstants.MIN_WITHDRAWAL_COINS ->
                "Minimum withdrawal request is ${com.example.data.model.formatUsd(QuickWinConstants.MIN_WITHDRAWAL_COINS)}"
            parsedAmount > QuickWinConstants.MAX_WITHDRAWAL_COINS ->
                "Maximum withdrawal request is ${com.example.data.model.formatUsd(QuickWinConstants.MAX_WITHDRAWAL_COINS)}"
            parsedAmount > walletCoins ->
                "Insufficient Available Balance (${com.example.data.model.formatUsd(walletCoins)})"
            else -> null
        }

        upiError = if (cleanUpi.length != 10) {
            "Enter a valid 10-digit UPI mobile number"
        } else {
            null
        }

        if (amountError == null && upiError == null && parsedAmount != null) {
            onSubmitWithdrawal(parsedAmount, cleanUpi)
            coinsInput = ""
        }
    }

    if (feedback is UiActionFeedback.Success) {
        AlertDialog(
            onDismissRequest = onClearFeedback,
            containerColor = NavyCard,
            titleContentColor = PureWhite,
            textContentColor = SlateLight,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = EmeraldGlow,
                    modifier = Modifier.size(40.dp)
                )
            },
            title = {
                Text(
                    text = QuickWinLanguage.text("Withdrawal Request Submitted"),
                    style = MaterialTheme.typography.headlineMedium
                )
            },
            text = {
                Text(
                    text = QuickWinLanguage.text("${feedback.message}\n\nRequests are subject to manual review."),
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearFeedback()
                        onNavigateToHistory()
                    },
                    modifier = Modifier.testTag("withdrawal_view_history_button")
                ) {
                    Text(QuickWinLanguage.text("View History"), color = EmeraldGlow, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = onClearFeedback) {
                    Text(QuickWinLanguage.text("Done"), color = PureWhite)
                }
            }
        )
    }

    Scaffold(
        containerColor = NavyDeep,
        topBar = {
            QuickWinBackTopBar(
                title = QuickWinLanguage.text("Withdrawal Request"),
                onBackClick = onBackClick,
                badgeText = "USD"
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(NavyDeep, NavySurface)))
                .padding(innerPadding)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 14.dp)
                    .widthIn(max = 600.dp)
                    .align(Alignment.TopCenter)
            ) {
                // Balance + Min/Max Limits Card
                Surface(
                    color = NavyCard,
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(18.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Text(
                                    text = QuickWinLanguage.text("Available Balance"),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SlateLight
                                )
                                Text(
                                    text = com.example.data.model.formatUsd(walletCoins),
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.testTag("withdrawal_balance_text")
                                )
                            }
                            Surface(
                                color = EmeraldContainer,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = QuickWinLanguage.text("USD"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldGlow,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            LimitPill(
                                title = QuickWinLanguage.text("Minimum"),
                                value = com.example.data.model.formatUsd(QuickWinConstants.MIN_WITHDRAWAL_COINS),
                                modifier = Modifier.weight(1f)
                            )
                            LimitPill(
                                title = QuickWinLanguage.text("Maximum"),
                                value = com.example.data.model.formatUsd(QuickWinConstants.MAX_WITHDRAWAL_COINS),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Request Form Card
                Surface(
                    color = NavyCard,
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, NavyBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.padding(18.dp)
                    ) {
                        Text(
                            text = QuickWinLanguage.text("Withdrawal Details"),
                            style = MaterialTheme.typography.titleLarge,
                            color = PureWhite
                        )

                        NavyTextField(
                            value = coinsInput,
                            onValueChange = { input ->
                                coinsInput = input.filter { it.isDigit() || it == '.' }.take(6)
                                amountError = null
                            },
                            label = QuickWinLanguage.text("Withdrawal Amount ($20 - $100)"),
                            placeholder = QuickWinLanguage.text("Enter amount, e.g. 20.00"),
                            leadingIcon = Icons.Rounded.MonetizationOn,
                            errorText = amountError,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Decimal,
                                imeAction = ImeAction.Next
                            ),
                            testTag = "withdrawal_amount_input"
                        )

                        Text(
                            text = QuickWinLanguage.text("Quick Select ($)"),
                            style = MaterialTheme.typography.labelMedium,
                            color = SlateLight
                        )

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            presetAmounts.forEach { preset ->
                                val selected = coinsInput == preset.toString()
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        coinsInput = preset.toString()
                                        amountError = null
                                    },
                                    label = { Text(QuickWinLanguage.text("\$preset")) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = NavySurface,
                                        labelColor = SlateLight,
                                        selectedContainerColor = EmeraldContainer,
                                        selectedLabelColor = EmeraldGlow
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = selected,
                                        borderColor = NavyBorder,
                                        selectedBorderColor = EmeraldPrimary
                                    ),
                                    modifier = Modifier.testTag("preset_coins_$preset")
                                )
                            }
                        }

                        NavyTextField(
                            value = upiMobile,
                            onValueChange = { input ->
                                upiMobile = input.filter { it.isDigit() }.take(10)
                                upiError = null
                            },
                            label = QuickWinLanguage.text("UPI Mobile Number"),
                            placeholder = QuickWinLanguage.text("10-digit UPI mobile number"),
                            leadingIcon = Icons.Rounded.PhoneAndroid,
                            errorText = upiError,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Phone,
                                imeAction = ImeAction.Done
                            ),
                            testTag = "withdrawal_upi_input"
                        )

                        if (feedback is UiActionFeedback.Error) {
                            Text(
                                text = feedback.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = CoralError
                            )
                        }

                        if (walletCoins < QuickWinConstants.MIN_WITHDRAWAL_COINS) {
                            Text(
                                text = QuickWinLanguage.text("Complete all 7 tasks and submit the cycle to earn $0.07. Only one withdrawal request is allowed per calendar day."),
                                style = MaterialTheme.typography.bodyMedium,
                                color = EmeraldGlow
                            )
                        }

                        EmeraldPrimaryButton(
                            text = QuickWinLanguage.text("Submit Withdrawal Request"),
                            onClick = ::attemptSubmit,
                            icon = Icons.Rounded.AccountBalanceWallet,
                            testTag = "withdrawal_submit_button"
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun LimitPill(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = NavySurface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, NavyBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = SlateLight
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = EmeraldGlow,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
