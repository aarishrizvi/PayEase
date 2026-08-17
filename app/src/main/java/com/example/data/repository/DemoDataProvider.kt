package com.example.data.repository

import com.example.data.model.Budget
import com.example.data.model.ExpenseCategory
import com.example.data.model.GroupMember
import com.example.data.model.MemberPaymentStatus
import com.example.data.model.NotificationItem
import com.example.data.model.NotificationType
import com.example.data.model.PaymentFrequency
import com.example.data.model.ScheduledPayment
import com.example.data.model.SplitGroup
import com.example.data.model.SplitStatus
import com.example.data.model.Transaction
import com.example.data.model.TransactionStatus
import com.example.data.model.TransactionType
import com.example.data.model.UserProfile
import java.util.UUID

object DemoDataProvider {

    fun getDemoUserProfile(): UserProfile {
        return UserProfile(
            id = "demo_user_001",
            name = "Arish Rizvi",
            phone = "+91 98765 43210",
            email = "arish.rizvi@payease.demo",
            upiId = "arish@payease",
            avatar = "avatar_1",
            mockBankName = "PayEase Demo Bank",
            mockAccountNumber = "XXXX XXXX 8492",
            mockIfsc = "PEAS0001089",
            mockBalance = 38450.00,
            upiPin = "1234",
            isDemoMode = true,
            createdTimestamp = System.currentTimeMillis() - (15L * 24 * 3600 * 1000)
        )
    }

    fun getDemoBudget(userId: String = "demo_user_001"): Budget {
        return Budget(
            id = "budget_2026_08",
            userId = userId,
            month = "2026-08",
            amount = 35000.0,
            warningThreshold = 0.80,
            spentAmount = 24650.0, // ~70.4% spent
            createdTimestamp = System.currentTimeMillis() - (10L * 24 * 3600 * 1000),
            notified80 = false,
            notified100 = false
        )
    }

    fun getDemoTransactions(userId: String = "demo_user_001"): List<Transaction> {
        val now = System.currentTimeMillis()
        val hour = 3600 * 1000L
        val day = 24 * hour

        return listOf(
            Transaction(
                id = "tx_${UUID.randomUUID().toString().take(8)}",
                userId = userId,
                type = TransactionType.SENT,
                amount = 750.0,
                counterparty = "Swiggy Gourmet",
                counterpartyUpiId = "swiggy@icici",
                category = ExpenseCategory.FOOD,
                note = "Dinner with team",
                status = TransactionStatus.SUCCESS,
                timestamp = now - (2 * hour),
                transactionReference = "PE/UPI/2026/894102",
                utrNumber = "423189012345",
                paymentMode = "UPI_SCAN"
            ),
            Transaction(
                id = "tx_${UUID.randomUUID().toString().take(8)}",
                userId = userId,
                type = TransactionType.RECEIVED,
                amount = 1200.0,
                counterparty = "Rahul Sharma",
                counterpartyUpiId = "rahul.s@okhdfcbank",
                category = ExpenseCategory.TRANSFER,
                note = "Movie ticket share",
                status = TransactionStatus.SUCCESS,
                timestamp = now - (5 * hour),
                transactionReference = "PE/UPI/2026/893921",
                utrNumber = "423189009876",
                paymentMode = "UPI_ID"
            ),
            Transaction(
                id = "tx_${UUID.randomUUID().toString().take(8)}",
                userId = userId,
                type = TransactionType.SENT,
                amount = 2400.0,
                counterparty = "Zara Fashion Store",
                counterpartyUpiId = "zara.india@hdfcbank",
                category = ExpenseCategory.SHOPPING,
                note = "Casual shirts & jeans",
                status = TransactionStatus.SUCCESS,
                timestamp = now - (1 * day + 3 * hour),
                transactionReference = "PE/UPI/2026/892401",
                utrNumber = "423178945612",
                paymentMode = "QR_SCAN"
            ),
            Transaction(
                id = "tx_${UUID.randomUUID().toString().take(8)}",
                userId = userId,
                type = TransactionType.SENT,
                amount = 1850.0,
                counterparty = "Bescom Electricity",
                counterpartyUpiId = "bescom.bill@sbi",
                category = ExpenseCategory.BILLS,
                note = "Electricity Bill Aug 2026",
                status = TransactionStatus.SUCCESS,
                timestamp = now - (2 * day + 4 * hour),
                transactionReference = "PE/UPI/2026/891044",
                utrNumber = "423167812903",
                paymentMode = "BILL_PAY"
            ),
            Transaction(
                id = "tx_${UUID.randomUUID().toString().take(8)}",
                userId = userId,
                type = TransactionType.SENT,
                amount = 450.0,
                counterparty = "Uber India",
                counterpartyUpiId = "uber.rides@axisbank",
                category = ExpenseCategory.TRAVEL,
                note = "Airport drop ride",
                status = TransactionStatus.SUCCESS,
                timestamp = now - (3 * day + 1 * hour),
                transactionReference = "PE/UPI/2026/889211",
                utrNumber = "423156789012",
                paymentMode = "UPI_ID"
            ),
            Transaction(
                id = "tx_${UUID.randomUUID().toString().take(8)}",
                userId = userId,
                type = TransactionType.SENT,
                amount = 12000.0,
                counterparty = "Landlord Rentals",
                counterpartyUpiId = "sharma.rent@icici",
                category = ExpenseCategory.RENT,
                note = "August Maintenance & Rent Share",
                status = TransactionStatus.SUCCESS,
                timestamp = now - (5 * day),
                transactionReference = "PE/UPI/2026/885400",
                utrNumber = "423145678901",
                paymentMode = "SCHEDULED"
            ),
            Transaction(
                id = "tx_${UUID.randomUUID().toString().take(8)}",
                userId = userId,
                type = TransactionType.SENT,
                amount = 650.0,
                counterparty = "Netflix Entertainment",
                counterpartyUpiId = "netflix.sub@citibank",
                category = ExpenseCategory.ENTERTAINMENT,
                note = "Monthly Premium Subscription",
                status = TransactionStatus.SUCCESS,
                timestamp = now - (7 * day),
                transactionReference = "PE/UPI/2026/881900",
                utrNumber = "423134567890",
                paymentMode = "AUTO_DEBIT"
            ),
            Transaction(
                id = "tx_${UUID.randomUUID().toString().take(8)}",
                userId = userId,
                type = TransactionType.RECEIVED,
                amount = 5000.0,
                counterparty = "Freelance Client UI",
                counterpartyUpiId = "client.corp@kotak",
                category = ExpenseCategory.TRANSFER,
                note = "Fintech Dashboard Consultation",
                status = TransactionStatus.SUCCESS,
                timestamp = now - (9 * day),
                transactionReference = "PE/UPI/2026/878234",
                utrNumber = "423123456789",
                paymentMode = "UPI_ID"
            )
        )
    }

    fun getDemoSplitGroups(userId: String = "demo_user_001"): Pair<List<SplitGroup>, List<GroupMember>> {
        val groupId1 = "split_group_goa"
        val groupId2 = "split_group_flat"
        val now = System.currentTimeMillis()

        val groups = listOf(
            SplitGroup(
                id = groupId1,
                ownerId = userId,
                name = "Goa Weekend Trip",
                totalAmount = 8400.0,
                note = "Airbnb Villa & Scooter rentals",
                createdTimestamp = now - (3 * 24 * 3600 * 1000L),
                status = SplitStatus.ACTIVE
            ),
            SplitGroup(
                id = groupId2,
                ownerId = userId,
                name = "Flat Grocery & Wi-Fi",
                totalAmount = 3200.0,
                note = "Airtel Xstream & Supermarket",
                createdTimestamp = now - (12 * 24 * 3600 * 1000L),
                status = SplitStatus.SETTLED
            )
        )

        val members = listOf(
            GroupMember(
                id = "gm_1",
                groupId = groupId1,
                name = "Rahul Sharma",
                contact = "rahul.s@okhdfcbank",
                amountOwed = 2100.0,
                paymentStatus = MemberPaymentStatus.PENDING,
                remindersSent = 1
            ),
            GroupMember(
                id = "gm_2",
                groupId = groupId1,
                name = "Priya Patel",
                contact = "priya.p@okaxis",
                amountOwed = 2100.0,
                paymentStatus = MemberPaymentStatus.PAID,
                paidTimestamp = now - (1 * 24 * 3600 * 1000L)
            ),
            GroupMember(
                id = "gm_3",
                groupId = groupId1,
                name = "Vikram Singh",
                contact = "+91 98111 22334",
                amountOwed = 2100.0,
                paymentStatus = MemberPaymentStatus.PENDING,
                remindersSent = 0
            ),
            GroupMember(
                id = "gm_4",
                groupId = groupId1,
                name = "You (Arish)",
                contact = "arish@payease",
                amountOwed = 2100.0,
                paymentStatus = MemberPaymentStatus.PAID,
                paidTimestamp = now - (3 * 24 * 3600 * 1000L)
            ),
            GroupMember(
                id = "gm_5",
                groupId = groupId2,
                name = "Rahul Sharma",
                contact = "rahul.s@okhdfcbank",
                amountOwed = 1600.0,
                paymentStatus = MemberPaymentStatus.PAID,
                paidTimestamp = now - (10 * 24 * 3600 * 1000L)
            ),
            GroupMember(
                id = "gm_6",
                groupId = groupId2,
                name = "You (Arish)",
                contact = "arish@payease",
                amountOwed = 1600.0,
                paymentStatus = MemberPaymentStatus.PAID,
                paidTimestamp = now - (12 * 24 * 3600 * 1000L)
            )
        )

        return Pair(groups, members)
    }

    fun getDemoScheduledPayments(userId: String = "demo_user_001"): List<ScheduledPayment> {
        val now = System.currentTimeMillis()
        val day = 24 * 3600 * 1000L

        return listOf(
            ScheduledPayment(
                id = "sched_1",
                userId = userId,
                recipient = "Landlord Rentals",
                recipientUpiId = "sharma.rent@icici",
                amount = 12000.0,
                frequency = PaymentFrequency.MONTHLY,
                nextRun = now + (14 * day),
                lastRun = now - (16 * day),
                category = ExpenseCategory.RENT,
                note = "Monthly Apartment Rent",
                enabled = true
            ),
            ScheduledPayment(
                id = "sched_2",
                userId = userId,
                recipient = "Gym Membership Cult.fit",
                recipientUpiId = "cultfit.sub@hdfcbank",
                amount = 2500.0,
                frequency = PaymentFrequency.MONTHLY,
                nextRun = now + (3 * day),
                lastRun = now - (27 * day),
                category = ExpenseCategory.OTHER,
                note = "Pro Pass Monthly Renewal",
                enabled = true
            ),
            ScheduledPayment(
                id = "sched_3",
                userId = userId,
                recipient = "Airtel Fiber Broadband",
                recipientUpiId = "airtel.fiber@airtelpayments",
                amount = 999.0,
                frequency = PaymentFrequency.MONTHLY,
                nextRun = now + (6 * day),
                lastRun = now - (24 * day),
                category = ExpenseCategory.BILLS,
                note = "200 Mbps Unlimited Plan",
                enabled = true
            )
        )
    }

    fun getDemoNotifications(userId: String = "demo_user_001"): List<NotificationItem> {
        val now = System.currentTimeMillis()
        val hour = 3600 * 1000L
        return listOf(
            NotificationItem(
                id = "notif_1",
                userId = userId,
                title = "Payment Successful",
                message = "₹750 paid successfully to Swiggy Gourmet.",
                type = NotificationType.PAYMENT_SUCCESS,
                timestamp = now - (2 * hour),
                isRead = false
            ),
            NotificationItem(
                id = "notif_2",
                userId = userId,
                title = "Split Bill Reminder",
                message = "₹2,100 is still pending from Rahul Sharma for Goa Weekend Trip.",
                type = NotificationType.SPLIT_BILL_REMINDER,
                timestamp = now - (18 * hour),
                isRead = false
            ),
            NotificationItem(
                id = "notif_3",
                userId = userId,
                title = "Upcoming Scheduled Payment",
                message = "₹2,500 scheduled for Gym Membership Cult.fit in 3 days.",
                type = NotificationType.SCHEDULED_PAYMENT,
                timestamp = now - (1 * 24 * hour),
                isRead = true
            ),
            NotificationItem(
                id = "notif_4",
                userId = userId,
                title = "Budget Status Update",
                message = "You have utilized 70.4% (₹24,650) of your ₹35,000 monthly budget.",
                type = NotificationType.BUDGET_WARNING_80,
                timestamp = now - (2 * 24 * hour),
                isRead = true
            )
        )
    }
}
