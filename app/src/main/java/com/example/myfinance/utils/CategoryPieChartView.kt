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

class CategoryPieChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var data: List<Pair<String, Double>> = emptyList()

    private val sliceColors = listOf(
        ContextCompat.getColor(context, R.color.pie_color_1),
        ContextCompat.getColor(context, R.color.pie_color_2),
        ContextCompat.getColor(context, R.color.pie_color_3),
        ContextCompat.getColor(context, R.color.pie_color_4),
        ContextCompat.getColor(context, R.color.pie_color_5),
        ContextCompat.getColor(context, R.color.pie_color_6),
        ContextCompat.getColor(context, R.color.pie_color_7),
        ContextCompat.getColor(context, R.color.pie_color_8)
    )

    private val slicePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val centerCirclePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.card_background)
        style = Paint.Style.FILL
    }

    private val emptyCirclePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.chart_background)
        style = Paint.Style.FILL
    }

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.text_color)
        textSize = 12f * resources.displayMetrics.scaledDensity
    }

    private val legendSubtextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.secondary_text_color)
        textSize = 11f * resources.displayMetrics.scaledDensity
    }

    private val oval = RectF()

    fun setData(categoryTotals: List<Pair<String, Double>>) {
        this.data = categoryTotals.filter { it.second > 0.0 }
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        val padding = 16f * resources.displayMetrics.density
        val total = data.sumOf { it.second }

        if (total <= 0.0) {
            val radius = minOf(w, h) * 0.32f
            canvas.drawCircle(w / 2f, h / 2f, radius, emptyCirclePaint)
            canvas.drawCircle(w / 2f, h / 2f, radius * 0.52f, centerCirclePaint)

            val emptyText = context.getString(R.string.no_chart_data)
            canvas.drawText(
                emptyText,
                (w - textPaint.measureText(emptyText)) / 2f,
                h / 2f + textPaint.textSize / 3f,
                legendSubtextPaint
            )
            return
        }

        val chartAreaWidth = w * 0.48f
        val diameter = minOf(chartAreaWidth - padding * 1.5f, h - padding * 2f)
        val radius = diameter / 2f
        val centerX = padding + radius
        val centerY = h / 2f

        oval.set(
            centerX - radius,
            centerY - radius,
            centerX + radius,
            centerY + radius
        )

        var startAngle = -90f
        data.forEachIndexed { index, (_, amount) ->
            val sweepAngle = ((amount / total) * 360.0).toFloat()
            slicePaint.color = sliceColors[index % sliceColors.size]
            canvas.drawArc(oval, startAngle, sweepAngle, true, slicePaint)
            startAngle += sweepAngle
        }

        canvas.drawCircle(centerX, centerY, radius * 0.52f, centerCirclePaint)

        val legendX = chartAreaWidth + padding * 0.5f
        val dotRadius = 5f * resources.displayMetrics.density
        val visibleItems = data.take(6)
        val rowHeight = (h - padding * 2f) / maxOf(visibleItems.size, 1)

        visibleItems.forEachIndexed { index, (category, amount) ->
            val rowCenterY = padding + rowHeight * index + rowHeight / 2f
            slicePaint.color = sliceColors[index % sliceColors.size]
            canvas.drawCircle(legendX + dotRadius, rowCenterY, dotRadius, slicePaint)

            val percent = (amount / total) * 100.0
            val label = context.getString(
                R.string.pie_legend_item,
                category,
                String.format(Locale.getDefault(), "%.0f", percent)
            )

            canvas.drawText(
                label,
                legendX + dotRadius * 3f,
                rowCenterY + textPaint.textSize / 3f,
                textPaint
            )
        }
    }
}
