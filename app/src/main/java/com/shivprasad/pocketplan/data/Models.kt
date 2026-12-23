
package com.shivprasad.pocketplan.data

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId

// Stores one expense
data class Expense(
    @DocumentId val id: String = "",
    val amountPaise: Long = 0L,
    val category: String = "",
    val date: Timestamp = Timestamp.now(),
    val note: String = "",
    val monthId: String = "",
    val recurringRuleId: String? = null
)

// Stores monthly budget information
data class MonthlyBudget(
    val totalLimitPaise: Long = 0L,
    val categoryLimits: Map<String, Long> = emptyMap(),
    val carriedInPaise: Long = 0L
)