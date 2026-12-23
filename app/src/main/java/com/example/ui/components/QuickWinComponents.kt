package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.FilterChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.UserProfile
import com.example.ui.navigation.QuickWinRoutes
import com.example.ui.state.QuickWinLanguage
import com.example.ui.state.QuickWinAppLanguage
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberDemo
import com.example.ui.theme.CoralError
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
import com.example.ui.theme.SlateMuted

@Composable
fun QuickWinLogoBadge(
    size: Dp = 72.dp,
    showWordmark: Boolean = true,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(size)
                .clip(RoundedCornerShape(22.dp))
                .border(
                    width = 1.5.dp,
                    brush = Brush.linearGradient(listOf(EmeraldGlow, EmeraldDeep)),
                    shape = RoundedCornerShape(22.dp)
                )
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_quick_win_logo),
                contentDescription = "QUICK WIN logo",
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(size)
            )
        }
        if (showWordmark) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = QuickWinLanguage.text("QUICK"),
                    style = MaterialTheme.typography.headlineLarge,
                    color = PureWhite,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = QuickWinLanguage.text("WIN"),
                    style = MaterialTheme.typography.headlineLarge,
                    color = EmeraldPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun DemoPrototypeBanner(
    text: String = "UI Prototype • Clearly labelled demo data only (no real payments or cash rewards)",
    modifier: Modifier = Modifier
) {
    Surface(
        color = AmberContainer.copy(alpha = 0.75f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, AmberDemo.copy(alpha = 0.45f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = "Demo prototype notice",
                tint = AmberDemo,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                color = PureWhite
            )
        }
    }
}

@Composable
fun EmeraldPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    testTag: String? = null
) {
    val taggedModifier = if (testTag != null) modifier.testTag(testTag) else modifier
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = EmeraldPrimary,
            contentColor = NavyDeep,
            disabledContainerColor = NavyElevated,
            disabledContentColor = SlateMuted
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 15.dp),
        modifier = taggedModifier
            .fillMaxWidth()
            .height(54.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun NavySecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    testTag: String? = null
) {
    val taggedModifier = if (testTag != null) modifier.testTag(testTag) else modifier
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.2.dp, if (enabled) EmeraldPrimary.copy(alpha = 0.65f) else NavyBorder),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = NavyCard,
            contentColor = PureWhite,
            disabledContentColor = SlateMuted
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        modifier = taggedModifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = EmeraldPrimary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun NavyTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    leadingIcon: ImageVector,
    modifier: Modifier = Modifier,
    errorText: String? = null,
    isPassword: Boolean = false,
    singleLine: Boolean = true,
    maxLines: Int = 1,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    testTag: String? = null
) {
    var passwordVisible by remember { mutableStateOf(false) }
    val fieldModifier = if (testTag != null) modifier.testTag(testTag) else modifier

    Column(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            placeholder = { Text(placeholder, color = SlateMuted) },
            leadingIcon = {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = if (errorText != null) CoralError else EmeraldPrimary
                )
            },
            trailingIcon = if (isPassword) {
                {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) {
                                Icons.Rounded.VisibilityOff
                            } else {
                                Icons.Rounded.Visibility
                            },
                            contentDescription = if (passwordVisible) "Hide password" else "Show password",
                            tint = SlateLight
                        )
                    }
                }
            } else null,
            visualTransformation = if (isPassword && !passwordVisible) {
                PasswordVisualTransformation()
            } else {
                VisualTransformation.None
            },
            isError = errorText != null,
            singleLine = singleLine,
            maxLines = maxLines,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = PureWhite,
                unfocusedTextColor = PureWhite,
                focusedContainerColor = NavyCard,
                unfocusedContainerColor = NavyCard.copy(alpha = 0.75f),
                errorContainerColor = NavyCard,
                focusedBorderColor = EmeraldPrimary,
                unfocusedBorderColor = NavyBorder,
                errorBorderColor = CoralError,
                focusedLabelColor = EmeraldGlow,
                unfocusedLabelColor = SlateLight,
                cursorColor = EmeraldPrimary
            ),
            modifier = fieldModifier.fillMaxWidth()
        )
        if (errorText != null) {
            Text(
                text = errorText,
                style = MaterialTheme.typography.labelMedium,
                color = CoralError,
                modifier = Modifier.padding(start = 6.dp, top = 4.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickWinBackTopBar(
    title: String,
    onBackClick: () -> Unit,
    badgeText: String? = "DEMO",
    modifier: Modifier = Modifier
) {
    CenterAlignedTopAppBar(
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = PureWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        navigationIcon = {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier.testTag("back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Navigate back",
                    tint = PureWhite
                )
            }
        },
        actions = {
            if (badgeText != null) {
                Surface(
                    color = EmeraldContainer,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.5f)),
                    modifier = Modifier.padding(end = 12.dp)
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldGlow,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = NavyDeep,
            titleContentColor = PureWhite
        ),
        modifier = modifier
    )
}

@Composable
fun QuickWinDrawerContent(
    user: UserProfile?,
    walletCoins: Int,
    currentRoute: String,
    onNavigate: (String) -> Unit,
    onLogout: () -> Unit
) {
    ModalDrawerSheet(
        drawerContainerColor = NavySurface,
        drawerContentColor = PureWhite,
        modifier = Modifier.width(304.dp)
    ) {
        // Drawer Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(NavyElevated, NavySurface)
                    )
                )
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(EmeraldContainer)
                            .border(1.5.dp, EmeraldPrimary, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = null,
                            tint = EmeraldGlow,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = user?.fullName ?: "QUICK WIN Member",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = user?.mobileNumber?.let { "+91 $it" } ?: "Demo Account",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateLight
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    color = NavyCard,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, NavyBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = QuickWinLanguage.text("Demo Wallet"),
                            style = MaterialTheme.typography.labelMedium,
                            color = SlateLight
                        )
                        Text(
                            text = QuickWinLanguage.text("$walletCoins Coins"),
                            style = MaterialTheme.typography.titleMedium,
                            color = EmeraldGlow,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = NavyBorder)
        Spacer(modifier = Modifier.height(10.dp))

        val menuItems = listOf(
            DrawerMenuItem(
                label = QuickWinLanguage.text("Home Screen"),
                route = QuickWinRoutes.HOME,
                icon = Icons.Rounded.Home,
                testTag = "drawer_home"
            ),
            DrawerMenuItem(
                label = QuickWinLanguage.text("Withdrawal Request"),
                route = QuickWinRoutes.WITHDRAWAL,
                icon = Icons.Rounded.AccountBalanceWallet,
                testTag = "drawer_withdrawal"
            ),
            DrawerMenuItem(
                label = QuickWinLanguage.text("Transaction History"),
                route = QuickWinRoutes.TRANSACTION_HISTORY,
                icon = Icons.Rounded.History,
                testTag = "drawer_history"
            ),
            DrawerMenuItem(
                label = QuickWinLanguage.text("Terms and Conditions"),
                route = QuickWinRoutes.TERMS,
                icon = Icons.Rounded.Description,
                testTag = "drawer_terms"
            ),
            DrawerMenuItem(
                label = QuickWinLanguage.text("Contact Us"),
                route = QuickWinRoutes.CONTACT,
                icon = Icons.Rounded.SupportAgent,
                testTag = "drawer_contact"
            )
        )

        menuItems.forEach { item ->
            val selected = currentRoute == item.route
            NavigationDrawerItem(
                label = {
                    Text(
                        text = QuickWinLanguage.text(item.label),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    )
                },
                selected = selected,
                onClick = { onNavigate(item.route) },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = null
                    )
                },
                colors = NavigationDrawerItemDefaults.colors(
                    selectedContainerColor = EmeraldContainer,
                    selectedIconColor = EmeraldGlow,
                    selectedTextColor = PureWhite,
                    unselectedContainerColor = Color.Transparent,
                    unselectedIconColor = SlateLight,
                    unselectedTextColor = SlateLight
                ),
                modifier = Modifier
                    .padding(horizontal = 12.dp, vertical = 3.dp)
                    .testTag(item.testTag)
            )
        }

        QuickWinLanguagePicker()
        Spacer(modifier = Modifier.weight(1f))
        HorizontalDivider(color = NavyBorder)

        NavigationDrawerItem(
            label = {
                Text(
                    text = QuickWinLanguage.text("Sign Out (Demo)"),
                    style = MaterialTheme.typography.titleMedium
                )
            },
            selected = false,
            onClick = onLogout,
            icon = {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Logout,
                    contentDescription = null
                )
            },
            colors = NavigationDrawerItemDefaults.colors(
                unselectedContainerColor = Color.Transparent,
                unselectedIconColor = CoralError,
                unselectedTextColor = CoralError
            ),
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 12.dp)
                .testTag("drawer_logout")
        )
    }
}

private data class DrawerMenuItem(
    val label: String,
    val route: String,
    val icon: ImageVector,
    val testTag: String
)


@Composable
fun QuickWinLanguagePicker() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
        Text(QuickWinLanguage.text("Language"), color = PureWhite, style = MaterialTheme.typography.titleSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            QuickWinAppLanguage.values().forEach { language ->
                FilterChip(selected = QuickWinLanguage.current == language, onClick = { QuickWinLanguage.select(language) }, label = { Text(language.label) }, modifier = Modifier.weight(1f))
            }
        }
    }
}
