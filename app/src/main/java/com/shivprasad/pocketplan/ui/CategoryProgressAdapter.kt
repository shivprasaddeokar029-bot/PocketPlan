package com.shivprasad.pocketplan.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import com.shivprasad.pocketplan.R
import com.shivprasad.pocketplan.data.CategoryProgress
import com.shivprasad.pocketplan.data.formatRupees

class CategoryProgressAdapter(
    private val items: List<CategoryProgress>,
) {
    fun show(container: ViewGroup) {
        container.removeAllViews()

        items.forEach { item ->
            val view = LayoutInflater.from(container.context)
                .inflate(R.layout.item_category_progress, container, false)

            val name = view.findViewById<TextView>(R.id.categoryName)
            val amount = view.findViewById<TextView>(R.id.categoryAmount)
            val progress = view.findViewById<ProgressBar>(R.id.categoryProgress)

            val budget = item.limitPaise
            val spent = item.spentPaise
            val remaining = item.remainingPaise
            val status = if (item.overspent) {
                "Overspent by ${formatRupees(-remaining)}"
            } else {
                "${formatRupees(remaining)} left"
            }

            name.text = item.category
            amount.text = "${formatRupees(spent)} / ${formatRupees(budget)} ($status)"
            progress.progress = item.percent

            container.addView(view)
        }
    }
}
