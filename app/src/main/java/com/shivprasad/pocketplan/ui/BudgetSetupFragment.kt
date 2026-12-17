
package com.shivprasad.pocketplan.ui

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.shivprasad.pocketplan.R
import com.shivprasad.pocketplan.data.*
import com.shivprasad.pocketplan.databinding.FragmentBudgetBinding

class BudgetSetupFragment : Fragment(R.layout.fragment_budget) {

    private val repo = BudgetRepository()

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {

        val b = FragmentBudgetBinding.bind(view)

        val context = requireContext().applicationContext

        fun toast(msg: String) {
            Toast.makeText(
                context,
                msg,
                Toast.LENGTH_LONG
            ).show()
        }

        b.save.setOnClickListener {

            val total = toPaise(
                b.total.text.toString()
            )

            // Same order as CATEGORIES
            val inputs = listOf(
                b.food,
                b.travel,
                b.books,
                b.funLimit,
                b.other
            )

            val limits = inputs.map {
                toPaise(
                    it.text.toString().ifBlank { "0" }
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
                toast(
                    "Category limits add up to more than the total"
                )
                return@setOnClickListener
            }


            b.save.isEnabled = false

            repo.saveBudget(
                monthIdOf(System.currentTimeMillis()),
                total,
                CATEGORIES.zip(values).toMap(),
                onSuccess = {
                    if (!isAdded || this.view == null) return@saveBudget
                    toast("Budget saved successfully!")
                    findNavController().popBackStack()
                },
                onError = {
                    if (!isAdded || this.view == null) return@saveBudget
                    b.save.isEnabled = true
                    toast("Save failed: ${it.localizedMessage}")
                }
            )
        }
    }
}
