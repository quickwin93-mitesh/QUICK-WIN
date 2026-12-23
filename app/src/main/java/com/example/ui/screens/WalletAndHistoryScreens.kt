package com.example.ui.screens

import com.example.ui.state.QuickWinLanguage

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.DemoTransaction
import com.example.data.model.QuickWinConstants
import com.example.data.model.TransactionType
import com.example.ui.components.DemoPrototypeBanner
import com.example.ui.components.EmeraldPrimaryButton
import com.example.ui.components.NavySecondaryButton
import com.example.ui.components.QuickWinBackTopBar
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberDemo
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyElevated
import com.example.ui.theme.NavySurface
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SlateLight
import com.example.ui.theme.SlateMuted

@Composable
fun WalletScreen(
    walletCoins: Int,
    pendingCents: Int = 0,
    completedCycles: Int,
    recentTransactions: List<DemoTransaction>,
    onWithdrawalClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onResetDemoWallet: () -> Unit,
    onBackClick: () -> Unit
) {
    Scaffold(
        containerColor = NavyDeep,
        topBar = {
            QuickWinBackTopBar(
                title = QuickWinLanguage.text("Dollar Wallet"),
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
                Text(
                    text = QuickWinLanguage.text("Rewards move to Available Balance only after all 7 tasks and Submit are completed."),
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateLight
                )

                // Balance Banner Card
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.5f)),
                    color = NavyCard,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_wallet_banner),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            alpha = 0.45f,
                            modifier = Modifier.matchParentSize()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            NavyDeep.copy(alpha = 0.85f),
                                            NavyCard.copy(alpha = 0.78f)
                                        )
                                    )
                                )
                        )
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldContainer)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MonetizationOn,
                                    contentDescription = null,
                                    tint = EmeraldGlow,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = QuickWinLanguage.text("AVAILABLE BALANCE"),
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldGlow
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = com.example.data.model.formatUsd(walletCoins),
                                style = MaterialTheme.typography.displayLarge,
                                color = PureWhite,
                                modifier = Modifier.testTag("wallet_screen_balance")
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = QuickWinLanguage.text("Minimum: ${com.example.data.model.formatUsd(QuickWinConstants.MIN_WITHDRAWAL_COINS)} • Maximum: ${com.example.data.model.formatUsd(QuickWinConstants.MAX_WITHDRAWAL_COINS)}"),
                                style = MaterialTheme.typography.bodyMedium,
                                color = SlateLight,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                WalletStatCard(
                    label = QuickWinLanguage.text("Pending Rewards"),
                    value = com.example.data.model.formatUsd(pendingCents),
                    modifier = Modifier.fillMaxWidth()
                )

                // Stats Row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    WalletStatCard(
                        label = QuickWinLanguage.text("Cycles Completed"),
                        value = "$completedCycles",
                        modifier = Modifier.weight(1f)
                    )
                    WalletStatCard(
                        label = QuickWinLanguage.text("Ledger Entries"),
                        value = "${recentTransactions.size}",
                        modifier = Modifier.weight(1f)
                    )
                }

                EmeraldPrimaryButton(
                    text = QuickWinLanguage.text("Withdrawal Request"),
                    onClick = onWithdrawalClick,
                    icon = Icons.Rounded.AccountBalanceWallet,
                    testTag = "wallet_withdrawal_button"
                )

                NavySecondaryButton(
                    text = QuickWinLanguage.text("View Transaction History"),
                    onClick = onHistoryClick,
                    icon = Icons.Rounded.History,
                    testTag = "wallet_history_button"
                )

                if (walletCoins > 0 || recentTransactions.isNotEmpty()) {
                    NavySecondaryButton(
                        text = QuickWinLanguage.text("Reset Test Wallet"),
                        onClick = onResetDemoWallet,
                        icon = Icons.Rounded.RestartAlt,
                        testTag = "wallet_reset_button"
                    )
                }

                if (recentTransactions.isNotEmpty()) {
                    Text(
                        text = QuickWinLanguage.text("Recent Activity"),
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite
                    )
                    recentTransactions.take(3).forEach { tx ->
                        TransactionItemCard(transaction = tx)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun WalletStatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = NavyCard,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, NavyBorder),
        modifier = modifier
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = SlateLight
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = EmeraldGlow,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private enum class HistoryFilter(val label: String) {
    ALL("All"),
    EARNED("Earned"),
    WITHDRAWAL("Withdrawals")
}

@Composable
fun TransactionHistoryScreen(
    transactions: List<DemoTransaction>,
    sampleDataLoaded: Boolean,
    onToggleSampleData: (Boolean) -> Unit,
    onBackClick: () -> Unit
) {
    var selectedFilter by remember { mutableStateOf(HistoryFilter.ALL) }

    val filteredTransactions = remember(transactions, selectedFilter) {
        when (selectedFilter) {
            HistoryFilter.ALL -> transactions
            HistoryFilter.EARNED -> transactions.filter { it.type == TransactionType.EARNED }
            HistoryFilter.WITHDRAWAL -> transactions.filter { it.type == TransactionType.WITHDRAWAL }
        }
    }

    Scaffold(
        containerColor = NavyDeep,
        topBar = {
            QuickWinBackTopBar(
                title = QuickWinLanguage.text("Transaction History"),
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
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .align(Alignment.TopCenter)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = QuickWinLanguage.text("Dollar transaction ledger • All amounts are shown in USD."),
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateLight
                    )

                    // Toggle sample demo entries for immediate preview
                    Surface(
                        color = NavyCard,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, NavyBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = QuickWinLanguage.text("Preview Sample Entries"),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PureWhite
                                )
                                Text(
                                    text = QuickWinLanguage.text("Populate illustrative demo records"),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SlateLight
                                )
                            }
                            Switch(
                                checked = sampleDataLoaded,
                                onCheckedChange = onToggleSampleData,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = NavyDeep,
                                    checkedTrackColor = EmeraldPrimary,
                                    uncheckedThumbColor = SlateLight,
                                    uncheckedTrackColor = NavyElevated
                                ),
                                modifier = Modifier.testTag("toggle_sample_transactions")
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        HistoryFilter.entries.forEach { filter ->
                            val selected = selectedFilter == filter
                            FilterChip(
                                selected = selected,
                                onClick = { selectedFilter = filter },
                                label = { Text(filter.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = NavyCard,
                                    labelColor = SlateLight,
                                    selectedContainerColor = EmeraldContainer,
                                    selectedLabelColor = EmeraldGlow
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = NavyBorder,
                                    selectedBorderColor = EmeraldPrimary
                                )
                            )
                        }
                    }
                }

                if (filteredTransactions.isEmpty()) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp)
                    ) {
                        Surface(
                            color = NavyCard,
                            shape = RoundedCornerShape(22.dp),
                            border = BorderStroke(1.dp, NavyBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.History,
                                    contentDescription = null,
                                    tint = EmeraldGlow,
                                    modifier = Modifier.size(44.dp)
                                )
                                Text(
                                    text = QuickWinLanguage.text("No Transactions Yet"),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = PureWhite,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = QuickWinLanguage.text("Complete Tasks 1 to 7 and submit the cycle to see your available reward here."),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SlateLight,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filteredTransactions, key = { it.id }) { tx ->
                            TransactionItemCard(transaction = tx)
                        }
                        item { Spacer(modifier = Modifier.height(16.dp)) }
                    }
                }
            }
        }
    }
}

@Composable
fun TransactionItemCard(
    transaction: DemoTransaction
) {
    val isEarned = transaction.type == TransactionType.EARNED
    Surface(
        color = NavyCard,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, NavyBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(14.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isEarned) EmeraldContainer else AmberContainer)
            ) {
                Icon(
                    imageVector = if (isEarned) Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward,
                    contentDescription = null,
                    tint = if (isEarned) EmeraldGlow else AmberDemo,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = transaction.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = PureWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = transaction.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SlateLight,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = transaction.timestampLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = SlateMuted
                    )
                    Surface(
                        color = NavyElevated,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = transaction.status.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isEarned) EmeraldGlow else AmberDemo,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = (if (isEarned) "+" else "-") + com.example.data.model.formatUsd(transaction.amountCoins),
                style = MaterialTheme.typography.titleLarge,
                color = if (isEarned) EmeraldGlow else AmberDemo,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
