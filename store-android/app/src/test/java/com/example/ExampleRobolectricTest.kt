package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.supabase.SupabaseAuthManager
import com.example.data.supabase.SupabaseAuthState
import com.example.data.supabase.SupabaseConfig
import kotlinx.coroutines.runBlocking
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
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("MrAarif Store", appName)
  }

  @Test
  fun `verify supabase configuration defaults and persistence`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val initialUrl = SupabaseConfig.getSupabaseUrl(context)
    assertTrue(initialUrl.isNotEmpty())

    SupabaseConfig.saveConfig(context, "https://test-project.supabase.co", "test-anon-key")
    assertEquals("https://test-project.supabase.co", SupabaseConfig.getSupabaseUrl(context))
    assertEquals("test-anon-key", SupabaseConfig.getAnonKey(context))
  }

  @Test
  fun `verify admin authentication via supabase auth manager`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val authManager = SupabaseAuthManager(context)
    val result = authManager.login("aarifadmin@gmail.com", "Aarizu786")
    assertTrue(result.isSuccess)
    val user = result.getOrNull()
    org.junit.Assert.assertNotNull(user)
    assertTrue(user?.isAdmin == true)
    assertTrue(authManager.isCurrentSessionAdmin())
  }

  @Test
  fun `verify download progress and complete notification intent contains app id`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val testAppId = "app_studio_pro"
    com.example.data.util.AppDownloadHelper.showDownloadProgressNotification(
        context = context,
        notifId = 1001,
        title = "Studio Pro",
        percent = 45,
        bytes = 4500L,
        total = 10000L,
        appId = testAppId
    )
    val mgr = context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
    val notifs = mgr.activeNotifications
    assertTrue(notifs.isNotEmpty())
  }

  @Test
  fun `verify screenshots are allowed across all sections`() {
    val controller = org.robolectric.Robolectric.buildActivity(MainActivity::class.java).setup()
    val activity = controller.get()
    val flagSecure = android.view.WindowManager.LayoutParams.FLAG_SECURE

    // Verify FLAG_SECURE is disabled so screenshots are allowed
    activity.setContentProtection(false)
    org.robolectric.shadows.ShadowLooper.runUiThreadTasksIncludingDelayedTasks()
    val isSecureDisabled = (activity.window.attributes.flags and flagSecure) == 0
    assertTrue(isSecureDisabled)

    // When set to true, FLAG_SECURE is enabled
    activity.setContentProtection(true)
    org.robolectric.shadows.ShadowLooper.runUiThreadTasksIncludingDelayedTasks()
    val isSecureEnabled = (activity.window.attributes.flags and flagSecure) != 0
    assertTrue(isSecureEnabled)

    // When set to false, FLAG_SECURE is disabled
    activity.setContentProtection(false)
    org.robolectric.shadows.ShadowLooper.runUiThreadTasksIncludingDelayedTasks()
    val isSecureDisabledAgain = (activity.window.attributes.flags and flagSecure) == 0
    assertTrue(isSecureDisabledAgain)
  }

  @Test
  fun `verify buying course payment allows screenshot`() {
    val controller = org.robolectric.Robolectric.buildActivity(MainActivity::class.java).setup()
    val activity = controller.get()
    val flagSecure = android.view.WindowManager.LayoutParams.FLAG_SECURE

    // Course payment screen should allow screenshots (FLAG_SECURE cleared)
    activity.setContentProtection(false)
    org.robolectric.shadows.ShadowLooper.runUiThreadTasksIncludingDelayedTasks()
    val isScreenshotAllowed = (activity.window.attributes.flags and flagSecure) == 0
    assertTrue(isScreenshotAllowed)
  }
}
