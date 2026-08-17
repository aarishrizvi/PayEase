package com.example.data.remote

import android.util.Log
import com.example.data.model.Budget
import com.example.data.model.GroupMember
import com.example.data.model.ScheduledPayment
import com.example.data.model.SplitGroup
import com.example.data.model.Transaction
import com.example.data.model.UserProfile
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/**
 * Service for syncing PayEase entities to Cloud Firestore.
 * If Firebase is uninitialized or network is offline, gracefully records locally and skips cloud sync without failing.
 */
class FirestoreSyncService {

    private val firestore: FirebaseFirestore? by lazy {
        try {
            FirebaseFirestore.getInstance()
        } catch (e: Exception) {
            Log.w("FirestoreSyncService", "Firebase Firestore unavailable or not configured: ${e.message}")
            null
        }
    }

    suspend fun syncUserProfile(profile: UserProfile): Boolean = withContext(Dispatchers.IO) {
        val db = firestore ?: return@withContext false
        try {
            val userMap = mapOf(
                "id" to profile.id,
                "name" to profile.name,
                "phone" to profile.phone,
                "email" to profile.email,
                "upiId" to profile.upiId,
                "avatar" to profile.avatar,
                "mockBankName" to profile.mockBankName,
                "mockAccountNumber" to profile.mockAccountNumber,
                "mockBalance" to profile.mockBalance,
                "createdTimestamp" to profile.createdTimestamp
            )
            db.collection("users").document(profile.id).set(userMap).await()
            true
        } catch (e: Exception) {
            Log.d("FirestoreSyncService", "Offline or sync skipped for user profile: ${e.message}")
            false
        }
    }

    suspend fun syncTransaction(transaction: Transaction): Boolean = withContext(Dispatchers.IO) {
        val db = firestore ?: return@withContext false
        try {
            val txMap = mapOf(
                "id" to transaction.id,
                "userId" to transaction.userId,
                "type" to transaction.type.name,
                "amount" to transaction.amount,
                "counterparty" to transaction.counterparty,
                "counterpartyUpiId" to transaction.counterpartyUpiId,
                "category" to transaction.category.name,
                "note" to transaction.note,
                "status" to transaction.status.name,
                "timestamp" to transaction.timestamp,
                "transactionReference" to transaction.transactionReference,
                "utrNumber" to transaction.utrNumber,
                "paymentMode" to transaction.paymentMode
            )
            db.collection("transactions").document(transaction.id).set(txMap).await()
            true
        } catch (e: Exception) {
            Log.d("FirestoreSyncService", "Offline or sync skipped for transaction: ${e.message}")
            false
        }
    }

    suspend fun syncBudget(budget: Budget): Boolean = withContext(Dispatchers.IO) {
        val db = firestore ?: return@withContext false
        try {
            val budgetMap = mapOf(
                "id" to budget.id,
                "userId" to budget.userId,
                "month" to budget.month,
                "amount" to budget.amount,
                "warningThreshold" to budget.warningThreshold,
                "spentAmount" to budget.spentAmount,
                "createdTimestamp" to budget.createdTimestamp
            )
            db.collection("budgets").document(budget.id).set(budgetMap).await()
            true
        } catch (e: Exception) {
            Log.d("FirestoreSyncService", "Offline or sync skipped for budget: ${e.message}")
            false
        }
    }

    suspend fun syncSplitGroup(group: SplitGroup, members: List<GroupMember>): Boolean = withContext(Dispatchers.IO) {
        val db = firestore ?: return@withContext false
        try {
            val groupMap = mapOf(
                "id" to group.id,
                "ownerId" to group.ownerId,
                "name" to group.name,
                "totalAmount" to group.totalAmount,
                "note" to group.note,
                "status" to group.status.name,
                "createdTimestamp" to group.createdTimestamp
            )
            db.collection("splitGroups").document(group.id).set(groupMap).await()

            for (m in members) {
                val memberMap = mapOf(
                    "id" to m.id,
                    "groupId" to m.groupId,
                    "name" to m.name,
                    "contact" to m.contact,
                    "amountOwed" to m.amountOwed,
                    "paymentStatus" to m.paymentStatus.name,
                    "paidTimestamp" to m.paidTimestamp,
                    "remindersSent" to m.remindersSent
                )
                db.collection("groupMembers").document(m.id).set(memberMap).await()
            }
            true
        } catch (e: Exception) {
            Log.d("FirestoreSyncService", "Offline or sync skipped for split group: ${e.message}")
            false
        }
    }

    suspend fun syncScheduledPayment(payment: ScheduledPayment): Boolean = withContext(Dispatchers.IO) {
        val db = firestore ?: return@withContext false
        try {
            val paymentMap = mapOf(
                "id" to payment.id,
                "userId" to payment.userId,
                "recipient" to payment.recipient,
                "recipientUpiId" to payment.recipientUpiId,
                "amount" to payment.amount,
                "frequency" to payment.frequency.name,
                "nextRun" to payment.nextRun,
                "lastRun" to payment.lastRun,
                "category" to payment.category.name,
                "note" to payment.note,
                "enabled" to payment.enabled
            )
            db.collection("scheduledPayments").document(payment.id).set(paymentMap).await()
            true
        } catch (e: Exception) {
            Log.d("FirestoreSyncService", "Offline or sync skipped for scheduled payment: ${e.message}")
            false
        }
    }
}
