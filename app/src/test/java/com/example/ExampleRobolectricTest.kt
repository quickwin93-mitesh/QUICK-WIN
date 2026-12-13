package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.CustomerDetailsSubmission
import com.example.data.model.QuickWinConstants
import com.example.data.model.UserProfile
import com.example.data.repository.DemoQuickWinRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read app name string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Quick Win", appName)
  }

  @Test
  fun `new user starts with 0 coins and 7 sequential tasks`() = runTest {
    val repo = DemoQuickWinRepository()
    repo.registerDemoUser(
      UserProfile(
        fullName = "Test User",
        mobileNumber = "9876543210",
        address = "Demo Lane",
        pinCode = "110001",
        upiMobileNumber = "9876543210"
      )
    )
    assertEquals(0, repo.walletCoins.value)
    assertEquals(QuickWinConstants.TOTAL_TASKS, repo.getSequentialTasks().size)
  }

  @Test
  fun `withdrawal enforces 50 to 5000 demo coins range`() = runTest {
    val repo = DemoQuickWinRepository()
    repo.loginDemoUser("9876543210")
    repo.completeTaskCycleAndSubmitForm(
      CustomerDetailsSubmission(
        fullName = "Test User",
        mobileNumber = "9876543210",
        address = "Demo Lane",
        pinCode = "110001",
        upiMobileNumber = "9876543210",
        remarks = ""
      )
    )
    assertEquals(100, repo.walletCoins.value)

    val belowMin = repo.submitDemoWithdrawal(49, "9876543210")
    assertTrue(belowMin.isFailure)

    val aboveMax = repo.submitDemoWithdrawal(5001, "9876543210")
    assertTrue(aboveMax.isFailure)

    val valid = repo.submitDemoWithdrawal(50, "9876543210")
    assertTrue(valid.isSuccess)
    assertEquals(50, repo.walletCoins.value)
  }
}
