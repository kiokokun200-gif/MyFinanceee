package com.example.myfinance.utils

import android.content.Context
import android.net.Uri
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

            // BOM нужен для корректного отображения кириллицы в Excel.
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

            transactions.forEach { transaction ->

                val typeText = if (
                    transaction.type == FinanceTransaction.INCOME
                ) {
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