package com.shivprasad.pocketplan.ui

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.google.firebase.auth.FirebaseAuth
import com.shivprasad.pocketplan.R
import com.shivprasad.pocketplan.data.formatRupees
import com.shivprasad.pocketplan.data.monthLabel
import com.shivprasad.pocketplan.databinding.FragmentHomeBinding
import com.shivprasad.pocketplan.databinding.ItemCategoryProgressBinding
import kotlinx.coroutines.launch

class HomeFragment : Fragment(R.layout.fragment_home) {

    private val vm: DashboardViewModel by viewModels()

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?,
    ) {
        val b = FragmentHomeBinding.bind(view)
        val green = Color.parseColor("#218838")
        val red = Color.parseColor("#D9534F")

        b.previousMonthButton.setOnClickListener {
            vm.previous()
        }

        b.nextMonthButton.setOnClickListener {
            vm.next()
        }

        b.addExpense.setOnClickListener {
            findNavController().navigate(R.id.toAdd)
        }

        b.setBudget.setOnClickListener {
            val args = Bundle().apply {
                putString("monthId", vm.month.value)
            }
            findNavController().navigate(R.id.toBudget, args)
        }

        b.logout.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            findNavController().navigate(R.id.toAuth)
        }

        val inflater = LayoutInflater.from(requireContext())

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    vm.month.collect { monthId ->
                        val label = monthLabel(monthId)
                        b.monthText.text = label
                        b.setBudget.text = "Set budget for $label"
                    }
                }

                launch {
                    vm.summary.collect { summary ->
                        b.totalBudgetText.text = formatRupees(summary.totalBudgetPaise)
                        b.totalExpensesText.text = formatRupees(summary.totalSpentPaise)
                        b.remainingBalanceText.text = formatRupees(summary.leftPaise)
                        b.remainingBalanceText.setTextColor(
                            if (summary.leftPaise < 0L) red else green,
                        )

                        b.categoryProgressContainer.removeAllViews()
                        summary.categories.forEach { progress ->
                            val row = ItemCategoryProgressBinding.inflate(
                                inflater,
                                b.categoryProgressContainer,
                                false,
                            )
                            row.categoryName.text = progress.category
                            row.categoryAmount.text =
                                "${formatRupees(progress.spentPaise)} / ${formatRupees(progress.limitPaise)}"
                            row.categoryProgress.progress = progress.percent
                            row.categoryProgress.progressTintList = ColorStateList.valueOf(
                                if (progress.overspent) red else green,
                            )
                            if (progress.overspent) {
                                row.categoryStatus.text =
                                    "Overspent by ${formatRupees(-progress.remainingPaise)}"
                                row.categoryStatus.visibility = View.VISIBLE
                            } else {
                                row.categoryStatus.visibility = View.GONE
                            }
                            b.categoryProgressContainer.addView(row.root)
                        }
                    }
                }
            }
        }
    }
}
