
package com.shivprasad.pocketplan.ui

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.firebase.auth.FirebaseAuth
import com.shivprasad.pocketplan.R
import com.shivprasad.pocketplan.databinding.FragmentHomeBinding

class HomeFragment : Fragment(R.layout.fragment_home) {

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {

        val b = FragmentHomeBinding.bind(view)

        b.addExpense.setOnClickListener {
            findNavController().navigate(R.id.toAdd)
        }

        b.setBudget.setOnClickListener {
            findNavController().navigate(R.id.toBudget)
        }

        b.logout.setOnClickListener {

            FirebaseAuth.getInstance().signOut()

            findNavController().navigate(R.id.toAuth)
        }
    }
}