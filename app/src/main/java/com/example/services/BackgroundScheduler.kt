package com.example.services

import android.content.Context
import android.util.Log
import com.example.data.repository.PayEaseRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Lightweight scheduler service that periodically evaluates due recurring payments
 * and handles smart payment simulation runs.
 */
class BackgroundScheduler(
    private val repository: PayEaseRepository
) {
    private val scope = CoroutineScope(Dispatchers.IO + Job())
    private var schedulerJob: Job? = null

    fun start() {
        if (schedulerJob?.isActive == true) return
        schedulerJob = scope.launch {
            while (isActive) {
                try {
                    checkAndProcessDuePayments()
                } catch (e: Exception) {
                    Log.e("BackgroundScheduler", "Error in scheduler cycle: ${e.message}")
                }
                // Check every 60 seconds
                delay(60_000L)
            }
        }
    }

    fun stop() {
        schedulerJob?.cancel()
    }

    suspend fun checkAndProcessDuePayments() {
        val currentTime = System.currentTimeMillis()
        val allPayments = repository.allScheduledPaymentsFlow.firstOrNull() ?: return
        val duePayments = allPayments.filter { it.enabled && it.nextRun <= currentTime }

        for (payment in duePayments) {
            repository.executeScheduledPaymentNow(payment)
        }
    }
}
