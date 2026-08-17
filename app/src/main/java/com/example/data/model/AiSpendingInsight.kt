package com.example.data.model

data class AiSpendingInsight(
    val summary: String,
    val predictedEndOfMonthSpend: Double,
    val budgetHealthScore: Int, // 0 - 100
    val topSpendingCategory: String,
    val insights: List<String>,
    val savingsTips: List<String>,
    val timestamp: Long = System.currentTimeMillis()
)
