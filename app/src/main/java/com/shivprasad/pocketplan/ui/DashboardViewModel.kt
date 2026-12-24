
package com.shivprasad.pocketplan.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shivprasad.pocketplan.data.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModel : ViewModel() {

    private val repo = BudgetRepository()

    // Currently selected month
    private val _month =
        MutableStateFlow(currentMonthId())

    val month: StateFlow<String> = _month

    // Move to previous month
    fun previous() {
        _month.value = shiftMonth(_month.value, -1)
    }

    // Move to next month, but not beyond current month
    fun next() {
        val target = shiftMonth(_month.value, 1)

        if (target <= currentMonthId()) {
            _month.value = target
        }
    }

    // Get budget for selected month
    private val budget = _month.flatMapLatest { id ->
        repo.budgetFlow(id).catch {
            emit(null)
        }
    }

    // Get expenses for selected month
    val expenses: StateFlow<List<Expense>> =
        _month.flatMapLatest { id ->
            repo.expensesFlow(id).catch {
                emit(emptyList())
            }
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    // Combine budget and expenses
    val summary: StateFlow<MonthSummary> =
        combine(budget, expenses) { b, e ->
            BudgetCalculator.summarize(b, e)
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            BudgetCalculator.summarize(null, emptyList())
        )
}