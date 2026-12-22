package com.example.myfinance.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.myfinance.models.FinanceTransaction

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "my_finance.db"
        private const val DATABASE_VERSION = 1

        private const val TABLE_TRANSACTIONS = "transactions"

        private const val COLUMN_ID = "id"
        private const val COLUMN_TITLE = "title"
        private const val COLUMN_AMOUNT = "amount"
        private const val COLUMN_TYPE = "type"
        private const val COLUMN_CATEGORY = "category"
        private const val COLUMN_DATE = "date"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_TRANSACTIONS (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_TITLE TEXT NOT NULL,
                $COLUMN_AMOUNT REAL NOT NULL,
                $COLUMN_TYPE TEXT NOT NULL,
                $COLUMN_CATEGORY TEXT NOT NULL,
                $COLUMN_DATE TEXT NOT NULL
            )
        """.trimIndent()

        db.execSQL(createTable)
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {
        // При изменении структуры БД здесь будут добавляться миграции.
    }

    fun addTransaction(transaction: FinanceTransaction): Long {
        val values = ContentValues().apply {
            put(COLUMN_TITLE, transaction.title)
            put(COLUMN_AMOUNT, transaction.amount)
            put(COLUMN_TYPE, transaction.type)
            put(COLUMN_CATEGORY, transaction.category)
            put(COLUMN_DATE, transaction.date)
        }

        return writableDatabase.insert(
            TABLE_TRANSACTIONS,
            null,
            values
        )
    }

    fun updateTransaction(transaction: FinanceTransaction): Int {
        val values = ContentValues().apply {
            put(COLUMN_TITLE, transaction.title)
            put(COLUMN_AMOUNT, transaction.amount)
            put(COLUMN_TYPE, transaction.type)
            put(COLUMN_CATEGORY, transaction.category)
            put(COLUMN_DATE, transaction.date)
        }

        return writableDatabase.update(
            TABLE_TRANSACTIONS,
            values,
            "$COLUMN_ID = ?",
            arrayOf(transaction.id.toString())
        )
    }

    fun deleteTransaction(id: Int): Int {
        return writableDatabase.delete(
            TABLE_TRANSACTIONS,
            "$COLUMN_ID = ?",
            arrayOf(id.toString())
        )
    }

    fun getAllTransactions(): ArrayList<FinanceTransaction> {
        val transactions = ArrayList<FinanceTransaction>()

        val cursor = readableDatabase.query(
            TABLE_TRANSACTIONS,
            null,
            null,
            null,
            null,
            null,
            "$COLUMN_DATE DESC, $COLUMN_ID DESC"
        )

        cursor.use {
            while (it.moveToNext()) {
                transactions.add(
                    FinanceTransaction(
                        id = it.getInt(it.getColumnIndexOrThrow(COLUMN_ID)),
                        title = it.getString(
                            it.getColumnIndexOrThrow(COLUMN_TITLE)
                        ),
                        amount = it.getDouble(
                            it.getColumnIndexOrThrow(COLUMN_AMOUNT)
                        ),
                        type = it.getString(
                            it.getColumnIndexOrThrow(COLUMN_TYPE)
                        ),
                        category = it.getString(
                            it.getColumnIndexOrThrow(COLUMN_CATEGORY)
                        ),
                        date = it.getString(
                            it.getColumnIndexOrThrow(COLUMN_DATE)
                        )
                    )
                )
            }
        }

        return transactions
    }

    fun getIncome(): Double {
        return getTotalByType(FinanceTransaction.INCOME)
    }

    fun getExpense(): Double {
        return getTotalByType(FinanceTransaction.EXPENSE)
    }

    fun getBalance(): Double {
        return getIncome() - getExpense()
    }

    private fun getTotalByType(type: String): Double {
        val query = """
            SELECT COALESCE(SUM($COLUMN_AMOUNT), 0)
            FROM $TABLE_TRANSACTIONS
            WHERE $COLUMN_TYPE = ?
        """.trimIndent()

        readableDatabase.rawQuery(query, arrayOf(type)).use {
            return if (it.moveToFirst()) it.getDouble(0) else 0.0
        }
    }

    fun getCategoryTotals(
        type: String
    ): List<Pair<String, Double>> {
        val result = mutableListOf<Pair<String, Double>>()

        val query = """
            SELECT $COLUMN_CATEGORY, SUM($COLUMN_AMOUNT)
            FROM $TABLE_TRANSACTIONS
            WHERE $COLUMN_TYPE = ?
            GROUP BY $COLUMN_CATEGORY
            ORDER BY SUM($COLUMN_AMOUNT) DESC
        """.trimIndent()

        readableDatabase.rawQuery(query, arrayOf(type)).use {
            while (it.moveToNext()) {
                val category = it.getString(0)
                val total = it.getDouble(1)

                result.add(category to total)
            }
        }

        return result
    }
}