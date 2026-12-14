package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PinDrop
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.model.CustomerDetailsSubmission
import com.example.data.model.QuickWinConstants
import com.example.data.model.TaskStep
import com.example.data.model.UserProfile
import com.example.ui.components.DemoPrototypeBanner
import com.example.ui.components.EmeraldPrimaryButton
import com.example.ui.components.NavySecondaryButton
import com.example.ui.components.NavyTextField
import com.example.ui.components.QuickWinBackTopBar
import com.example.ui.components.QuickWinBannerAd
import com.example.ui.state.UiActionFeedback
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
fun SequentialTaskScreen(
    task: TaskStep,
    selectedOption: String?,
    onSelectOption: (String) -> Unit,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    onBackClick: () -> Unit,
    completedTaskAds: Int,
    taskAdLoading: Boolean,
    onStartTaskAd: (Int) -> Unit
) {
    var videoCompleted by rememberSaveable(task.stepNumber) { mutableStateOf(false) }
    val totalSteps = QuickWinConstants.TOTAL_TASKS
    val progress = task.stepNumber.toFloat() / totalSteps.toFloat()
    val allTaskAdsCompleted = completedTaskAds >= 4

    Scaffold(
        containerColor = NavyDeep,
        topBar = {
            QuickWinBackTopBar(
                title = "Task ${task.stepNumber}",
                onBackClick = onBackClick,
                badgeText = "STEP ${task.stepNumber}/$totalSteps"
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
                    .padding(horizontal = 6.dp, vertical = 14.dp)
                    .widthIn(max = 600.dp)
                    .align(Alignment.TopCenter)
            ) {
                // Progress Card
                Surface(
                    color = NavyCard,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, NavyBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Task ${task.stepNumber} of $totalSteps",
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite
                            )
                            Text(
                                text = "${(progress * 100).toInt()}%",
                                style = MaterialTheme.typography.labelLarge,
                                color = EmeraldGlow,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        LinearProgressIndicator(
                            progress = { progress },
                            color = EmeraldPrimary,
                            trackColor = NavyElevated,
                            strokeCap = StrokeCap.Round,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .testTag("task_progress_bar")
                        )

                        // Step Dots 1..7
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            for (step in 1..totalSteps) {
                                val isDone = step < task.stepNumber
                                val isCurrent = step == task.stepNumber
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                isCurrent -> EmeraldPrimary
                                                isDone -> EmeraldContainer
                                                else -> NavyElevated
                                            }
                                        )
                                ) {
                                    Text(
                                        text = "$step",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = when {
                                            isCurrent -> NavyDeep
                                            isDone -> EmeraldGlow
                                            else -> SlateMuted
                                        },
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                // Task Content Card
                Surface(
                    color = NavyCard,
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, NavyBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Surface(
                                color = EmeraldContainer,
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = task.badge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldGlow,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = "+${task.previewBonusCoins} Demo Pts",
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldGlow
                            )
                        }

                        Text(
                            text = "Task ${task.stepNumber}: ${task.title}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = PureWhite
                        )

                        if (task.youtubeVideoUrl.isNotBlank()) {
                            Text(
                                text = "Watch this video inside QUICK WIN",
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite,
                                fontWeight = FontWeight.SemiBold
                            )
                            QuickWinYouTubePlayer(
                                videoUrl = task.youtubeVideoUrl,
                                onVideoCompleted = { videoCompleted = true }
                            )
                            Text(
                                text = if (videoCompleted) "Video Status: Completed" else "Video Status: In progress — play the full video with sound",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (videoCompleted) EmeraldGlow else SlateLight
                            )
                        }

                        Text(
                            text = "Watch at least 35 seconds of the video, then complete all 4 ads below in order to unlock the next task.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateMuted
                        )

                        TaskRequirementStatus(
                            label = "Video Status",
                            complete = videoCompleted,
                            waitingText = "Watch 35 seconds of active video playback"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Complete the 4 ads in order",
                    style = MaterialTheme.typography.titleMedium,
                    color = PureWhite,
                    fontWeight = FontWeight.SemiBold
                )
                for (adIndex in 0 until 4) {
                    TaskAdStepBox(
                        adNumber = adIndex + 1,
                        completed = adIndex < completedTaskAds,
                        active = videoCompleted && adIndex == completedTaskAds && !taskAdLoading,
                        loading = videoCompleted && adIndex == completedTaskAds && taskAdLoading,
                        enabled = videoCompleted && adIndex == completedTaskAds && !taskAdLoading,
                        onClick = { onStartTaskAd(adIndex) }
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (task.stepNumber > 1) {
                        Box(modifier = Modifier.weight(1f)) {
                            NavySecondaryButton(
                                text = "Previous",
                                onClick = onPreviousClick,
                                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                                testTag = "task_previous_button"
                            )
                        }
                    }
                    Box(modifier = Modifier.weight(1.4f)) {
                        EmeraldPrimaryButton(
                            text = if (task.stepNumber < totalSteps) {
                                "Next: Task ${task.stepNumber + 1}"
                            } else {
                                "Continue to Form"
                            },
                            onClick = onNextClick,
                            enabled = videoCompleted && allTaskAdsCompleted,
                            icon = Icons.AutoMirrored.Rounded.ArrowForward,
                            testTag = "task_next_button"
                        )
                    }
                }

                if (selectedOption == null) {
                    Text(
                        text = if (!videoCompleted) "Watch 35 seconds of active video playback to unlock Ad 1." else "Complete all 4 ads in order to unlock the next step.",
                        style = MaterialTheme.typography.labelMedium,
                        color = SlateMuted
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun CustomerDetailsFormScreen(
    user: UserProfile?,
    feedback: UiActionFeedback,
    onSubmitForm: (CustomerDetailsSubmission, (Boolean) -> Unit) -> Unit,
    onCycleCompleted: () -> Unit,
    onBackClick: () -> Unit
) {
    var isSubmitting by rememberSaveable { mutableStateOf(false) }
    var cycleSubmitted by rememberSaveable { mutableStateOf(false) }
    var submitAdError by rememberSaveable { mutableStateOf<String?>(null) }
    var fullName by rememberSaveable { mutableStateOf(user?.fullName.orEmpty()) }
    var mobileNumber by rememberSaveable { mutableStateOf(user?.mobileNumber.orEmpty()) }
    var address by rememberSaveable { mutableStateOf(user?.address.orEmpty()) }
    var pinCode by rememberSaveable { mutableStateOf(user?.pinCode.orEmpty()) }
    var upiMobileNumber by rememberSaveable { mutableStateOf(user?.upiMobileNumber.orEmpty()) }
    var remarks by rememberSaveable { mutableStateOf("") }
    var confirmedDemo by rememberSaveable { mutableStateOf(true) }

    var nameError by remember { mutableStateOf<String?>(null) }
    var mobileError by remember { mutableStateOf<String?>(null) }
    var addressError by remember { mutableStateOf<String?>(null) }
    var pinError by remember { mutableStateOf<String?>(null) }
    var upiError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(feedback) {
        when (feedback) {
            is UiActionFeedback.Success -> {
                isSubmitting = false
                cycleSubmitted = true
            }
            is UiActionFeedback.Error -> isSubmitting = false
            UiActionFeedback.Idle -> Unit
        }
    }

    fun validateAndSubmit() {
        val cleanMobile = mobileNumber.filter { it.isDigit() }
        val cleanPin = pinCode.filter { it.isDigit() }
        val cleanUpi = upiMobileNumber.filter { it.isDigit() }

        nameError = if (fullName.trim().length < 2) "Enter full name" else null
        mobileError = if (cleanMobile.length != 10) "Enter 10-digit mobile number" else null
        addressError = if (address.trim().length < 5) "Enter complete address" else null
        pinError = if (cleanPin.length != 6) "Enter 6-digit PIN code" else null
        upiError = if (cleanUpi.length != 10) "Enter 10-digit UPI mobile number" else null

        if (listOf(nameError, mobileError, addressError, pinError, upiError).all { it == null } &&
            confirmedDemo && !isSubmitting
        ) {
            submitAdError = null
            isSubmitting = true
            onSubmitForm(
                CustomerDetailsSubmission(
                    fullName = fullName.trim(),
                    mobileNumber = cleanMobile,
                    address = address.trim(),
                    pinCode = cleanPin,
                    upiMobileNumber = cleanUpi,
                    remarks = remarks.trim()
                )
            ) { adsReady ->
                if (!adsReady) {
                    isSubmitting = false
                    submitAdError = "Ads are not available right now. Please try Submit again."
                }
            }
        }
    }

    Scaffold(
        containerColor = NavyDeep,
        topBar = {
            QuickWinBackTopBar(
                title = "Customer Details",
                onBackClick = onBackClick,
                badgeText = "FINAL STEP"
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
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 14.dp)
                    .widthIn(max = 600.dp)
                    .align(Alignment.TopCenter)
            ) {
                Surface(
                    color = EmeraldContainer,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = EmeraldGlow
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "All 7 Tasks Completed! Review your customer details below and tap Submit.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PureWhite
                        )
                    }
                }

                DemoPrototypeBanner(
                    text = "Demo Submission: Data stays in memory for this prototype session only."
                )

                // Advertising placements are separate from customer Coins and rewards.
                QuickWinBannerAd(modifier = Modifier.fillMaxWidth())

                Surface(
                    color = NavyCard,
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, NavyBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(18.dp)
                    ) {
                        Text(
                            text = "Customer Details Form",
                            style = MaterialTheme.typography.titleLarge,
                            color = PureWhite
                        )

                        NavyTextField(
                            value = fullName,
                            onValueChange = { fullName = it; nameError = null },
                            label = "Full Name",
                            placeholder = "Enter full name",
                            leadingIcon = Icons.Rounded.Person,
                            errorText = nameError,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            testTag = "customer_name_input"
                        )

                        NavyTextField(
                            value = mobileNumber,
                            onValueChange = { input ->
                                mobileNumber = input.filter { it.isDigit() }.take(10)
                                mobileError = null
                            },
                            label = "Mobile Number",
                            placeholder = "10-digit mobile number",
                            leadingIcon = Icons.Rounded.PhoneAndroid,
                            errorText = mobileError,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Phone,
                                imeAction = ImeAction.Next
                            ),
                            testTag = "customer_mobile_input"
                        )

                        NavyTextField(
                            value = address,
                            onValueChange = { address = it; addressError = null },
                            label = "Address",
                            placeholder = "Street, City, State",
                            leadingIcon = Icons.Rounded.Home,
                            errorText = addressError,
                            singleLine = false,
                            maxLines = 2,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            testTag = "customer_address_input"
                        )

                        NavyTextField(
                            value = pinCode,
                            onValueChange = { input ->
                                pinCode = input.filter { it.isDigit() }.take(6)
                                pinError = null
                            },
                            label = "PIN Code",
                            placeholder = "6-digit PIN code",
                            leadingIcon = Icons.Rounded.PinDrop,
                            errorText = pinError,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Next
                            ),
                            testTag = "customer_pin_input"
                        )

                        NavyTextField(
                            value = upiMobileNumber,
                            onValueChange = { input ->
                                upiMobileNumber = input.filter { it.isDigit() }.take(10)
                                upiError = null
                            },
                            label = "UPI Mobile Number",
                            placeholder = "10-digit UPI mobile number",
                            leadingIcon = Icons.Rounded.AccountBalanceWallet,
                            errorText = upiError,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Phone,
                                imeAction = ImeAction.Next
                            ),
                            testTag = "customer_upi_input"
                        )

                        NavyTextField(
                            value = remarks,
                            onValueChange = { remarks = it },
                            label = "Remarks (Optional)",
                            placeholder = "Any notes for this demo submission",
                            leadingIcon = Icons.Rounded.EditNote,
                            singleLine = false,
                            maxLines = 2,
                            testTag = "customer_remarks_input"
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { confirmedDemo = !confirmedDemo }
                        ) {
                            Checkbox(
                                checked = confirmedDemo,
                                onCheckedChange = { confirmedDemo = it },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = EmeraldPrimary,
                                    checkmarkColor = NavyDeep,
                                    uncheckedColor = SlateLight
                                )
                            )
                            Text(
                                text = "I confirm these details are for the QUICK WIN UI prototype.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SlateLight
                            )
                        }

                        if (submitAdError != null || feedback is UiActionFeedback.Error) {
                            Text(
                                text = submitAdError ?: (feedback as? UiActionFeedback.Error)?.message.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateLight
                            )
                        }
                        if (cycleSubmitted) {
                            Text(
                                text = "Your 7-task cycle was submitted successfully. Start the next cycle when you are ready.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = EmeraldGlow
                            )
                            EmeraldPrimaryButton(
                                text = "Start Next Cycle (3 Ads)",
                                onClick = onCycleCompleted,
                                enabled = true,
                                icon = Icons.Rounded.TaskAlt,
                                testTag = "start_next_cycle_button"
                            )
                        } else {
                            EmeraldPrimaryButton(
                                text = if (isSubmitting) "Showing Ads..." else "Submit",
                                onClick = ::validateAndSubmit,
                                enabled = confirmedDemo && !isSubmitting,
                                icon = Icons.Rounded.TaskAlt,
                                testTag = "customer_form_submit_button"
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}


@Composable
private fun TaskAdStepBox(
    adNumber: Int,
    completed: Boolean,
    active: Boolean,
    loading: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val highlighted = completed || active
    Surface(
        color = if (highlighted) EmeraldContainer else NavySurface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            1.dp,
            if (highlighted) EmeraldPrimary else NavyBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(14.dp)
        ) {
            Icon(
                imageVector = if (completed) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (highlighted) EmeraldGlow else SlateMuted
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Watch Ad $adNumber",
                    color = if (highlighted) EmeraldGlow else PureWhite,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = when {
                        completed -> "Completed"
                        loading -> "Loading and showing ad..."
                        active -> "Tap to watch this ad"
                        !active && adNumber == 1 -> "Unlocks after 35-second video"
                        else -> "Complete the previous ad first"
                    },
                    color = if (highlighted) EmeraldGlow else SlateLight,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            if (enabled || loading) {
                Text(
                    text = if (loading) "Please wait" else "WATCH",
                    color = EmeraldGlow,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

@Composable
private fun TaskRequirementStatus(
    label: String,
    complete: Boolean,
    waitingText: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (complete) EmeraldContainer else NavySurface)
            .padding(12.dp)
    ) {
        Icon(
            imageVector = if (complete) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (complete) EmeraldGlow else SlateMuted
        )
        Column {
            Text(label, color = PureWhite, fontWeight = FontWeight.SemiBold)
            Text(
                if (complete) "Completed" else waitingText,
                color = if (complete) EmeraldGlow else SlateLight,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun QuickWinYouTubePlayer(
    videoUrl: String,
    onVideoCompleted: () -> Unit
) {
    val parsed = runCatching { Uri.parse(videoUrl) }.getOrNull()
    val videoId = (
        parsed?.getQueryParameter("v")
            ?: parsed?.pathSegments?.let { segments ->
                val marker = segments.indexOfFirst { it == "shorts" || it == "embed" || it == "live" }
                when {
                    marker >= 0 && marker + 1 < segments.size -> segments[marker + 1]
                    parsed?.host?.contains("youtu.be", ignoreCase = true) == true -> segments.lastOrNull()
                    else -> null
                }
            }
            ?: videoUrl.substringAfterLast('/').substringBefore('?')
        ).orEmpty().take(11)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AndroidView(
            modifier = Modifier
                .fillMaxWidth()
                .height(640.dp)
                .clip(RoundedCornerShape(14.dp)),
            factory = { viewContext ->
                WebView(viewContext).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.mediaPlaybackRequiresUserGesture = true
                    settings.javaScriptCanOpenWindowsAutomatically = false
                    settings.databaseEnabled = true
                    settings.setSupportMultipleWindows(false)
                    settings.loadWithOverviewMode = true
                    settings.useWideViewPort = true
                    settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW
                    setBackgroundColor(android.graphics.Color.BLACK)
                    android.webkit.CookieManager.getInstance().setAcceptCookie(true)
                    android.webkit.CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
                    webChromeClient = WebChromeClient()
                    addJavascriptInterface(object {
                        @JavascriptInterface
                        fun onThirtyFiveSecondsPlayed() {
                            Handler(Looper.getMainLooper()).post { onVideoCompleted() }
                        }
                    }, "QuickWinBridge")
                    webViewClient = object : WebViewClient() {
                        override fun onReceivedError(
                            view: WebView,
                            request: android.webkit.WebResourceRequest,
                            error: android.webkit.WebResourceError
                        ) {
                            if (request.isForMainFrame) {
                                android.util.Log.e("QuickWinVideo", "YouTube page error: ${error.description}")
                            }
                        }

                        override fun onPageFinished(view: WebView, url: String) {
                            super.onPageFinished(view, url)
                            // Mobile YouTube Watch Page (not the IFrame API). Count only
                            // real foreground playback time; pause/seek does not add time.
                            val watchScript = """
                                (function() {
                                  if (window.__qwWatchTimer) clearInterval(window.__qwWatchTimer);
                                  var playedMs = 0;
                                  var last = Date.now();
                                  var completed = false;
                                  window.__qwWatchTimer = setInterval(function() {
                                    var now = Date.now();
                                    var delta = Math.min(now - last, 1200);
                                    last = now;
                                    var video = document.querySelector('video');
                                    if (video && !video.paused && !video.ended &&
                                        document.visibilityState === 'visible') {
                                      playedMs += delta;
                                    }
                                    if (!completed && playedMs >= 35000) {
                                      completed = true;
                                      clearInterval(window.__qwWatchTimer);
                                      QuickWinBridge.onThirtyFiveSecondsPlayed();
                                    }
                                  }, 500);
                                })();
                            """.trimIndent()
                            view.evaluateJavascript(watchScript, null)
                        }
                    }
                    loadUrl("https://m.youtube.com/shorts/$videoId")
                }
            },
            update = { }
        )
    }
}
