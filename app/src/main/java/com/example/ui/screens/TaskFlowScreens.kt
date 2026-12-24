package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PinDrop
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.Checkbox
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.example.QuickWinLocalStore
import com.example.data.model.UserProfile
import com.example.ui.components.DemoPrototypeBanner
import com.example.ui.components.EmeraldPrimaryButton
import com.example.ui.components.NavySecondaryButton
import com.example.ui.components.NavyTextField
import com.example.ui.components.QuickWinBackTopBar
import com.example.ui.components.QuickWinLanguagePicker
import com.example.ui.state.QuickWinLanguage
import com.example.ui.components.QuickWinBannerAd
import com.example.ui.state.UiActionFeedback
import com.example.ui.navigation.QuickWinRoutes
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SequentialTaskScreen(
    task: TaskStep,
    cycleNumber: Int,
    walletBalanceCents: Int,
    pendingRewardCents: Int,
    selectedOption: String?,
    onSelectOption: (String) -> Unit,
    onNextClick: () -> Unit,
    onMenuNavigate: (String) -> Unit,
    completedTaskAds: Int,
    taskAdLoading: Boolean,
    onStartTaskAd: (Int) -> Unit
) {
    var videoCompleted by rememberSaveable(task.stepNumber, cycleNumber) { mutableStateOf(QuickWinLocalStore.preferences()?.getBoolean("task_${cycleNumber}_${task.stepNumber}_video1_v2", false) ?: false) }
    var secondVideoCompleted by rememberSaveable(task.stepNumber, cycleNumber) { mutableStateOf(QuickWinLocalStore.preferences()?.getBoolean("task_${cycleNumber}_${task.stepNumber}_video2_v2", false) ?: false) }
    val totalSteps = QuickWinConstants.TOTAL_TASKS
    val progress = task.stepNumber.toFloat() / totalSteps.toFloat()
    val allTaskAdsCompleted = completedTaskAds >= 3
    var taskMenuExpanded by remember { mutableStateOf(false) }
    var showTaskCongratulations by rememberSaveable(task.stepNumber, cycleNumber) { mutableStateOf(false) }

    if (showTaskCongratulations) {
        AlertDialog(
            onDismissRequest = { showTaskCongratulations = false },
            containerColor = NavyCard,
            titleContentColor = PureWhite,
            textContentColor = SlateLight,
            title = { Text(QuickWinLanguage.text("Congratulations!")) },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CelebrationConfetti()
                    Text(QuickWinLanguage.text("+${com.example.data.model.formatUsd(pendingRewardCents)}"), style = MaterialTheme.typography.headlineLarge, color = EmeraldGlow, fontWeight = FontWeight.ExtraBold)
                    Text(QuickWinLanguage.text("has been added to Pending Rewards."), color = SlateLight)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showTaskCongratulations = false
                        onNextClick()
                    }
                ) {
                    Text(QuickWinLanguage.text("Continue"), color = EmeraldGlow, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    Scaffold(
        containerColor = NavyDeep,
        topBar = {
            CenterAlignedTopAppBar(
                navigationIcon = { },
                title = {
                    Text(
                        text = "${QuickWinLanguage.text("Wallet")}: ${com.example.data.model.formatUsd(walletBalanceCents)}",
                        color = PureWhite,
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    Box {
                        IconButton(onClick = { taskMenuExpanded = true }) {
                            Icon(Icons.Rounded.MoreVert, contentDescription = "More options", tint = PureWhite)
                        }
                        DropdownMenu(
                            expanded = taskMenuExpanded,
                            onDismissRequest = { taskMenuExpanded = false }
                        ) {
                            listOf(
                                "Home Screen" to QuickWinRoutes.HOME,
                                "Wallet" to QuickWinRoutes.WALLET,
                                "Transfer / Withdrawal" to QuickWinRoutes.WITHDRAWAL,
                                "Transaction History" to QuickWinRoutes.TRANSACTION_HISTORY,
                                "Terms & Conditions" to QuickWinRoutes.TERMS,
                                "Contact Us" to QuickWinRoutes.CONTACT
                            ).forEach { (label, route) ->
                                DropdownMenuItem(
                                    text = { Text(QuickWinLanguage.text(label)) },
                                    onClick = {
                                        taskMenuExpanded = false
                                        onMenuNavigate(route)
                                    }
                                )
                            }
                            QuickWinLanguagePicker()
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
                                text = QuickWinLanguage.text("Task ${task.stepNumber} of $totalSteps"),
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite
                            )
                            Text(
                                text = QuickWinLanguage.text("${(progress * 100).toInt()}%"),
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
                                        text = QuickWinLanguage.text("$step"),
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
                            horizontalArrangement = Arrangement.End,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = QuickWinLanguage.text("Reward: $0.01"),
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldGlow
                            )
                        }

                        Text(
                            text = listOf("Every step brings new opportunities.", "Stay focused and keep moving forward.", "Small efforts create big results.", "Believe in yourself and your journey.", "Consistency is the key to success.", "Keep learning, keep growing.", "Finish strong and celebrate your progress.")[task.stepNumber - 1],
                            style = MaterialTheme.typography.titleMedium,
                            color = EmeraldGlow,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )

                        TaskAdStepBox(
                            adNumber = 1,
                            completed = completedTaskAds >= 1,
                            active = completedTaskAds == 0 && !taskAdLoading,
                            loading = completedTaskAds == 0 && taskAdLoading,
                            enabled = completedTaskAds == 0 && !taskAdLoading,
                            onClick = { onStartTaskAd(0) }
                        )

                        if (completedTaskAds >= 1 && task.youtubeVideoUrl.isNotBlank()) {
                            Text(
                                text = QuickWinLanguage.text("Watch this video inside QUICK WIN"),
                                style = MaterialTheme.typography.labelSmall,
                                color = SlateLight,
                                fontWeight = FontWeight.Medium
                            )
                            QuickWinYouTubePlayer(
                                videoUrl = task.youtubeVideoUrl,
                                onVideoCompleted = {
                                    videoCompleted = true
                                    QuickWinLocalStore.preferences()?.edit()?.putBoolean("task_${cycleNumber}_${task.stepNumber}_video1_v2", true)?.apply()
                                }
                            )
                            TaskRequirementStatus(
                                label = QuickWinLanguage.text("Video 1 Status"),
                                complete = videoCompleted,
                                waitingText = "Watch 35 seconds of active video playback"
                            )
                        }

                        if (completedTaskAds >= 1) {
                            TaskAdStepBox(
                                adNumber = 2,
                                completed = completedTaskAds >= 2,
                                active = videoCompleted && completedTaskAds == 1 && !taskAdLoading,
                                loading = videoCompleted && completedTaskAds == 1 && taskAdLoading,
                                enabled = videoCompleted && completedTaskAds == 1 && !taskAdLoading,
                                onClick = { onStartTaskAd(1) }
                            )
                        }

                        if (completedTaskAds >= 2 && task.secondYoutubeVideoUrl.isNotBlank()) {
                            Text(
                                text = QuickWinLanguage.text("Watch this video inside QUICK WIN"),
                                style = MaterialTheme.typography.labelSmall,
                                color = SlateLight,
                                fontWeight = FontWeight.Medium
                            )
                            QuickWinYouTubePlayer(
                                videoUrl = task.secondYoutubeVideoUrl,
                                onVideoCompleted = {
                                    secondVideoCompleted = true
                                    QuickWinLocalStore.preferences()?.edit()?.putBoolean("task_${cycleNumber}_${task.stepNumber}_video2_v2", true)?.apply()
                                }
                            )
                            TaskRequirementStatus(
                                label = QuickWinLanguage.text("Video 2 Status"),
                                complete = secondVideoCompleted,
                                waitingText = "Watch 35 seconds of active video playback"
                            )
                        }

                        if (completedTaskAds >= 2) {
                            TaskAdStepBox(
                                adNumber = 3,
                                completed = completedTaskAds >= 3,
                                active = secondVideoCompleted && completedTaskAds == 2 && !taskAdLoading,
                                loading = secondVideoCompleted && completedTaskAds == 2 && taskAdLoading,
                                enabled = secondVideoCompleted && completedTaskAds == 2 && !taskAdLoading,
                                onClick = { onStartTaskAd(2) }
                            )
                        }

                        Text(
                            text = QuickWinLanguage.text("Complete both 35-second videos and all three ads in order to unlock the next task. Each completed task adds $0.01 to Pending Rewards."),
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateMuted
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))


                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.weight(1.4f)) {
                        EmeraldPrimaryButton(
                            text = if (task.stepNumber < totalSteps) {
                                "Next: Task ${task.stepNumber + 1}"
                            } else {
                                "Continue to Form"
                            },
                            onClick = {
                                task.options.firstOrNull()?.let(onSelectOption)
                                showTaskCongratulations = true
                            },
                            enabled = videoCompleted && secondVideoCompleted && allTaskAdsCompleted,
                            icon = Icons.AutoMirrored.Rounded.ArrowForward,
                            testTag = "task_next_button"
                        )
                    }
                }

                if (selectedOption == null) {
                    Text(
                        text = when {
                            completedTaskAds == 0 -> "Complete Watch Ad 1 to unlock Video 1."
                            !videoCompleted -> "Watch Video 1 for 35 seconds to unlock Watch Ad 2."
                            completedTaskAds == 1 -> "Complete Watch Ad 2 to unlock Video 2."
                            !secondVideoCompleted -> "Watch Video 2 for 35 seconds to unlock Watch Ad 3."
                            completedTaskAds < 3 -> "Complete Watch Ad 3 to unlock the next task."
                            else -> "All task steps are complete."
                        },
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
        if (!isSubmitting && !cycleSubmitted) {
            submitAdError = null
            isSubmitting = true
            onSubmitForm(
                CustomerDetailsSubmission(
                    fullName = fullName,
                    mobileNumber = mobileNumber,
                    address = "",
                    pinCode = "",
                    upiMobileNumber = "",
                    remarks = remarks
                )
            ) { adsReady ->
                if (!adsReady) {
                    isSubmitting = false
                    submitAdError = "The ad could not be completed. Please try Submit again."
                }
            }
        }
    }

    Scaffold(
        containerColor = NavyDeep,
        topBar = {
            QuickWinBackTopBar(
                title = QuickWinLanguage.text("Final Submit"),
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
                            text = QuickWinLanguage.text("All 7 Tasks Completed! Review your details and claim your reward."),
                            style = MaterialTheme.typography.bodyMedium,
                            color = PureWhite
                        )
                    }
                }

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
                            text = QuickWinLanguage.text("Final Details"),
                            style = MaterialTheme.typography.titleLarge,
                            color = PureWhite
                        )

                        NavyTextField(
                            value = fullName,
                            onValueChange = { fullName = it },
                            label = QuickWinLanguage.text("Your Name"),
                            placeholder = QuickWinLanguage.text("Your registered name"),
                            leadingIcon = Icons.Rounded.Person
                        )
                        NavyTextField(
                            value = mobileNumber,
                            onValueChange = { mobileNumber = it },
                            label = QuickWinLanguage.text("Mobile Number or Email"),
                            placeholder = QuickWinLanguage.text("Your registered mobile number or email"),
                            leadingIcon = Icons.Rounded.PhoneAndroid
                        )
                        NavyTextField(
                            value = remarks,
                            onValueChange = { remarks = it },
                            label = QuickWinLanguage.text("Message (Optional)"),
                            placeholder = QuickWinLanguage.text("Write a message"),
                            leadingIcon = Icons.Rounded.EditNote,
                            singleLine = false,
                            maxLines = 3
                        )

                        if (submitAdError != null || feedback is UiActionFeedback.Error) {
                            Text(
                                text = submitAdError ?: (feedback as? UiActionFeedback.Error)?.message.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateLight
                            )
                        }
                        if (cycleSubmitted) {
                            AlertDialog(
                                onDismissRequest = {},
                                containerColor = NavyCard,
                                titleContentColor = PureWhite,
                                textContentColor = SlateLight,
                                title = { Text(QuickWinLanguage.text("Transfer Successful")) },
                                text = {
                                    TransferCelebrationContent()
                                },
                                confirmButton = {
                                    TextButton(onClick = onCycleCompleted) {
                                        Text(QuickWinLanguage.text("Continue to Task 1"), color = EmeraldGlow, fontWeight = FontWeight.Bold)
                                    }
                                }
                            )
                        } else {
                            EmeraldPrimaryButton(
                                text = QuickWinLanguage.text(if (isSubmitting) "Please wait..." else "Submit & Claim Reward"),
                                onClick = ::validateAndSubmit,
                                enabled = !isSubmitting && !cycleSubmitted,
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
                    text = QuickWinLanguage.text("Watch Ad $adNumber"),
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

    // Use YouTube's supported IFrame Player API instead of loading the mobile
    // Shorts webpage. The Shorts webpage often renders only its thumbnail in WebView.
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AndroidView(
            modifier = Modifier
                .fillMaxWidth()
                .height(680.dp)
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

                        @JavascriptInterface
                        fun onYouTubePlayerError(errorCode: Int) {
                            android.util.Log.e("QuickWinVideo", "YouTube IFrame player error: $errorCode")
                        }
                    }, "QuickWinBridge")

                    webViewClient = object : WebViewClient() {
                        override fun onReceivedError(
                            view: WebView,
                            request: android.webkit.WebResourceRequest,
                            error: android.webkit.WebResourceError
                        ) {
                            if (request.isForMainFrame) {
                                android.util.Log.e("QuickWinVideo", "YouTube player page error: ${error.description}")
                            }
                        }
                    }

                    val playerHtml = """
                        <!doctype html>
                        <html>
                        <head>
                          <meta name="viewport" content="width=device-width, initial-scale=1, maximum-scale=1">
                          <meta name="referrer" content="strict-origin-when-cross-origin">
                          <style>
                            html, body { margin:0; padding:0; width:100%; height:100%; background:#000; overflow:hidden; }
                            #player { width:100%; height:100%; }
                            #qwPlayButton {
                              position:absolute; z-index:20; left:50%; top:50%;
                              transform:translate(-50%,-50%); border:0; border-radius:28px;
                              padding:14px 24px; background:#16a765; color:#fff;
                              font-size:16px; font-weight:700; letter-spacing:.5px;
                            }
                            #qwStatus {
                              position:absolute; z-index:21; left:8px; right:8px; bottom:8px;
                              color:#fff; background:rgba(0,0,0,.72); padding:6px 8px;
                              font:12px sans-serif; text-align:center; display:none;
                            }
                          </style>
                        </head>
                        <body>
                          <div id="player"></div>
                          <button id="qwPlayButton" type="button" onclick="qwStartPlayback()" disabled>▶  TAP TO PLAY</button>
                          <div id="qwStatus"></div>
                          <script>
                            var qwPlayer;
                            var qwPlayedSeconds = 0;
                            var qwLastVideoTime = null;
                            var qwCompleted = false;
                            var qwPlayerState = -1;

                            function qwStartPlayback() {
                              if (qwPlayer && typeof qwPlayer.playVideo === 'function') {
                                qwPlayer.playVideo();
                                document.getElementById('qwStatus').style.display = 'none';
                              } else {
                                document.getElementById('qwStatus').textContent = 'Connecting to YouTube player…';
                                document.getElementById('qwStatus').style.display = 'block';
                              }
                            }

                            function onYouTubeIframeAPIReady() {
                              qwPlayer = new YT.Player('player', {
                                width: '100%',
                                height: '100%',
                                videoId: '$videoId',
                                playerVars: {
                                  playsinline: 1,
                                  controls: 1,
                                  rel: 0,
                                  fs: 1,
                                  enablejsapi: 1,
                                  origin: 'https://quickwin.local'
                                },
                                events: {
                                  onReady: function() {
                                    document.getElementById('qwPlayButton').disabled = false;
                                    document.getElementById('qwStatus').style.display = 'none';
                                    setInterval(function() {
                                      if (!qwPlayer || qwCompleted || qwPlayerState !== YT.PlayerState.PLAYING) return;
                                      var current = qwPlayer.getCurrentTime();
                                      if (qwLastVideoTime !== null) {
                                        var delta = current - qwLastVideoTime;
                                        // Count only normally advancing playback; seeking and buffering do not count.
                                        if (delta > 0 && delta <= 1.5) qwPlayedSeconds += delta;
                                      }
                                      qwLastVideoTime = current;
                                      if (qwPlayedSeconds >= 35) {
                                        qwCompleted = true;
                                        QuickWinBridge.onThirtyFiveSecondsPlayed();
                                      }
                                    }, 250);
                                  },
                                  onStateChange: function(event) {
                                    qwPlayerState = event.data;
                                    var playButton = document.getElementById('qwPlayButton');
                                    if (event.data === YT.PlayerState.PLAYING) {
                                      qwLastVideoTime = qwPlayer.getCurrentTime();
                                      playButton.style.display = 'none';
                                      document.getElementById('qwStatus').style.display = 'none';
                                    } else {
                                      qwLastVideoTime = null;
                                      if (event.data === YT.PlayerState.PAUSED || event.data === YT.PlayerState.ENDED) {
                                        playButton.style.display = 'block';
                                      }
                                    }
                                  },
                                  onError: function(event) {
                                    document.getElementById('qwStatus').textContent =
                                      'YouTube could not play this video here (error ' + event.data + ').';
                                    document.getElementById('qwStatus').style.display = 'block';
                                    QuickWinBridge.onYouTubePlayerError(event.data);
                                  }
                                }
                              });
                            }
                          </script>
                          <script src="https://www.youtube.com/iframe_api"></script>
                        </body>
                        </html>
                    """.trimIndent()
                    loadDataWithBaseURL(
                        "https://quickwin.local",
                        playerHtml,
                        "text/html",
                        "UTF-8",
                        null
                    )
                }
            },
            update = { }
        )
    }
}

@Composable
private fun CelebrationConfetti() {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = tween(durationMillis = 4200))
    }
    val palette = listOf(
        Color(0xFF21D07A), Color(0xFFFFD166), Color(0xFF56CCF2),
        Color(0xFFFF6B6B), Color(0xFFB388FF), Color(0xFFFFFFFF)
    )
    Canvas(modifier = Modifier.fillMaxWidth().height(92.dp)) {
        for (i in 0 until 48) {
            val phase = ((i * 37) % 100) / 100f
            val xFraction = ((i * 61) % 100) / 100f
            val yFraction = (phase + progress.value * (0.75f + (i % 5) * 0.08f)) % 1.15f
            drawCircle(
                color = palette[i % palette.size].copy(alpha = if (yFraction > 1f) 0f else 0.95f),
                radius = 3.2f + (i % 4),
                center = Offset(size.width * xFraction, size.height * yFraction)
            )
        }
        val burstRadius = 8f + progress.value * 34f
        drawCircle(Color(0xFFFFD166).copy(alpha = 1f - progress.value), burstRadius, Offset(size.width * 0.18f, size.height * 0.34f), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.5f))
        drawCircle(Color(0xFF56CCF2).copy(alpha = 1f - progress.value), burstRadius * 0.8f, Offset(size.width * 0.82f, size.height * 0.28f), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.5f))
    }
}

@Composable
private fun TransferCelebrationContent() {
    val amount = remember { Animatable(0f) }
    val scale = remember { Animatable(0.72f) }
    LaunchedEffect(Unit) {
        scale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
        amount.animateTo(7f, animationSpec = tween(durationMillis = 1200))
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF3B2B08), NavyCard, NavyCard)
                )
            )
            .padding(18.dp)
    ) {
        CelebrationConfetti()
        Text(QuickWinLanguage.text("TRANSFER SUCCESSFUL"),
            style = MaterialTheme.typography.titleMedium,
            color = Color(0xFFFFD76A),
            fontWeight = FontWeight.ExtraBold
        )
        Text(QuickWinLanguage.text("+${com.example.data.model.formatUsd(amount.value.toInt())}"),
            style = MaterialTheme.typography.headlineLarge,
            color = Color(0xFFFFD76A),
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier
                .padding(vertical = 4.dp)
                .then(Modifier)
        )
        Text(QuickWinLanguage.text("Added to Wallet"), color = PureWhite, fontWeight = FontWeight.Bold)
        Text(QuickWinLanguage.text("Your next cycle starts from Task 1"), color = SlateLight)
    }
}
