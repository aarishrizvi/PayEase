package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.ScheduledPayment
import kotlinx.coroutines.flow.Flow

@Dao
interface ScheduledPaymentDao {
    @Query("SELECT * FROM scheduled_payments ORDER BY nextRun ASC")
    fun getAllScheduledPayments(): Flow<List<ScheduledPayment>>

    @Query("SELECT * FROM scheduled_payments WHERE id = :id LIMIT 1")
    suspend fun getScheduledPaymentById(id: String): ScheduledPayment?

    @Query("SELECT * FROM scheduled_payments WHERE enabled = 1 AND nextRun <= :currentTime")
    suspend fun getDuePayments(currentTime: Long): List<ScheduledPayment>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(payment: ScheduledPayment)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(payments: List<ScheduledPayment>)

    @Query("UPDATE scheduled_payments SET enabled = :enabled WHERE id = :id")
    suspend fun setEnabled(id: String, enabled: Boolean)

    @Query("UPDATE scheduled_payments SET lastRun = :lastRun, nextRun = :nextRun WHERE id = :id")
    suspend fun updateExecution(id: String, lastRun: Long, nextRun: Long)

    @Query("DELETE FROM scheduled_payments WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM scheduled_payments")
    suspend fun clearScheduled()
}
