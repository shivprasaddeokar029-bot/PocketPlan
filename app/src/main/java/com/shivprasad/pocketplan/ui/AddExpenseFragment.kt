
package com.shivprasad.pocketplan.ui

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.datepicker.MaterialDatePicker
import com.shivprasad.pocketplan.R
import com.shivprasad.pocketplan.data.CATEGORIES
import com.shivprasad.pocketplan.databinding.FragmentAddExpenseBinding
import java.text.DateFormat
import java.util.Date
import java.util.TimeZone

class AddExpenseFragment :
    Fragment(R.layout.fragment_add_expense) {

    private val vm: AddExpenseViewModel by viewModels()

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {

        val b = FragmentAddExpenseBinding.bind(view)

        val context = requireContext().applicationContext

        fun toast(msg: String) {
            Toast.makeText(
                context,
                msg,
                Toast.LENGTH_LONG
            ).show()
        }

        val format = DateFormat.getDateInstance()
            .apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }

        fun showDate() {
            b.date.text =
                "Date: " + format.format(Date(vm.dateMillis))
        }

        showDate()

        b.category.adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            CATEGORIES
        )

        b.date.setOnClickListener {

            val picker = MaterialDatePicker.Builder
                .datePicker()
                .setSelection(vm.dateMillis)
                .build()

            picker.addOnPositiveButtonClickListener {
                vm.dateMillis = it
                showDate()
            }

            picker.show(childFragmentManager, "date")
        }

        b.save.setOnClickListener {

            val ok = vm.save(
                b.amount.text.toString(),
                b.category.selectedItem as String,
                b.note.text.toString()
            ) {
                toast("Save failed: ${it.localizedMessage}")
            }

            if (ok) {
                toast("Expense saved")
                findNavController().popBackStack()
            } else {
                toast("Enter an amount above 0")
            }
        }
    }
}