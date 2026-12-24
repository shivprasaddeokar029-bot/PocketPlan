
package com.shivprasad.pocketplan.data

// Stores spending information for one category
data class CategoryProgress(
    val category: String,
    val spentPaise: Long,
    val limitPaise: Long
) {
    // Remaining amount for the category (negative when overspent)
    val remainingPaise: Long
        get() = limitPaise - spentPaise

    // Checks whether spending is above the limit
    val overspent: Boolean
        get() = spentPaise > limitPaise

    // Calculates progress from 0 to 100
    val percent: Int
        get() = when {
            limitPaise <= 0L ->
                if (spentPaise > 0L) 100 else 0

            else ->
                minOf(100L, spentPaise * 100 / limitPaise).toInt()
        }
}

// Stores the complete monthly calculation
data class MonthSummary(
    val totalBudgetPaise: Long,
    val totalSpentPaise: Long,
    val leftPaise: Long,
    val categories: List<CategoryProgress>
)

// Performs all budget calculations
object BudgetCalculator {

    fun summarize(
        budget: MonthlyBudget?,
        expenses: List<Expense>
    ): MonthSummary {

        // Get category budgets
        val limits = budget?.categoryLimits.orEmpty()

        // Calculate spending in each category
        val spentBy = expenses
            .groupBy { it.category }
            .mapValues { entry ->
                entry.value.sumOf { it.amountPaise }
            }

        // Calculate category progress
        val categories = CATEGORIES.map { category ->
            CategoryProgress(
                category,
                spentBy[category] ?: 0L,
                limits[category] ?: 0L
            )
        }

        // Calculate total budget including carried money
        val totalBudget =
            (budget?.totalLimitPaise ?: 0L) +
                    (budget?.carriedInPaise ?: 0L)

        // Calculate total expenses
        val totalSpent =
            expenses.sumOf { it.amountPaise }

        // Calculate remaining money
        return MonthSummary(
            totalBudget,
            totalSpent,
            totalBudget - totalSpent,
            categories
        )
    }
}
