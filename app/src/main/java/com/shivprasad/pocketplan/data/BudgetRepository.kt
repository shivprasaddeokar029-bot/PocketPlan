
package com.shivprasad.pocketplan.data

import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import java.util.Date
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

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

    fun expensesFlow(monthId: String): Flow<List<Expense>> =
        callbackFlow {

            val registration = userDoc()
                .collection("expenses")
                .whereEqualTo("monthId", monthId)
                .addSnapshotListener { snap, error ->

                    if (error != null) {
                        close(error)
                        return@addSnapshotListener
                    }

                    if (snap != null) {
                        val list = snap.toObjects(
                            Expense::class.java
                        )

                        trySend(
                            list.sortedByDescending { it.date }
                        )
                    }
                }

            awaitClose {
                registration.remove()
            }
        }

    fun budgetFlow(monthId: String): Flow<MonthlyBudget?> =
        callbackFlow {

            val registration = userDoc()
                .collection("monthlyBudgets")
                .document(monthId)
                .addSnapshotListener { snap, error ->

                    if (error != null) {
                        close(error)
                        return@addSnapshotListener
                    }

                    // Null means no budget is set yet
                    trySend(
                        snap?.toObject(MonthlyBudget::class.java)
                    )
                }

            awaitClose {
                registration.remove()
            }
        }
}
