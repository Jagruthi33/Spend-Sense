package com.example.spendsense.data

import com.example.spendsense.model.Transaction
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.channels.awaitClose

class AnalyticsRepository {

    private val db = FirebaseFirestore.getInstance()

    fun getTransactions(userId: String): Flow<List<Transaction>> = callbackFlow {
        val listener = db.collection("users")
            .document(userId)
            .collection("expenses")
            .addSnapshotListener { snapshot, _ ->
                val list = snapshot?.documents?.mapNotNull {
                    it.toObject(Transaction::class.java)
                } ?: emptyList()
                trySend(list)
            }

        awaitClose { listener.remove() }
    }
}
