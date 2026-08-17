package com.example.data.local

import androidx.room.TypeConverter
import com.example.data.model.ExpenseCategory
import com.example.data.model.MemberPaymentStatus
import com.example.data.model.NotificationType
import com.example.data.model.PaymentFrequency
import com.example.data.model.SplitStatus
import com.example.data.model.TransactionStatus
import com.example.data.model.TransactionType

class Converters {
    @TypeConverter
    fun fromTransactionType(value: TransactionType): String = value.name

    @TypeConverter
    fun toTransactionType(value: String): TransactionType = runCatching { TransactionType.valueOf(value) }.getOrDefault(TransactionType.SENT)

    @TypeConverter
    fun fromTransactionStatus(value: TransactionStatus): String = value.name

    @TypeConverter
    fun toTransactionStatus(value: String): TransactionStatus = runCatching { TransactionStatus.valueOf(value) }.getOrDefault(TransactionStatus.SUCCESS)

    @TypeConverter
    fun fromExpenseCategory(value: ExpenseCategory): String = value.name

    @TypeConverter
    fun toExpenseCategory(value: String): ExpenseCategory = runCatching { ExpenseCategory.valueOf(value) }.getOrDefault(ExpenseCategory.OTHER)

    @TypeConverter
    fun fromSplitStatus(value: SplitStatus): String = value.name

    @TypeConverter
    fun toSplitStatus(value: String): SplitStatus = runCatching { SplitStatus.valueOf(value) }.getOrDefault(SplitStatus.ACTIVE)

    @TypeConverter
    fun fromMemberPaymentStatus(value: MemberPaymentStatus): String = value.name

    @TypeConverter
    fun toMemberPaymentStatus(value: String): MemberPaymentStatus = runCatching { MemberPaymentStatus.valueOf(value) }.getOrDefault(MemberPaymentStatus.PENDING)

    @TypeConverter
    fun fromPaymentFrequency(value: PaymentFrequency): String = value.name

    @TypeConverter
    fun toPaymentFrequency(value: String): PaymentFrequency = runCatching { PaymentFrequency.valueOf(value) }.getOrDefault(PaymentFrequency.MONTHLY)

    @TypeConverter
    fun fromNotificationType(value: NotificationType): String = value.name

    @TypeConverter
    fun toNotificationType(value: String): NotificationType = runCatching { NotificationType.valueOf(value) }.getOrDefault(NotificationType.SYSTEM_ALERT)
}
