
package com.shivprasad.pocketplan.data

import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import java.util.Date

class BudgetRepository {

    private val db = FirebaseFirestore.getInstance()

    private fun userDoc() = db.collection("users")
        .document(
            checkNotNull(
                FirebaseAuth.getInstance().currentUser
            ).uid
        )


    fun saveBudget(
        monthId: String,
        total: Long,
        limits: Map<String, Long>,
        onSuccess: () -> Unit = {},
        onError: (Exception) -> Unit
    ) {

        val data = mapOf(
            "totalLimitPaise" to total,
            "categoryLimits" to limits,
            "carriedInPaise" to FieldValue.increment(0L)
        )

        userDoc()
            .collection("monthlyBudgets")
            .document(monthId)
            .set(data, SetOptions.merge())
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener(onError)
    }


    fun addExpense(
        amount: Long,
        category: String,
        millis: Long,
        note: String,
        onError: (Exception) -> Unit
    ) {

        val data = hashMapOf(
            "amountPaise" to amount,
            "category" to category,
            "date" to Timestamp(Date(millis)),
            "note" to note,
            "monthId" to monthIdOf(millis),
            "recurringRuleId" to null
        )

        userDoc()
            .collection("expenses")
            .add(data)
            .addOnFailureListener(onError)
    }
}
