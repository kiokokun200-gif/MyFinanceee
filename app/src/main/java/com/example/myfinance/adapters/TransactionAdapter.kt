package com.example.myfinance.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.example.myfinance.R
import com.example.myfinance.models.FinanceTransaction
import java.util.Locale

class TransactionAdapter(
    private val context: Context,
    private var transactions: List<FinanceTransaction>
) : BaseAdapter() {

    override fun getCount(): Int = transactions.size

    override fun getItem(position: Int): FinanceTransaction {
        return transactions[position]
    }

    override fun getItemId(position: Int): Long {
        return transactions[position].id.toLong()
    }

    fun updateData(newTransactions: List<FinanceTransaction>) {
        transactions = newTransactions
        notifyDataSetChanged()
    }

    override fun getView(
        position: Int,
        convertView: View?,
        parent: ViewGroup
    ): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_transaction, parent, false)

        val transaction = getItem(position)

        val tvTitle = view.findViewById<TextView>(R.id.tvTitle)
        val tvCategory = view.findViewById<TextView>(R.id.tvCategory)
        val tvDate = view.findViewById<TextView>(R.id.tvDate)
        val tvAmount = view.findViewById<TextView>(R.id.tvAmount)

        tvTitle.text = transaction.title

        tvCategory.text = context.getString(
            R.string.transaction_category,
            transaction.category
        )

        tvDate.text = transaction.date

        val isIncome = transaction.type == FinanceTransaction.INCOME

        val typeText = if (isIncome) {
            context.getString(R.string.income_sign)
        } else {
            context.getString(R.string.expense_sign)
        }

        tvAmount.text = context.getString(
            R.string.transaction_amount,
            typeText,
            String.format(Locale.getDefault(), "%.2f", transaction.amount)
        )

        val color = if (isIncome) {
            R.color.income_color
        } else {
            R.color.expense_color
        }

        tvAmount.setTextColor(
            ContextCompat.getColor(context, color)
        )

        return view
    }
}