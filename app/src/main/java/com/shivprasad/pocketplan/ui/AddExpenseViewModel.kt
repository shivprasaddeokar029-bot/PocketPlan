
package com.shivprasad.pocketplan.ui

import androidx.lifecycle.ViewModel
import com.google.android.material.datepicker.MaterialDatePicker
import com.shivprasad.pocketplan.data.BudgetRepository
import com.shivprasad.pocketplan.data.toPaise

class AddExpenseViewModel : ViewModel() {

    private val repo = BudgetRepository()

    var dateMillis: Long =
        MaterialDatePicker.todayInUtcMilliseconds()

    /**
     * Returns false if the amount is not above 0.
     */
    fun save(
        amountText: String,
        category: String,
        note: String,
        onError: (Exception) -> Unit
    ): Boolean {

        val amount = toPaise(amountText)

        if (amount == null || amount == 0L) {
            return false
        }

        repo.addExpense(
            amount,
            category,
            dateMillis,
            note.trim(),
            onError
        )

        return true
    }
}