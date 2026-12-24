
package com.shivprasad.pocketplan

import com.shivprasad.pocketplan.data.BudgetCalculator
import com.shivprasad.pocketplan.data.Expense
import com.shivprasad.pocketplan.data.MonthlyBudget
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import com.shivprasad.pocketplan.data.CATEGORIES
class BudgetCalculatorTest {

    private fun exp(
        amount: Long,
        cat: String
    ) = Expense(
        amountPaise = amount,
        category = cat
    )

    private val budget = MonthlyBudget(
        totalLimitPaise = 300000L,
        categoryLimits = mapOf(
            "Food" to 100000L,
            "Travel" to 50000L
        ),
        carriedInPaise = 20000L
    )

    @Test
    fun totalsIncludeCarriedIn() {
        val s = BudgetCalculator.summarize(
            budget,
            listOf(
                exp(12000, "Food"),
                exp(5000, "Travel")
            )
        )

        assertEquals(320000L, s.totalBudgetPaise)
        assertEquals(17000L, s.totalSpentPaise)
        assertEquals(303000L, s.leftPaise)
    }

    @Test
    fun categoryPercent() {
        val s = BudgetCalculator.summarize(
            budget,
            listOf(exp(25000, "Food"))
        )

        val food = s.categories.first {
            it.category == "Food"
        }

        assertEquals(25, food.percent)
        assertFalse(food.overspent)
    }

    @Test
    fun overspendIsCappedAt100() {
        val s = BudgetCalculator.summarize(
            budget,
            listOf(exp(80000, "Travel"))
        )

        val travel = s.categories.first {
            it.category == "Travel"
        }

        assertEquals(100, travel.percent)
        assertEquals(-30000L, travel.remainingPaise)
        assertTrue(travel.overspent)
    }

    @Test
    fun noBudgetSetYet() {
        val s = BudgetCalculator.summarize(
            null,
            listOf(exp(1000, "Fun"))
        )

        assertEquals(0L, s.totalBudgetPaise)
        assertEquals(-1000L, s.leftPaise)

        assertEquals(
            100,
            s.categories.first { it.category == "Fun" }.percent
        )
    }

    @Test
    fun emptyMonth() {
        val s = BudgetCalculator.summarize(
            null,
            emptyList()
        )

        assertEquals(0L, s.totalSpentPaise)
        assertEquals(CATEGORIES.size, s.categories.size)
    }
}
