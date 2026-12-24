package com.shivprasad.pocketplan.ui

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.google.android.material.progressindicator.LinearProgressIndicator
import com.shivprasad.pocketplan.R
import com.shivprasad.pocketplan.data.CategoryProgress
import com.shivprasad.pocketplan.data.formatRupees

class CategoryProgressAdapter(
    private val items: List<CategoryProgress>,
) {
    fun show(container: ViewGroup) {
        container.removeAllViews()
        val ctx = container.context
        val danger = ContextCompat.getColor(ctx, R.color.pp_danger)
        val dangerSoft = ContextCompat.getColor(ctx, R.color.pp_danger_soft)
        val tealDark = ContextCompat.getColor(ctx, R.color.pp_teal_dark)
        val tealSoft = ContextCompat.getColor(ctx, R.color.pp_teal_soft)

        items.forEach { item ->
            val view = LayoutInflater.from(ctx)
                .inflate(R.layout.item_category_progress, container, false)

            val name = view.findViewById<TextView>(R.id.categoryName)
            val amount = view.findViewById<TextView>(R.id.categoryAmount)
            val percent = view.findViewById<TextView>(R.id.categoryPercent)
            val progress = view.findViewById<LinearProgressIndicator>(R.id.categoryProgress)
            val status = view.findViewById<TextView>(R.id.categoryStatus)

            val budget = item.limitPaise
            val spent = item.spentPaise
            val remaining = item.remainingPaise

            name.text = item.category
            amount.text = "${formatRupees(spent)} / ${formatRupees(budget)}"
            percent.text = "${item.percent}%"
            progress.progress = item.percent

            if (item.overspent) {
                progress.setIndicatorColor(danger)
                status.text = "Overspent by ${formatRupees(-remaining)}"
                status.setTextColor(danger)
                status.backgroundTintList = ColorStateList.valueOf(dangerSoft)
                status.visibility = View.VISIBLE
            } else {
                progress.setIndicatorColor(ContextCompat.getColor(ctx, R.color.pp_primary))
                status.text = "${formatRupees(remaining)} left"
                status.setTextColor(tealDark)
                status.backgroundTintList = ColorStateList.valueOf(tealSoft)
                status.visibility = View.VISIBLE
            }

            container.addView(view)
        }
    }
}
