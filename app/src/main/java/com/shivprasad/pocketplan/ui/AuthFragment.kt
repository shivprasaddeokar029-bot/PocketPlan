
package com.shivprasad.pocketplan.ui

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import com.shivprasad.pocketplan.R
import com.shivprasad.pocketplan.databinding.FragmentAuthBinding

class AuthFragment : Fragment(R.layout.fragment_auth) {

    private val auth = FirebaseAuth.getInstance()

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {

        if (auth.currentUser != null) {
            findNavController().navigate(R.id.toHome)
            return
        }

        val b = FragmentAuthBinding.bind(view)

        fun submit(isNew: Boolean) {

            val email = b.email.text.toString().trim()
            val pass = b.password.text.toString()

            if (email.isEmpty() || pass.length < 6) {
                toast("Enter an email and a password of 6+ characters")
                return
            }

            val task: Task<AuthResult> =
                if (isNew)
                    auth.createUserWithEmailAndPassword(email, pass)
                else
                    auth.signInWithEmailAndPassword(email, pass)

            task.addOnCompleteListener {

                if (!isAdded || this.view == null) return@addOnCompleteListener

                if (it.isSuccessful) {
                    findNavController().navigate(R.id.toHome)
                } else {
                    toast(
                        it.exception?.localizedMessage
                            ?: "Something went wrong"
                    )
                }
            }
        }

        b.login.setOnClickListener {
            submit(false)
        }

        b.register.setOnClickListener {
            submit(true)
        }
    }

    private fun toast(msg: String) =
        Toast.makeText(
            requireContext(),
            msg,
            Toast.LENGTH_LONG
        ).show()
}
