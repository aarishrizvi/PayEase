package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class SplitStatus {
    ACTIVE,
    SETTLED
}

enum class MemberPaymentStatus {
    PENDING,
    PAID
}

@Entity(tableName = "split_groups")
data class SplitGroup(
    @PrimaryKey val id: String,
    val ownerId: String,
    val name: String,
    val totalAmount: Double,
    val note: String = "",
    val createdTimestamp: Long = System.currentTimeMillis(),
    val status: SplitStatus = SplitStatus.ACTIVE
)

@Entity(tableName = "group_members")
data class GroupMember(
    @PrimaryKey val id: String,
    val groupId: String,
    val name: String,
    val contact: String,
    val amountOwed: Double,
    val paymentStatus: MemberPaymentStatus = MemberPaymentStatus.PENDING,
    val paidTimestamp: Long? = null,
    val remindersSent: Int = 0
)
