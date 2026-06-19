package com.example.smartorganizer.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartorganizer.auth.CalendarIntegrationService
import com.example.smartorganizer.auth.GoogleAuthManager
import com.example.smartorganizer.data.model.Payment
import com.example.smartorganizer.data.model.Source
import com.example.smartorganizer.data.local.PaymentDao
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class IntegrationsViewModel @Inject constructor(
    private val googleAuthManager: GoogleAuthManager,
    private val calendarIntegrationService: CalendarIntegrationService,
    private val paymentDao: PaymentDao
) : ViewModel() {

    private val _signedInAccount = MutableStateFlow<GoogleSignInAccount?>(null)
    val signedInAccount: StateFlow<GoogleSignInAccount?> = _signedInAccount

    private val _syncStatus = MutableStateFlow<String>("")
    val syncStatus: StateFlow<String> = _syncStatus

    init {
        _signedInAccount.value = googleAuthManager.getLastSignedInAccount()
    }

    fun setSignedInAccount(account: GoogleSignInAccount?) {
        _signedInAccount.value = account
    }

    fun syncCalendar() {
        val account = _signedInAccount.value ?: return
        _syncStatus.value = "Syncing..."
        
        viewModelScope.launch {
            try {
                val events = calendarIntegrationService.getUpcomingEvents(account)
                var importedCount = 0
                events.forEach { event ->
                    val title = event.summary ?: ""
                    if (title.contains("payment", ignoreCase = true) || title.contains("bill", ignoreCase = true)) {
                        val startTimeMs = event.start?.dateTime?.value ?: event.start?.date?.value
                        if (startTimeMs != null) {
                            paymentDao.insertPayment(
                                Payment(
                                    title = title,
                                    amount = 0.0,
                                    dueDateMillis = startTimeMs,
                                    isPaid = false,
                                    provider = "Google Calendar",
                                    source = Source.CALENDAR
                                )
                            )
                            importedCount++
                        }
                    }
                }
                _syncStatus.value = "Sync complete. Imported $importedCount payments."
            } catch (e: Exception) {
                e.printStackTrace()
                _syncStatus.value = "Sync failed: ${e.message}"
            }
        }
    }
}
