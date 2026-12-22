package com.example.myfinance.utils

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.example.myfinance.R
import java.util.Locale

class FinanceChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var income = 0.0
    private var expense = 0.0

    private val incomePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.income_color)
    }

    private val expensePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.expense_color)
    }

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.text_color)
        textSize = 13f * resources.displayMetrics.scaledDensity
    }

    private val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.chart_background)
    }

    fun setData(income: Double, expense: Double) {
        this.income = income
        this.expense = expense
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val chartWidth = width.toFloat()
        val chartHeight = height.toFloat()

        if (chartWidth <= 0f || chartHeight <= 0f) return

        val padding = 16f * resources.displayMetrics.density
        val labelHeight = 28f * resources.displayMetrics.density

        val maxValue = maxOf(income, expense, 1.0)

        val availableHeight = chartHeight - labelHeight - padding
        val barWidth = chartWidth * 0.22f

        val incomeHeight =
            (income / maxValue * availableHeight).toFloat()

        val expenseHeight =
            (expense / maxValue * availableHeight).toFloat()

        val incomeCenter = chartWidth * 0.3f
        val expenseCenter = chartWidth * 0.7f

        val bottom = chartHeight - labelHeight

        canvas.drawRoundRect(
            RectF(
                incomeCenter - barWidth / 2,
                padding,
                incomeCenter + barWidth / 2,
                bottom
            ),
            12f,
            12f,
            backgroundPaint
        )

        canvas.drawRoundRect(
            RectF(
                expenseCenter - barWidth / 2,
                padding,
                expenseCenter + barWidth / 2,
                bottom
            ),
            12f,
            12f,
            backgroundPaint
        )

        if (income > 0) {
            canvas.drawRoundRect(
                RectF(
                    incomeCenter - barWidth / 2,
                    bottom - incomeHeight,
                    incomeCenter + barWidth / 2,
                    bottom
                ),
                12f,
                12f,
                incomePaint
            )
        }

        if (expense > 0) {
            canvas.drawRoundRect(
                RectF(
                    expenseCenter - barWidth / 2,
                    bottom - expenseHeight,
                    expenseCenter + barWidth / 2,
                    bottom
                ),
                12f,
                12f,
                expensePaint
            )
        }

        val incomeLabel = context.getString(R.string.income_short)
        val expenseLabel = context.getString(R.string.expense_short)

        canvas.drawText(
            incomeLabel,
            incomeCenter - textPaint.measureText(incomeLabel) / 2,
            chartHeight - 5f,
            textPaint
        )

        canvas.drawText(
            expenseLabel,
            expenseCenter - textPaint.measureText(expenseLabel) / 2,
            chartHeight - 5f,
            textPaint
        )

        val incomeValue = String.format(Locale.getDefault(), "%.0f", income)
        val expenseValue = String.format(Locale.getDefault(), "%.0f", expense)

        canvas.drawText(
            incomeValue,
            incomeCenter - textPaint.measureText(incomeValue) / 2,
            maxOf(padding + 15f, bottom - incomeHeight - 8f),
            textPaint
        )

        canvas.drawText(
            expenseValue,
            expenseCenter - textPaint.measureText(expenseValue) / 2,
            maxOf(padding + 15f, bottom - expenseHeight - 8f),
            textPaint
        )
    }
}