package com.example.ui.screens

import com.example.ui.state.QuickWinLanguage

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PinDrop
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.components.DemoPrototypeBanner
import com.example.ui.components.EmeraldPrimaryButton
import com.example.ui.components.NavySecondaryButton
import com.example.ui.components.NavyTextField
import com.example.ui.components.QuickWinLogoBadge
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavySurface
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SlateLight

@Composable
fun LoginScreen(
    onLoginSuccess: (mobileNumber: String) -> Unit,
    onNavigateToRegister: () -> Unit
) {
    var mobileNumber by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var mobileError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }

    fun attemptLogin() {
        val cleanMobile = mobileNumber.filter { it.isDigit() }
        mobileError = if (cleanMobile.length != 10) "Enter a valid 10-digit mobile number" else null
        passwordError = if (password.length < 6) "Password must be at least 6 characters" else null

        if (mobileError == null && passwordError == null) {
            onLoginSuccess(cleanMobile)
        }
    }

    Scaffold(
        containerColor = NavyDeep
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(NavySurface, NavyDeep)))
                .padding(innerPadding)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 24.dp)
                    .widthIn(max = 560.dp)
                    .align(Alignment.TopCenter)
            ) {
                Spacer(modifier = Modifier.height(12.dp))
                QuickWinLogoBadge(size = 76.dp, showWordmark = true)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = QuickWinLanguage.text("Welcome back! Sign in to continue your demo tasks."),
                    style = MaterialTheme.typography.bodyMedium,
                    color = SlateLight,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(18.dp))
                DemoPrototypeBanner(
                    text = QuickWinLanguage.text("Prototype Login: No real credentials or passwords are stored or verified.")
                )
                Spacer(modifier = Modifier.height(20.dp))

                Surface(
                    color = NavyCard.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, NavyBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Text(
                            text = QuickWinLanguage.text("Member Login"),
                            style = MaterialTheme.typography.headlineMedium,
                            color = PureWhite
                        )

                        NavyTextField(
                            value = mobileNumber,
                            onValueChange = { input ->
                                mobileNumber = input.filter { it.isDigit() }.take(10)
                                mobileError = null
                            },
                            label = QuickWinLanguage.text("Mobile Number"),
                            placeholder = QuickWinLanguage.text("10-digit mobile number"),
                            leadingIcon = Icons.Rounded.PhoneAndroid,
                            errorText = mobileError,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Phone,
                                imeAction = ImeAction.Next
                            ),
                            testTag = "login_mobile_input"
                        )

                        NavyTextField(
                            value = password,
                            onValueChange = {
                                password = it
                                passwordError = null
                            },
                            label = QuickWinLanguage.text("Password"),
                            placeholder = QuickWinLanguage.text("Enter at least 6 characters"),
                            leadingIcon = Icons.Rounded.Lock,
                            isPassword = true,
                            errorText = passwordError,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            ),
                            testTag = "login_password_input"
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        EmeraldPrimaryButton(
                            text = QuickWinLanguage.text("Login"),
                            onClick = ::attemptLogin,
                            testTag = "login_submit_button"
                        )

                        NavySecondaryButton(
                            text = QuickWinLanguage.text("Quick Fill Demo Credentials"),
                            onClick = {
                                mobileNumber = "9876543210"
                                password = "demopass"
                                mobileError = null
                                passwordError = null
                            },
                            testTag = "login_demo_fill_button"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = QuickWinLanguage.text("New to QUICK WIN?"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateLight
                    )
                    TextButton(
                        onClick = onNavigateToRegister,
                        modifier = Modifier.testTag("go_to_register_button")
                    ) {
                        Text(
                            text = QuickWinLanguage.text("Create Account"),
                            style = MaterialTheme.typography.labelLarge,
                            color = EmeraldGlow,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RegistrationScreen(
    onRegisterSuccess: (
        fullName: String,
        mobileNumber: String,
        address: String,
        pinCode: String,
        upiMobileNumber: String
    ) -> Unit,
    onNavigateToLogin: () -> Unit
) {
    var fullName by rememberSaveable { mutableStateOf("") }
    var mobileNumber by rememberSaveable { mutableStateOf("") }
    var address by rememberSaveable { mutableStateOf("") }
    var pinCode by rememberSaveable { mutableStateOf("") }
    var upiMobileNumber by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var sameAsMobile by rememberSaveable { mutableStateOf(false) }

    var fullNameError by remember { mutableStateOf<String?>(null) }
    var mobileError by remember { mutableStateOf<String?>(null) }
    var addressError by remember { mutableStateOf<String?>(null) }
    var pinError by remember { mutableStateOf<String?>(null) }
    var upiError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }

    fun attemptRegister() {
        val cleanMobile = mobileNumber.filter { it.isDigit() }
        val cleanPin = pinCode.filter { it.isDigit() }
        val cleanUpi = upiMobileNumber.filter { it.isDigit() }

        fullNameError = if (fullName.trim().length < 2) "Enter your full name" else null
        mobileError = if (cleanMobile.length != 10) "Enter a valid 10-digit mobile number" else null
        addressError = if (address.trim().length < 5) "Enter your full address" else null
        pinError = if (cleanPin.length != 6) "Enter a valid 6-digit PIN code" else null
        upiError = if (cleanUpi.length != 10) "Enter a valid 10-digit UPI mobile number" else null
        passwordError = if (password.length < 6) "Password must be at least 6 characters" else null

        if (listOf(fullNameError, mobileError, addressError, pinError, upiError, passwordError).all { it == null }) {
            onRegisterSuccess(
                fullName.trim(),
                cleanMobile,
                address.trim(),
                cleanPin,
                cleanUpi
            )
        }
    }

    Scaffold(
        containerColor = NavyDeep
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(NavySurface, NavyDeep)))
                .padding(innerPadding)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp)
                    .widthIn(max = 560.dp)
                    .align(Alignment.TopCenter)
            ) {
                QuickWinLogoBadge(size = 64.dp, showWordmark = true)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = QuickWinLanguage.text("Create your QUICK WIN demo profile"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = SlateLight
                )
                Spacer(modifier = Modifier.height(14.dp))
                DemoPrototypeBanner(
                    text = QuickWinLanguage.text("Demo Prototype: Account data stays in session memory only. No real passwords stored.")
                )
                Spacer(modifier = Modifier.height(16.dp))

                Surface(
                    color = NavyCard.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, NavyBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Text(
                            text = QuickWinLanguage.text("Register Account"),
                            style = MaterialTheme.typography.headlineMedium,
                            color = PureWhite
                        )

                        NavyTextField(
                            value = fullName,
                            onValueChange = {
                                fullName = it
                                fullNameError = null
                            },
                            label = QuickWinLanguage.text("Full Name"),
                            placeholder = QuickWinLanguage.text("e.g. Aarav Sharma"),
                            leadingIcon = Icons.Rounded.Person,
                            errorText = fullNameError,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            testTag = "register_name_input"
                        )

                        NavyTextField(
                            value = mobileNumber,
                            onValueChange = { input ->
                                val digits = input.filter { it.isDigit() }.take(10)
                                mobileNumber = digits
                                mobileError = null
                                if (sameAsMobile) {
                                    upiMobileNumber = digits
                                    upiError = null
                                }
                            },
                            label = QuickWinLanguage.text("Mobile Number"),
                            placeholder = QuickWinLanguage.text("10-digit mobile number"),
                            leadingIcon = Icons.Rounded.PhoneAndroid,
                            errorText = mobileError,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Phone,
                                imeAction = ImeAction.Next
                            ),
                            testTag = "register_mobile_input"
                        )

                        NavyTextField(
                            value = address,
                            onValueChange = {
                                address = it
                                addressError = null
                            },
                            label = QuickWinLanguage.text("Address"),
                            placeholder = QuickWinLanguage.text("House/Street, Locality, City"),
                            leadingIcon = Icons.Rounded.Home,
                            errorText = addressError,
                            singleLine = false,
                            maxLines = 2,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            testTag = "register_address_input"
                        )

                        NavyTextField(
                            value = pinCode,
                            onValueChange = { input ->
                                pinCode = input.filter { it.isDigit() }.take(6)
                                pinError = null
                            },
                            label = QuickWinLanguage.text("PIN Code"),
                            placeholder = QuickWinLanguage.text("6-digit postal PIN"),
                            leadingIcon = Icons.Rounded.PinDrop,
                            errorText = pinError,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Next
                            ),
                            testTag = "register_pin_input"
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            NavyTextField(
                                value = upiMobileNumber,
                                onValueChange = { input ->
                                    upiMobileNumber = input.filter { it.isDigit() }.take(10)
                                    sameAsMobile = false
                                    upiError = null
                                },
                                label = QuickWinLanguage.text("UPI Mobile Number"),
                                placeholder = QuickWinLanguage.text("10-digit UPI linked mobile"),
                                leadingIcon = Icons.Rounded.AccountBalanceWallet,
                                errorText = upiError,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Phone,
                                    imeAction = ImeAction.Next
                                ),
                                testTag = "register_upi_input"
                            )

                            FilterChip(
                                selected = sameAsMobile,
                                onClick = {
                                    sameAsMobile = !sameAsMobile
                                    if (sameAsMobile) {
                                        upiMobileNumber = mobileNumber
                                        upiError = null
                                    }
                                },
                                label = { Text(QuickWinLanguage.text("Same as Mobile Number")) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = NavySurface,
                                    labelColor = SlateLight,
                                    selectedContainerColor = EmeraldContainer,
                                    selectedLabelColor = EmeraldGlow
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = sameAsMobile,
                                    borderColor = NavyBorder,
                                    selectedBorderColor = EmeraldPrimary
                                )
                            )
                        }

                        NavyTextField(
                            value = password,
                            onValueChange = {
                                password = it
                                passwordError = null
                            },
                            label = QuickWinLanguage.text("Password"),
                            placeholder = QuickWinLanguage.text("Create a demo password (6+ chars)"),
                            leadingIcon = Icons.Rounded.Lock,
                            isPassword = true,
                            errorText = passwordError,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            ),
                            testTag = "register_password_input"
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        EmeraldPrimaryButton(
                            text = QuickWinLanguage.text("Register & Enter Demo"),
                            onClick = ::attemptRegister,
                            testTag = "register_submit_button"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = QuickWinLanguage.text("Already registered?"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateLight
                    )
                    TextButton(
                        onClick = onNavigateToLogin,
                        modifier = Modifier.testTag("go_to_login_button")
                    ) {
                        Text(
                            text = QuickWinLanguage.text("Sign In"),
                            style = MaterialTheme.typography.labelLarge,
                            color = EmeraldGlow,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}
