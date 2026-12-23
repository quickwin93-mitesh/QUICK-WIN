package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import android.speech.tts.TextToSpeech
import java.util.Locale
import com.example.data.model.QuickWinConstants
import com.example.data.model.UserProfile
import com.example.ui.components.DemoPrototypeBanner
import com.example.ui.components.QuickWinDrawerContent
import com.example.ui.navigation.QuickWinRoutes
import com.example.ui.state.QuickWinLanguage
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyElevated
import com.example.ui.theme.NavySurface
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SlateLight
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    user: UserProfile?,
    walletCoins: Int,
    completedCycles: Int,
    onStartTasksClick: () -> Unit,
    onOpenWalletClick: () -> Unit,
    onNavigateRoute: (String) -> Unit,
    onLogout: () -> Unit
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val welcomeName = user?.fullName?.trim()?.takeIf { it.isNotBlank() } ?: "Member"

    DisposableEffect(welcomeName) {
        lateinit var speaker: TextToSpeech
        speaker = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                speaker.language = Locale.US
                speaker.setSpeechRate(0.94f)
                speaker.speak("Hello, " + welcomeName + "! Welcome to QUICK WIN. Your Effort Has a Value.", TextToSpeech.QUEUE_FLUSH, null, "quick_win_home_welcome")
            }
        }
        onDispose { speaker.stop(); speaker.shutdown() }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            QuickWinDrawerContent(
                user = user,
                walletCoins = walletCoins,
                currentRoute = QuickWinRoutes.HOME,
                onNavigate = { route ->
                    scope.launch { drawerState.close() }
                    if (route != QuickWinRoutes.HOME) {
                        onNavigateRoute(route)
                    }
                },
                onLogout = {
                    scope.launch { drawerState.close() }
                    onLogout()
                }
            )
        }
    ) {
        Scaffold(
            containerColor = NavyDeep,
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = QuickWinLanguage.text("QUICK"),
                                style = MaterialTheme.typography.titleLarge,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = QuickWinLanguage.text("WIN"),
                                style = MaterialTheme.typography.titleLarge,
                                color = EmeraldPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = { scope.launch { drawerState.open() } },
                            modifier = Modifier.testTag("hamburger_menu_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Menu,
                                contentDescription = "Open navigation menu",
                                tint = PureWhite
                            )
                        }
                    },
                    actions = {
                        Surface(
                            onClick = onOpenWalletClick,
                            color = EmeraldContainer,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .padding(end = 12.dp)
                                .testTag("topbar_wallet_chip")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MonetizationOn,
                                    contentDescription = "Demo coins",
                                    tint = EmeraldGlow,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = com.example.data.model.formatUsd(walletCoins),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = NavyDeep,
                        titleContentColor = PureWhite
                    )
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(NavyDeep, NavySurface, NavyDeep)))
                    .padding(innerPadding)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp, vertical = 14.dp)
                        .widthIn(max = 600.dp)
                        .align(Alignment.TopCenter)
                ) {
                    // Greeting Row
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "${QuickWinLanguage.text("Hello")}, ${user?.fullName ?: "Member"}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = PureWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = QuickWinLanguage.text("Your Effort Has a Value."),
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = androidx.compose.ui.text.font.FontFamily.Serif, fontStyle = FontStyle.Italic),
                            color = EmeraldGlow
                        )
                        Text(
                            text = QuickWinLanguage.text("Ready to complete your 7-task QUICK WIN cycle?"),
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateLight
                        )
                    }

                    DemoPrototypeBanner()

                    // Wallet Hero Card (showing 0 Coins for new users)
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.45f)),
                        color = NavyCard,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .clickable(onClick = onOpenWalletClick)
                            .testTag("home_wallet_card")
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Image(
                                painter = painterResource(id = R.drawable.img_wallet_banner),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                alpha = 0.42f,
                                modifier = Modifier.matchParentSize()
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                NavyDeep.copy(alpha = 0.88f),
                                                NavyCard.copy(alpha = 0.65f)
                                            )
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = QuickWinLanguage.text("WALLET BALANCE"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmeraldGlow
                                    )
                                    Surface(
                                        color = EmeraldContainer.copy(alpha = 0.9f),
                                        shape = RoundedCornerShape(50),
                                        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.5f))
                                    ) {
                                        Text(
                                            text = QuickWinLanguage.text(if (walletCoins == 0) "NEW USER" else "AVAILABLE BALANCE"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EmeraldGlow,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    verticalAlignment = Alignment.Bottom,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = com.example.data.model.formatUsd(walletCoins),
                                        style = MaterialTheme.typography.displaySmall,
                                        color = PureWhite,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.testTag("wallet_balance_text")
                                    )
                                }

                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = QuickWinLanguage.text("Tap to view your Dollar Wallet and transaction history"),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SlateLight
                                )

                                Spacer(modifier = Modifier.height(14.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = QuickWinLanguage.text("Completed Cycles: $completedCycles"),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = PureWhite
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = QuickWinLanguage.text("Open Wallet"),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = EmeraldGlow
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                            contentDescription = null,
                                            tint = EmeraldGlow,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Prominent GO Action Card
                    Surface(
                        color = NavyCard,
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, NavyBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(22.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Bolt,
                                    contentDescription = null,
                                    tint = EmeraldGlow
                                )
                                Text(
                                    text = QuickWinLanguage.text("7-Task Challenge"),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = PureWhite
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = QuickWinLanguage.text("Complete all 7 tasks and submit to earn $0.07."),
                                style = MaterialTheme.typography.bodyMedium,
                                color = SlateLight
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                            // Mini 7-step preview pills
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                for (step in 1..7) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(28.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(NavyElevated)
                                            .border(1.dp, NavyBorder, RoundedCornerShape(8.dp))
                                    ) {
                                        Text(
                                            text = QuickWinLanguage.text("T$step"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EmeraldGlow
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            // Prominent GO Button
                            Button(
                                onClick = onStartTasksClick,
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EmeraldPrimary,
                                    contentColor = NavyDeep
                                ),
                                elevation = ButtonDefaults.buttonElevation(
                                    defaultElevation = 8.dp,
                                    pressedElevation = 2.dp
                                ),
                                contentPadding = PaddingValues(0.dp),
                                modifier = Modifier
                                    .size(116.dp)
                                    .border(4.dp, EmeraldBright.copy(alpha = 0.45f), CircleShape)
                                    .testTag("go_button")
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        tint = NavyDeep,
                                        modifier = Modifier.size(30.dp)
                                    )
                                    Text(
                                        text = QuickWinLanguage.text("GO"),
                                        style = MaterialTheme.typography.headlineLarge,
                                        color = NavyDeep,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = QuickWinLanguage.text("Tap GO to resume your unfinished task or start Task 1 of a new cycle."),
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldGlow
                            )
                        }
                    }

                    // Quick Navigation Cards
                    Text(
                        text = QuickWinLanguage.text("Quick Access"),
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        QuickAccessTile(
                            title = QuickWinLanguage.text("Withdrawal Request"),
                            subtitle = "$20 - $100",
                            icon = Icons.Rounded.AccountBalanceWallet,
                            onClick = { onNavigateRoute(QuickWinRoutes.WITHDRAWAL) },
                            testTag = "quick_withdrawal_tile",
                            modifier = Modifier.weight(1f)
                        )
                        QuickAccessTile(
                            title = QuickWinLanguage.text("Transaction History"),
                            subtitle = "Dollar Wallet History",
                            icon = Icons.Rounded.History,
                            onClick = { onNavigateRoute(QuickWinRoutes.TRANSACTION_HISTORY) },
                            testTag = "quick_history_tile",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        QuickAccessTile(
                            title = QuickWinLanguage.text("Terms"),
                            subtitle = "English & Hindi",
                            icon = Icons.Rounded.Description,
                            onClick = { onNavigateRoute(QuickWinRoutes.TERMS) },
                            testTag = "quick_terms_tile",
                            modifier = Modifier.weight(1f)
                        )
                        QuickAccessTile(
                            title = QuickWinLanguage.text("Contact Us"),
                            subtitle = "Demo Support",
                            icon = Icons.Rounded.SupportAgent,
                            onClick = { onNavigateRoute(QuickWinRoutes.CONTACT) },
                            testTag = "quick_contact_tile",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }
    }
}

@Composable
private fun QuickAccessTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = NavyCard,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, NavyBorder),
        modifier = modifier.testTag(testTag)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(EmeraldContainer)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = EmeraldGlow,
                    modifier = Modifier.size(22.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = PureWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = SlateLight,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
