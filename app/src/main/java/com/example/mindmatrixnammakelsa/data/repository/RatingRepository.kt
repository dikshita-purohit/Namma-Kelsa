package com.example.mindmatrixnammakelsa.data.repository

import com.example.mindmatrixnammakelsa.data.model.Rating
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RatingRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private val ratingsCollection = firestore.collection("ratings")

    suspend fun createRating(rating: Rating): Result<Unit> = try {
        ratingsCollection.document(rating.ratingId).set(rating).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun getWorkerRatings(workerUid: String): Result<List<Rating>> = try {
        val snapshot = ratingsCollection
            .whereEqualTo("workerUid", workerUid)
            .get()
            .await()
        val ratings = snapshot.documents.mapNotNull { it.toObject(Rating::class.java) }
        Result.success(ratings)
    } catch (e: Exception) {
        Result.failure(e)
    }

    fun getWorkerRatingsFlow(workerUid: String): Flow<List<Rating>> = callbackFlow {
        val listener = ratingsCollection
            .whereEqualTo("workerUid", workerUid)
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    close(e)
                    return@addSnapshotListener
                }

                val ratings = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Rating::class.java)
                } ?: emptyList()

                trySend(ratings)
            }

        awaitClose { listener.remove() }
    }

    suspend fun hasUserRated(workerUid: String, homeownerUid: String): Result<Boolean> = try {
        val snapshot = ratingsCollection
            .whereEqualTo("workerUid", workerUid)
            .whereEqualTo("homeownerUid", homeownerUid)
            .get()
            .await()
        Result.success(!snapshot.isEmpty)
    } catch (e: Exception) {
        Result.failure(e)
    }
}
