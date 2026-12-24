package com.shivprasad.pocketplan.ui

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.shivprasad.pocketplan.R
import com.shivprasad.pocketplan.data.*
import com.shivprasad.pocketplan.databinding.FragmentBudgetBinding
import java.math.BigDecimal
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

class BudgetSetupFragment : Fragment(R.layout.fragment_budget) {

    private val repo = BudgetRepository()

    private fun paiseToInput(paise: Long): String =
        if (paise == 0L) "" else BigDecimal.valueOf(paise).movePointLeft(2).stripTrailingZeros().toPlainString()

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?,
    ) {
        val b = FragmentBudgetBinding.bind(view)
        val context = requireContext().applicationContext
        val monthId = arguments?.getString("monthId").orEmpty().ifBlank { currentMonthId() }
        val label = monthLabel(monthId)

        b.monthTitle.text = "Budget for $label"
        b.save.text = "Save $label budget"

        // Same order as CATEGORIES
        val inputs = listOf(
            b.food,
            b.travel,
            b.books,
            b.funLimit,
            b.other,
        )

        if (savedInstanceState == null) {
            viewLifecycleOwner.lifecycleScope.launch {
                val existing = repo.budgetFlow(monthId)
                    .catch { emit(null) }
                    .firstOrNull()
                    ?: return@launch

                if (b.total.text.isNullOrBlank()) {
                    b.total.setText(paiseToInput(existing.totalLimitPaise))
                }
                CATEGORIES.forEachIndexed { index, category ->
                    val field = inputs[index]
                    if (field.text.isNullOrBlank()) {
                        val value = existing.categoryLimits[category] ?: 0L
                        field.setText(paiseToInput(value))
                    }
                }
            }
        }

        fun toast(msg: String) {
            Toast.makeText(
                context,
                msg,
                Toast.LENGTH_LONG,
            ).show()
        }

        b.save.setOnClickListener {
            val total = toPaise(
                b.total.text.toString(),
            )

            val limits = inputs.map {
                toPaise(
                    it.text.toString().ifBlank { "0" },
                )
            }

            if (
                total == null ||
                total == 0L ||
                limits.any { it == null }
            ) {
                toast("Enter valid amounts")
                return@setOnClickListener
            }

            val values = limits.filterNotNull()

            if (values.sum() > total) {
                toast("Category limits add up to more than the total")
                return@setOnClickListener
            }

            b.save.isEnabled = false

            repo.saveBudget(
                monthId,
                total,
                CATEGORIES.zip(values).toMap(),
                onSuccess = {
                    if (!isAdded || this.view == null) return@saveBudget
                    toast("Budget saved for $label")
                    findNavController().popBackStack()
                },
                onError = {
                    if (!isAdded || this.view == null) return@saveBudget
                    b.save.isEnabled = true
                    toast("Save failed: ${it.localizedMessage}")
                },
            )
        }
    }
}
