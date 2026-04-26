package com.manekelsa.app.data

import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database
import com.google.firebase.ktx.Firebase

class WorkerRepository(
    private val root: DatabaseReference = Firebase.database.reference
) {
    private val workersRef = root.child("workers")

    fun observeWorkers(
        selectedArea: String,
        onChanged: (List<Worker>) -> Unit
    ): ValueEventListener {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val workers = snapshot.children.mapNotNull { it.getValue(Worker::class.java) }
                onChanged(sortByNearestArea(workers, selectedArea))
            }

            override fun onCancelled(error: com.google.firebase.database.DatabaseError) = Unit
        }
        workersRef.addValueEventListener(listener)
        return listener
    }

    fun removeListener(listener: ValueEventListener) {
        workersRef.removeEventListener(listener)
    }

    fun saveWorkerProfile(worker: Worker) {
        if (worker.id.isBlank()) return
        workersRef.child(worker.id).setValue(worker.copy(updatedAt = System.currentTimeMillis()))
    }

    fun setAvailability(workerId: String, available: Boolean) {
        if (workerId.isBlank()) return
        workersRef.child(workerId).child("isAvailableToday").setValue(available)
        workersRef.child(workerId).child("updatedAt").setValue(System.currentTimeMillis())
    }

    fun addThumbsUp(workerId: String) {
        if (workerId.isBlank()) return
        workersRef.child(workerId).child("thumbsUpCount").runTransaction(
            object : com.google.firebase.database.Transaction.Handler {
                override fun doTransaction(
                    currentData: com.google.firebase.database.MutableData
                ): com.google.firebase.database.Transaction.Result {
                    val current = (currentData.value as? Number)?.toInt() ?: 0
                    currentData.value = current + 1
                    return com.google.firebase.database.Transaction.success(currentData)
                }

                override fun onComplete(
                    error: com.google.firebase.database.DatabaseError?,
                    committed: Boolean,
                    currentData: DataSnapshot?
                ) = Unit
            }
        )
    }

    private fun sortByNearestArea(workers: List<Worker>, selectedArea: String): List<Worker> {
        return workers.sortedWith(
            compareBy<Worker> { areaScore(it.area, selectedArea) }
                .thenByDescending { it.isAvailableToday }
                .thenByDescending { it.thumbsUpCount }
                .thenBy { it.name.lowercase() }
        )
    }

    private fun areaScore(workerArea: String, selectedArea: String): Int {
        val w = workerArea.trim().lowercase()
        val s = selectedArea.trim().lowercase()
        if (s.isBlank()) return 0
        return when {
            w == s -> 0
            w.contains(s) || s.contains(w) -> 1
            else -> 2 + levenshteinDistance(w, s)
        }
    }

    private fun levenshteinDistance(a: String, b: String): Int {
        if (a.isEmpty()) return b.length
        if (b.isEmpty()) return a.length

        val dp = IntArray(b.length + 1) { it }
        for (i in 1..a.length) {
            var previousDiagonal = dp[0]
            dp[0] = i
            for (j in 1..b.length) {
                val temp = dp[j]
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                dp[j] = minOf(
                    dp[j] + 1,
                    dp[j - 1] + 1,
                    previousDiagonal + cost
                )
                previousDiagonal = temp
            }
        }
        return dp[b.length]
    }
}
