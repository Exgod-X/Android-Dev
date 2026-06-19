package com.example.smartorganizer.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartorganizer.data.local.PaymentDao
import com.example.smartorganizer.data.model.Payment
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PaymentViewModel @Inject constructor(
    private val paymentDao: PaymentDao
) : ViewModel() {

    val allPayments: StateFlow<List<Payment>> = paymentDao.getAllPayments()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val upcomingPayments: StateFlow<List<Payment>> = paymentDao.getUpcomingPayments()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addPayment(payment: Payment) {
        viewModelScope.launch {
            paymentDao.insertPayment(payment)
        }
    }

    fun updatePayment(payment: Payment) {
        viewModelScope.launch {
            paymentDao.updatePayment(payment)
        }
    }

    fun markAsPaid(payment: Payment) {
        viewModelScope.launch {
            paymentDao.updatePayment(payment.copy(isPaid = true))
        }
    }

    fun deletePayment(payment: Payment) {
        viewModelScope.launch {
            paymentDao.deletePayment(payment)
        }
    }
}
