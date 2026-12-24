package com.shivprasad.pocketplan.ui

import android.animation.ObjectAnimator
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.animation.DecelerateInterpolator
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.auth.FirebaseAuth
import com.shivprasad.pocketplan.R
import com.shivprasad.pocketplan.data.formatRupees
import com.shivprasad.pocketplan.data.monthLabel
import com.shivprasad.pocketplan.databinding.FragmentHomeBinding
import com.shivprasad.pocketplan.databinding.ItemCategoryProgressBinding
import kotlinx.coroutines.launch

class HomeFragment : Fragment(R.layout.fragment_home) {

    private val vm: DashboardViewModel by viewModels()
    private var lastOverallPercent = 0

    private data class CategoryStyle(
        val iconRes: Int,
        val colorRes: Int,
        val softBgRes: Int,
    )

    private fun styleFor(category: String): CategoryStyle = when (category) {
        "Food" -> CategoryStyle(R.drawable.ic_cat_food, R.color.cat_food, R.color.cat_food_soft)
        "Travel" -> CategoryStyle(R.drawable.ic_cat_travel, R.color.cat_travel, R.color.cat_travel_soft)
        "Books" -> CategoryStyle(R.drawable.ic_cat_books, R.color.cat_books, R.color.cat_books_soft)
        "Fun" -> CategoryStyle(R.drawable.ic_cat_fun, R.color.cat_fun, R.color.cat_fun_soft)
        else -> CategoryStyle(R.drawable.ic_cat_other, R.color.cat_other, R.color.cat_other_soft)
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?,
    ) {
        val b = FragmentHomeBinding.bind(view)
        val ctx = requireContext()

        val email = FirebaseAuth.getInstance().currentUser?.email.orEmpty()
        val displayName = email.substringBefore("@").replaceFirstChar { it.uppercase() }
        b.greetingText.text =
            if (displayName.isNotBlank()) "Hi, $displayName" else "Welcome back"

        val tealDark = ContextCompat.getColor(ctx, R.color.pp_teal_dark)
        val tealSoft = ContextCompat.getColor(ctx, R.color.pp_teal_soft)
        val warning = ContextCompat.getColor(ctx, R.color.pp_warning)
        val warningSoft = ContextCompat.getColor(ctx, R.color.pp_warning_soft)
        val danger = ContextCompat.getColor(ctx, R.color.pp_danger)
        val dangerSoft = ContextCompat.getColor(ctx, R.color.pp_danger_soft)
        val primary = ContextCompat.getColor(ctx, R.color.pp_primary)
        val primarySoft = ContextCompat.getColor(ctx, R.color.pp_primary_soft)
        val heroTeal = 0xFF6BFFEA.toInt()
        val heroRed = 0xFFFFB4B4.toInt()

        fun openBudgetSetup() {
            val args = Bundle().apply {
                putString("monthId", vm.month.value)
            }
            findNavController().navigate(R.id.toBudget, args)
        }

        fun signOut() {
            FirebaseAuth.getInstance().signOut()
            findNavController().navigate(R.id.toAuth)
        }

        b.previousMonthButton.setOnClickListener { vm.previous() }
        b.nextMonthButton.setOnClickListener { vm.next() }
        b.addExpense.setOnClickListener { findNavController().navigate(R.id.toAdd) }
        b.setBudget.setOnClickListener { openBudgetSetup() }
        b.logout.setOnClickListener { signOut() }

        b.bottomNav.selectedItemId = R.id.nav_dashboard
        b.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_dashboard -> true
                R.id.nav_expenses -> {
                    findNavController().navigate(R.id.toAdd)
                    false
                }
                R.id.nav_budget -> {
                    openBudgetSetup()
                    false
                }
                R.id.nav_profile -> {
                    MaterialAlertDialogBuilder(ctx)
                        .setTitle("Student Profile")
                        .setMessage(email.ifBlank { "Signed in to PocketPlan" })
                        .setPositiveButton("Log out") { _, _ -> signOut() }
                        .setNegativeButton("Close", null)
                        .show()
                    false
                }
                else -> false
            }
        }

        val inflater = LayoutInflater.from(ctx)
        var animatedOnce = false

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    vm.month.collect { monthId ->
                        val label = monthLabel(monthId)
                        b.monthText.text = label
                        b.emptyBudgetText.text = "No budget set for $label yet."
                    }
                }

                launch {
                    vm.summary.collect { summary ->
                        val budget = summary.totalBudgetPaise
                        val spent = summary.totalSpentPaise
                        val left = summary.leftPaise

                        b.totalBudgetText.text = formatRupees(budget)
                        b.totalExpensesText.text = formatRupees(spent)
                        b.remainingBalanceText.text = formatRupees(left)
                        b.remainingBalanceText.setTextColor(if (left < 0L) heroRed else heroTeal)

                        val overallPercent = when {
                            budget <= 0L -> if (spent > 0L) 100 else 0
                            else -> minOf(100L, (spent * 100L) / budget).toInt()
                        }
                        b.overallPercentText.text = "$overallPercent%"
                        ObjectAnimator.ofInt(
                            b.overallProgress,
                            "progress",
                            lastOverallPercent,
                            overallPercent,
                        ).apply {
                            duration = 450
                            interpolator = DecelerateInterpolator()
                            start()
                        }
                        lastOverallPercent = overallPercent

                        val ringColor = when {
                            left < 0L || (budget <= 0L && spent > 0L) -> heroRed
                            overallPercent >= 80 -> 0xFFFFD166.toInt()
                            else -> heroTeal
                        }
                        b.overallProgress.setIndicatorColor(ringColor)

                        b.heroStatusText.text = when {
                            budget <= 0L && spent <= 0L -> "No budget set"
                            left < 0L -> "Over budget by ${formatRupees(-left)}"
                            overallPercent >= 80 -> "Almost at limit"
                            else -> "On track"
                        }

                        b.emptyBudgetCard.visibility = if (budget <= 0L) View.VISIBLE else View.GONE

                        val overspentCount = summary.categories.count { it.overspent }
                        if (overspentCount > 0) {
                            b.categorySummaryBadge.text = "$overspentCount overspent"
                            b.categorySummaryBadge.setTextColor(danger)
                            b.categorySummaryBadge.backgroundTintList = ColorStateList.valueOf(dangerSoft)
                        } else {
                            b.categorySummaryBadge.text = "${summary.categories.size} categories"
                            b.categorySummaryBadge.setTextColor(primary)
                            b.categorySummaryBadge.backgroundTintList = ColorStateList.valueOf(primarySoft)
                        }

                        b.categoryProgressContainer.removeAllViews()
                        summary.categories.forEachIndexed { index, progress ->
                            val row = ItemCategoryProgressBinding.inflate(
                                inflater,
                                b.categoryProgressContainer,
                                false,
                            )
                            val style = styleFor(progress.category)
                            val catColor = ContextCompat.getColor(ctx, style.colorRes)
                            val catSoft = ContextCompat.getColor(ctx, style.softBgRes)

                            row.categoryIconBg.backgroundTintList = ColorStateList.valueOf(catSoft)
                            row.categoryIcon.setImageResource(style.iconRes)
                            row.categoryIcon.imageTintList = ColorStateList.valueOf(catColor)

                            row.categoryName.text = progress.category
                            row.categoryAmount.text =
                                "${formatRupees(progress.spentPaise)} / ${formatRupees(progress.limitPaise)}"

                            val barColor = when {
                                progress.overspent -> danger
                                progress.percent >= 80 -> warning
                                else -> catColor
                            }
                            row.categoryProgress.setIndicatorColor(barColor)
                            row.categoryProgress.trackColor = catSoft

                            ObjectAnimator.ofInt(
                                row.categoryProgress,
                                "progress",
                                0,
                                progress.percent,
                            ).apply {
                                duration = 450
                                interpolator = DecelerateInterpolator()
                                start()
                            }

                            row.categoryPercent.text = "${progress.percent}%"
                            when {
                                progress.overspent -> {
                                    row.categoryPercent.setTextColor(danger)
                                    row.categoryPercent.backgroundTintList =
                                        ColorStateList.valueOf(dangerSoft)
                                    row.categoryStatus.text =
                                        "Overspent by ${formatRupees(-progress.remainingPaise)}"
                                    row.categoryStatus.setTextColor(danger)
                                    row.categoryStatus.backgroundTintList =
                                        ColorStateList.valueOf(dangerSoft)
                                    row.categoryStatus.visibility = View.VISIBLE
                                }
                                progress.percent >= 80 -> {
                                    row.categoryPercent.setTextColor(warning)
                                    row.categoryPercent.backgroundTintList =
                                        ColorStateList.valueOf(warningSoft)
                                    row.categoryStatus.text =
                                        "Near limit • ${formatRupees(progress.remainingPaise)} left"
                                    row.categoryStatus.setTextColor(warning)
                                    row.categoryStatus.backgroundTintList =
                                        ColorStateList.valueOf(warningSoft)
                                    row.categoryStatus.visibility = View.VISIBLE
                                }
                                progress.limitPaise > 0L -> {
                                    row.categoryPercent.setTextColor(catColor)
                                    row.categoryPercent.backgroundTintList =
                                        ColorStateList.valueOf(catSoft)
                                    row.categoryStatus.text =
                                        "${formatRupees(progress.remainingPaise)} left"
                                    row.categoryStatus.setTextColor(tealDark)
                                    row.categoryStatus.backgroundTintList =
                                        ColorStateList.valueOf(tealSoft)
                                    row.categoryStatus.visibility = View.VISIBLE
                                }
                                else -> {
                                    row.categoryPercent.setTextColor(catColor)
                                    row.categoryPercent.backgroundTintList =
                                        ColorStateList.valueOf(catSoft)
                                    row.categoryStatus.visibility = View.GONE
                                }
                            }

                            if (!animatedOnce) {
                                row.root.alpha = 0f
                                row.root.translationY = 24f
                                row.root.animate()
                                    .alpha(1f)
                                    .translationY(0f)
                                    .setStartDelay(index * 45L)
                                    .setDuration(260)
                                    .setInterpolator(DecelerateInterpolator())
                                    .start()
                            }

                            b.categoryProgressContainer.addView(row.root)
                        }
                        animatedOnce = true
                    }
                }
            }
        }
    }
}
