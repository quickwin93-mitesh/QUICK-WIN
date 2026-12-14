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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import com.example.ui.components.QuickWinUnityBannerAd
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
    onBackClick: () -> Unit
) {
    var videoCompleted by rememberSaveable(task.stepNumber) { mutableStateOf(false) }
    val totalSteps = QuickWinConstants.TOTAL_TASKS
    val progress = task.stepNumber.toFloat() / totalSteps.toFloat()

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
                            text = "Ads are optional and do not control task completion.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateMuted
                        )

                        TaskRequirementStatus(
                            label = "Video Status",
                            complete = videoCompleted,
                            waitingText = "Watch the complete video until it ends"
                        )
                        TaskRequirementStatus(
                            label = "Next Task Status",
                            complete = videoCompleted,
                            waitingText = "Unlocks after the complete video finishes"
                        )
                    }
                }

                QuickWinBannerAd(modifier = Modifier.fillMaxWidth())
                QuickWinUnityBannerAd(modifier = Modifier.fillMaxWidth())

                Spacer(modifier = Modifier.height(4.dp))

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
                            enabled = videoCompleted,
                            icon = Icons.AutoMirrored.Rounded.ArrowForward,
                            testTag = "task_next_button"
                        )
                    }
                }

                if (selectedOption == null) {
                    Text(
                        text = "Play the complete video with sound to unlock the next step.",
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
    onSubmitForm: (CustomerDetailsSubmission) -> Unit,
    onDismissSuccessToHome: () -> Unit,
    onDismissSuccessToWallet: () -> Unit,
    onBackClick: () -> Unit
) {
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

    fun validateAndSubmit() {
        val cleanMobile = mobileNumber.filter { it.isDigit() }
        val cleanPin = pinCode.filter { it.isDigit() }
        val cleanUpi = upiMobileNumber.filter { it.isDigit() }

        nameError = if (fullName.trim().length < 2) "Enter full name" else null
        mobileError = if (cleanMobile.length != 10) "Enter 10-digit mobile number" else null
        addressError = if (address.trim().length < 5) "Enter complete address" else null
        pinError = if (cleanPin.length != 6) "Enter 6-digit PIN code" else null
        upiError = if (cleanUpi.length != 10) "Enter 10-digit UPI mobile number" else null

        if (listOf(nameError, mobileError, addressError, pinError, upiError).all { it == null } && confirmedDemo) {
            onSubmitForm(
                CustomerDetailsSubmission(
                    fullName = fullName.trim(),
                    mobileNumber = cleanMobile,
                    address = address.trim(),
                    pinCode = cleanPin,
                    upiMobileNumber = cleanUpi,
                    remarks = remarks.trim()
                )
            )
        }
    }

    if (feedback is UiActionFeedback.Success) {
        AlertDialog(
            onDismissRequest = onDismissSuccessToHome,
            containerColor = NavyCard,
            titleContentColor = PureWhite,
            textContentColor = SlateLight,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.TaskAlt,
                    contentDescription = null,
                    tint = EmeraldGlow,
                    modifier = Modifier.size(40.dp)
                )
            },
            title = {
                Text(
                    text = "Demo Form Submitted!",
                    style = MaterialTheme.typography.headlineMedium
                )
            },
            text = {
                Text(
                    text = feedback.message,
                    style = MaterialTheme.typography.bodyLarge
                )
            },
            confirmButton = {
                TextButton(
                    onClick = onDismissSuccessToHome,
                    modifier = Modifier.testTag("form_success_home_button")
                ) {
                    Text("Back to Home", color = EmeraldGlow, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onDismissSuccessToWallet,
                    modifier = Modifier.testTag("form_success_wallet_button")
                ) {
                    Text("View Wallet", color = PureWhite)
                }
            }
        )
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

                // Ad placements remain separate from customer Coins and form submission.
                QuickWinBannerAd(modifier = Modifier.fillMaxWidth())
                QuickWinUnityBannerAd(modifier = Modifier.fillMaxWidth())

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

                        EmeraldPrimaryButton(
                            text = "Submit",
                            onClick = ::validateAndSubmit,
                            enabled = confirmedDemo,
                            icon = Icons.Rounded.TaskAlt,
                            testTag = "customer_form_submit_button"
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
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
    // Extract the official YouTube video ID from Shorts, watch, embed and youtu.be URLs.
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

    val context = LocalContext.current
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
                    settings.mediaPlaybackRequiresUserGesture = false
                    settings.javaScriptCanOpenWindowsAutomatically = false
                    settings.databaseEnabled = true
                    settings.setSupportMultipleWindows(false)
                    settings.loadWithOverviewMode = false
                    settings.useWideViewPort = true
                    settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW
                    setBackgroundColor(android.graphics.Color.BLACK)
                    android.webkit.CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
                    webChromeClient = WebChromeClient()
                    webViewClient = object : WebViewClient() {
                        override fun onReceivedError(
                            view: WebView,
                            request: android.webkit.WebResourceRequest,
                            error: android.webkit.WebResourceError
                        ) {
                            if (request.isForMainFrame) {
                                android.util.Log.e("QuickWinVideo", "YouTube load error: ${error.description}")
                            }
                        }
                    }
                    addJavascriptInterface(object {
                        @JavascriptInterface
                        fun onWatchTimeCompleted() {
                            Handler(Looper.getMainLooper()).post {
                                onVideoCompleted()
                            }
                        }

                        @JavascriptInterface
                        fun onPlayerError(code: Int) {
                            android.util.Log.e("QuickWinVideo", "YouTube player error code: $code")
                        }
                    }, "QuickWinBridge")

                    // Use YouTube's official IFrame Player API. Playback starts from the
                    // user's tap, avoiding WebView autoplay/audio-only failures.
                    val html = """
                        <!doctype html>
                        <html>
                        <head>
                          <meta name="viewport" content="width=device-width, initial-scale=1, maximum-scale=1">
                          <meta name="referrer" content="strict-origin-when-cross-origin">
                          <style>
                            html, body { margin:0; padding:0; width:100%; height:100%;
                              background:#000; overflow:hidden; }
                            #player { position:absolute; inset:0; width:100%; height:100%; }
                            #player iframe { position:absolute; inset:0; width:100% !important;
                              height:100% !important; border:0; display:block; }
                          </style>
                        </head>
                        <body>
                          <div id="player"></div>
                          <script>
                            var player;
                            var completed = false;
                            var watchTimer = null;
                            function reportCompleteOnce() {
                              if (completed) return;
                              completed = true;
                              if (watchTimer) clearInterval(watchTimer);
                              QuickWinBridge.onWatchTimeCompleted();
                            }
                            function startWatchCheck() {
                              if (watchTimer) clearInterval(watchTimer);
                              watchTimer = setInterval(function() {
                                try {
                                  if (!player || completed) return;
                                  var duration = player.getDuration();
                                  var current = player.getCurrentTime();
                                  // Complete only after the actual video timeline reaches its end.
                                  if (duration > 0 && current >= duration - 1.25) {
                                    reportCompleteOnce();
                                  }
                                } catch (e) { }
                              }, 500);
                            }
                            var tag = document.createElement('script');
                            tag.src = 'https://www.youtube.com/iframe_api';
                            document.head.appendChild(tag);
                            function onYouTubeIframeAPIReady() {
                              player = new YT.Player('player', {
                                width: '100%',
                                height: '100%',
                                videoId: '$videoId',
                                host: 'https://www.youtube.com',
                                playerVars: {
                                  playsinline: 1,
                                  controls: 1,
                                  rel: 0,
                                  enablejsapi: 1,
                                  origin: window.location.origin,
                                  autoplay: 0,
                                  mute: 0,
                                  fs: 1,
                                  iv_load_policy: 3,
                                  widget_referrer: 'https://quickwin.app/'
                                },
                                events: {
                                  onReady: function(event) {
                                    // Preserve native player audio controls and user-initiated playback.
                                    var frame = event.target.getIframe();
                                    frame.setAttribute('allow', 'autoplay; encrypted-media; picture-in-picture; fullscreen');
                                    frame.setAttribute('allowfullscreen', 'true');
                                  },
                                  onStateChange: function(event) {
                                    if (event.data === YT.PlayerState.PLAYING) {
                                      startWatchCheck();
                                    } else if (event.data === YT.PlayerState.ENDED) {
                                      reportCompleteOnce();
                                    } else if (watchTimer) {
                                      clearInterval(watchTimer);
                                      watchTimer = null;
                                    }
                                  },
                                  onError: function(event) {
                                    QuickWinBridge.onPlayerError(event.data);
                                  }
                                }
                              });
                            }
                          </script>
                        </body>
                        </html>
                    """.trimIndent()
                    loadDataWithBaseURL("https://quickwin.app/", html, "text/html", "UTF-8", null)
                }
            },
            update = { }
        )
    }
}
