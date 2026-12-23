package com.example.myfinance

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.myfinance.adapters.TransactionAdapter
import com.example.myfinance.database.DatabaseHelper
import com.example.myfinance.models.FinanceTransaction
import com.example.myfinance.utils.CategoryPieChartView
import com.example.myfinance.utils.CsvExporter
import com.example.myfinance.utils.FinanceChartView
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var database: DatabaseHelper

    private lateinit var tvBalance: TextView
    private lateinit var tvIncome: TextView
    private lateinit var tvExpense: TextView
    private lateinit var tvCategoryStats: TextView
    private lateinit var tvEmpty: TextView

    private lateinit var spPeriod: Spinner
    private lateinit var spTypeFilter: Spinner

    private lateinit var chartView: FinanceChartView
    private lateinit var pieChartView: CategoryPieChartView
    private lateinit var listTransactions: ListView
    private lateinit var transactionAdapter: TransactionAdapter

    private var selectedPeriodIndex = 0
    private var selectedTypeIndex = 0

    private val exportLauncher =
        registerForActivityResult(
            ActivityResultContracts.CreateDocument("text/csv")
        ) { uri ->
            if (uri != null) {
                exportTransactions(uri)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main)

        database = DatabaseHelper(this)

        initializeViews()
        initializeFilters()
        initializeList()
        initializeButtons()

        refreshData()
    }

    private fun initializeViews() {
        tvBalance = findViewById(R.id.tvBalance)
        tvIncome = findViewById(R.id.tvIncome)
        tvExpense = findViewById(R.id.tvExpense)
        tvCategoryStats = findViewById(R.id.tvCategoryStats)
        tvEmpty = findViewById(R.id.tvEmpty)

        spPeriod = findViewById(R.id.spPeriod)
        spTypeFilter = findViewById(R.id.spTypeFilter)

        chartView = findViewById(R.id.chartView)
        pieChartView = findViewById(R.id.pieChartView)
        listTransactions = findViewById(R.id.listTransactions)
    }

    private fun initializeFilters() {
        val periodAdapter = ArrayAdapter.createFromResource(
            this,
            R.array.period_filters,
            android.R.layout.simple_spinner_item
        )
        periodAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spPeriod.adapter = periodAdapter

        spPeriod.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                selectedPeriodIndex = position
                refreshData()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        val typeAdapter = ArrayAdapter.createFromResource(
            this,
            R.array.type_filters,
            android.R.layout.simple_spinner_item
        )
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spTypeFilter.adapter = typeAdapter

        spTypeFilter.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                selectedTypeIndex = position
                updateTransactionList()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun initializeList() {
        transactionAdapter = TransactionAdapter(
            this,
            emptyList()
        )

        listTransactions.adapter = transactionAdapter

        listTransactions.setOnItemClickListener { _, _, position, _ ->
            val transaction = transactionAdapter.getItem(position)
            showTransactionActions(transaction)
        }
    }

    private fun initializeButtons() {
        findViewById<Button>(R.id.btnAddIncome).setOnClickListener {
            showTransactionDialog(FinanceTransaction.INCOME)
        }

        findViewById<Button>(R.id.btnAddExpense).setOnClickListener {
            showTransactionDialog(FinanceTransaction.EXPENSE)
        }

        findViewById<Button>(R.id.btnExport).setOnClickListener {
            startExport()
        }
    }

    private fun getCurrentDatePrefix(): String? {
        val today = getTodayDate()
        return when (selectedPeriodIndex) {
            1 -> today.substring(0, 7)
            2 -> today
            else -> null
        }
    }

    private fun refreshData() {
        val datePrefix = getCurrentDatePrefix()

        val income = database.getIncome(datePrefix)
        val expense = database.getExpense(datePrefix)
        val balance = database.getBalance(datePrefix)

        tvBalance.text = formatMoney(balance)
        tvIncome.text = formatMoney(income)
        tvExpense.text = formatMoney(expense)

        chartView.setData(income, expense)

        updateCategoryStatistics(datePrefix)
        updateTransactionList()
    }

    private fun formatMoney(value: Double): String {
        return getString(R.string.money_format, value)
    }

    private fun updateCategoryStatistics(datePrefix: String?) {
        val categoryTotals = database.getCategoryTotals(
            FinanceTransaction.EXPENSE,
            datePrefix
        )

        pieChartView.setData(categoryTotals)

        if (categoryTotals.isEmpty()) {
            tvCategoryStats.text = getString(R.string.no_statistics)
            return
        }

        val text = StringBuilder()

        categoryTotals.forEach { item ->
            val category = item.first
            val amount = item.second

            text.append(
                getString(
                    R.string.category_stat_line,
                    category,
                    formatMoney(amount)
                )
            )

            text.append("\n")
        }

        tvCategoryStats.text = text.toString().trim()
    }

    private fun updateTransactionList() {
        val datePrefix = getCurrentDatePrefix()
        val allForPeriod = database.getTransactions(datePrefix)

        val filtered = when (selectedTypeIndex) {
            1 -> allForPeriod.filter { it.type == FinanceTransaction.INCOME }
            2 -> allForPeriod.filter { it.type == FinanceTransaction.EXPENSE }
            else -> allForPeriod
        }

        transactionAdapter.updateData(filtered)

        if (filtered.isEmpty()) {
            tvEmpty.visibility = View.VISIBLE
            listTransactions.visibility = View.GONE
        } else {
            tvEmpty.visibility = View.GONE
            listTransactions.visibility = View.VISIBLE
        }
    }

    private fun showTransactionDialog(
        type: String,
        transaction: FinanceTransaction? = null
    ) {
        val dialogView = LayoutInflater.from(this)
            .inflate(R.layout.dialog_transaction, null)

        val etTitle = dialogView.findViewById<EditText>(R.id.etTitle)
        val etAmount = dialogView.findViewById<EditText>(R.id.etAmount)
        val spCategory = dialogView.findViewById<Spinner>(R.id.spCategory)
        val btnSelectDate =
            dialogView.findViewById<Button>(R.id.btnSelectDate)

        val categories = if (type == FinanceTransaction.INCOME) {
            resources.getStringArray(R.array.income_categories).toList()
        } else {
            resources.getStringArray(R.array.expense_categories).toList()
        }

        val categoryAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            categories
        )

        categoryAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spCategory.adapter = categoryAdapter

        var selectedDate = transaction?.date ?: getTodayDate()

        btnSelectDate.text = getString(
            R.string.date_button_format,
            selectedDate
        )

        btnSelectDate.setOnClickListener {
            showDatePicker(selectedDate) { newDate ->
                selectedDate = newDate

                btnSelectDate.text = getString(
                    R.string.date_button_format,
                    selectedDate
                )
            }
        }

        if (transaction != null) {
            etTitle.setText(transaction.title)
            etAmount.setText(
                transaction.amount.toString()
            )

            val categoryPosition = categories.indexOf(
                transaction.category
            )

            if (categoryPosition >= 0) {
                spCategory.setSelection(categoryPosition)
            }
        }

        val dialogTitle = when {
            transaction != null ->
                getString(R.string.edit_transaction_title)

            type == FinanceTransaction.INCOME ->
                getString(R.string.add_income_title)

            else ->
                getString(R.string.add_expense_title)
        }

        val dialog = AlertDialog.Builder(this)
            .setTitle(dialogTitle)
            .setView(dialogView)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.save, null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener {

                    val title = etTitle.text.toString().trim()

                    val amountText = etAmount.text.toString()
                        .trim()
                        .replace(',', '.')

                    val amount = amountText.toDoubleOrNull()

                    val category = spCategory.selectedItem
                        ?.toString()
                        .orEmpty()

                    if (title.isEmpty()) {
                        showMessage(R.string.error_empty_title)
                        return@setOnClickListener
                    }

                    if (amount == null || !amount.isFinite()) {
                        showMessage(R.string.error_invalid_amount)
                        return@setOnClickListener
                    }

                    if (amount <= 0.0) {
                        showMessage(R.string.error_positive_amount)
                        return@setOnClickListener
                    }

                    if (category.isEmpty()) {
                        showMessage(R.string.error_category)
                        return@setOnClickListener
                    }

                    val newTransaction = FinanceTransaction(
                        id = transaction?.id ?: 0,
                        title = title,
                        amount = amount,
                        type = type,
                        category = category,
                        date = selectedDate
                    )

                    val result = if (transaction == null) {
                        database.addTransaction(newTransaction)
                    } else {
                        database.updateTransaction(newTransaction).toLong()
                    }

                    if (result > 0) {
                        if (transaction == null) {
                            showMessage(R.string.operation_added)
                        } else {
                            showMessage(R.string.operation_updated)
                        }

                        refreshData()
                        dialog.dismiss()
                    }
                }
        }

        dialog.show()
    }

    private fun showDatePicker(
        currentDate: String,
        onDateSelected: (String) -> Unit
    ) {
        val calendar = Calendar.getInstance()

        try {
            val dateFormat = SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.US
            )

            val date = dateFormat.parse(currentDate)

            if (date != null) {
                calendar.time = date
            }
        } catch (_: Exception) {
            calendar.time = Date()
        }

        val datePicker = DatePickerDialog(
            this,
            { _, year, month, day ->

                val selectedDate = String.format(
                    Locale.US,
                    "%04d-%02d-%02d",
                    year,
                    month + 1,
                    day
                )

                onDateSelected(selectedDate)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )

        datePicker.setTitle(R.string.date_picker_title)
        datePicker.show()
    }

    private fun getTodayDate(): String {
        return SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.US
        ).format(Date())
    }

    private fun showTransactionActions(
        transaction: FinanceTransaction
    ) {
        AlertDialog.Builder(this)
            .setItems(R.array.transaction_actions) { _, which ->

                when (which) {
                    0 -> {
                        showTransactionDialog(
                            transaction.type,
                            transaction
                        )
                    }

                    1 -> {
                        confirmDelete(transaction)
                    }
                }
            }
            .show()
    }

    private fun confirmDelete(
        transaction: FinanceTransaction
    ) {
        AlertDialog.Builder(this)
            .setTitle(R.string.delete_title)
            .setMessage(R.string.delete_message)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.delete) { _, _ ->

                val result = database.deleteTransaction(
                    transaction.id
                )

                if (result > 0) {
                    showMessage(R.string.operation_deleted)
                    refreshData()
                }
            }
            .show()
    }

    private fun startExport() {
        val transactions = database.getTransactions(getCurrentDatePrefix())

        if (transactions.isEmpty()) {
            showMessage(R.string.export_empty)
            return
        }

        val fileName = getString(R.string.app_name)
            .replace(" ", "_") + ".csv"

        exportLauncher.launch(fileName)
    }

    private fun exportTransactions(
        uri: android.net.Uri
    ) {
        try {
            val outputStream = contentResolver.openOutputStream(uri)

            if (outputStream == null) {
                showMessage(R.string.export_error)
                return
            }

            CsvExporter.write(
                this,
                outputStream,
                database.getTransactions(getCurrentDatePrefix())
            )

            showMessage(R.string.export_success)

        } catch (_: Exception) {
            showMessage(R.string.export_error)
        }
    }

    private fun showMessage(messageId: Int) {
        Toast.makeText(
            this,
            getString(messageId),
            Toast.LENGTH_SHORT
        ).show()
    }

    override fun onDestroy() {
        database.close()
        super.onDestroy()
    }
}
