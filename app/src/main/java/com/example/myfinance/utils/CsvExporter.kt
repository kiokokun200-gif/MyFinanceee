package com.example.myfinance.utils

import android.content.Context
import com.example.myfinance.R
import com.example.myfinance.models.FinanceTransaction
import java.io.OutputStream
import java.io.OutputStreamWriter
import java.util.Locale

object CsvExporter {

    fun write(
        context: Context,
        outputStream: OutputStream,
        transactions: List<FinanceTransaction>
    ) {
        OutputStreamWriter(outputStream, Charsets.UTF_8).use { writer ->

            writer.write("\uFEFF")

            writer.appendLine(
                listOf(
                    context.getString(R.string.csv_title),
                    context.getString(R.string.csv_amount),
                    context.getString(R.string.csv_type),
                    context.getString(R.string.csv_category),
                    context.getString(R.string.csv_date)
                ).joinToString(";")
            )

            var totalIncome = 0.0
            var totalExpense = 0.0

            transactions.forEach { transaction ->
                val isIncome = transaction.type == FinanceTransaction.INCOME
                if (isIncome) {
                    totalIncome += transaction.amount
                } else {
                    totalExpense += transaction.amount
                }

                val typeText = if (isIncome) {
                    context.getString(R.string.income)
                } else {
                    context.getString(R.string.expense)
                }

                val row = listOf(
                    transaction.title,
                    String.format(Locale.US, "%.2f", transaction.amount),
                    typeText,
                    transaction.category,
                    transaction.date
                )

                writer.appendLine(
                    row.joinToString(";") { escapeCsv(it) }
                )
            }

            // Итоговая сводка в конце отчёта
            writer.appendLine()
            writer.appendLine(
                listOf(
                    context.getString(R.string.csv_total_income),
                    String.format(Locale.US, "%.2f", totalIncome)
                ).joinToString(";")
            )
            writer.appendLine(
                listOf(
                    context.getString(R.string.csv_total_expense),
                    String.format(Locale.US, "%.2f", totalExpense)
                ).joinToString(";")
            )
            writer.appendLine(
                listOf(
                    context.getString(R.string.csv_total_balance),
                    String.format(Locale.US, "%.2f", totalIncome - totalExpense)
                ).joinToString(";")
            )

            writer.flush()
        }
    }

    private fun escapeCsv(value: String): String {
        val escaped = value.replace("\"", "\"\"")

        return if (
            escaped.contains(";") ||
            escaped.contains("\"") ||
            escaped.contains("\n") ||
            escaped.contains("\r")
        ) {
            "\"$escaped\""
        } else {
            escaped
        }
    }
}
