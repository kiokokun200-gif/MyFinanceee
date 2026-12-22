package com.example.myfinance.models

data class FinanceTransaction(
    val id: Int = 0,
    val title: String,
    val amount: Double,
    val type: String,
    val category: String,
    val date: String
) {
    companion object {
        const val INCOME = "income"
        const val EXPENSE = "expense"
    }
}