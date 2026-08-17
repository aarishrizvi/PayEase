package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: String = "user_default",
    val name: String = "Alex Rivera",
    val phone: String = "+91 98765 43210",
    val email: String = "alex.rivera@example.com",
    val upiId: String = "alex@payease",
    val avatar: String = "avatar_1",
    val mockBankName: String = "PayEase Demo Bank",
    val mockAccountNumber: String = "XXXX XXXX 8492",
    val mockIfsc: String = "PEAS0001089",
    val mockBalance: Double = 50000.00,
    val upiPin: String = "1234",
    val isDemoMode: Boolean = false,
    val createdTimestamp: Long = System.currentTimeMillis(),
    val notificationsEnabled: Boolean = true
)
