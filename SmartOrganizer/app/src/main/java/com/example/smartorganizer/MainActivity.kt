package com.example.smartorganizer

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.smartorganizer.theme.SmartOrganizerTheme
import com.example.smartorganizer.ui.navigation.AppNavigation
import com.example.smartorganizer.workers.ReminderWorker
import dagger.hilt.android.AndroidEntryPoint
import java.util.concurrent.TimeUnit

import javax.inject.Inject
import com.example.smartorganizer.auth.GoogleAuthManager

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

  @Inject
  lateinit var googleAuthManager: GoogleAuthManager

  private val requestPermissionLauncher = registerForActivityResult(
    ActivityResultContracts.RequestPermission()
  ) { isGranted: Boolean ->
    if (isGranted) {
      scheduleReminders()
    }
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        requestPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
    } else {
        scheduleReminders()
    }

    enableEdgeToEdge()
    setContent {
      SmartOrganizerTheme {
        AppNavigation(googleAuthManager = googleAuthManager)
      }
    }
  }

  private fun scheduleReminders() {
    val reminderWorkRequest = PeriodicWorkRequestBuilder<ReminderWorker>(
        12, TimeUnit.HOURS // Run twice a day
    ).build()

    WorkManager.getInstance(applicationContext).enqueueUniquePeriodicWork(
        "ReminderWorker",
        androidx.work.ExistingPeriodicWorkPolicy.KEEP,
        reminderWorkRequest
    )
  }
}
