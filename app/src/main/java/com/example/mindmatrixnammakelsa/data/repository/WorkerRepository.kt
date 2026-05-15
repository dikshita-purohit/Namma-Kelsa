package com.example.mindmatrixnammakelsa.data.repository

import com.example.mindmatrixnammakelsa.data.model.Worker
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.GeoPoint
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WorkerRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private val workersCollection = firestore.collection("workers")

    suspend fun createWorker(worker: Worker): Result<Unit> = try {
        workersCollection.document(worker.uid).set(worker).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun getWorker(uid: String): Result<Worker?> = try {
        val document = workersCollection.document(uid).get().await()
        Result.success(document.toObject(Worker::class.java))
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun updateWorker(worker: Worker): Result<Unit> = try {
        workersCollection.document(worker.uid).set(worker).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun updateAvailability(uid: String, isAvailable: Boolean): Result<Unit> = try {
        workersCollection.document(uid).update("isAvailable", isAvailable).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun updateRating(uid: String, avgRating: Float, totalRatings: Int): Result<Unit> = try {
        workersCollection.document(uid).update(
            mapOf(
                "avgRating" to avgRating,
                "totalRatings" to totalRatings
            )
        ).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    fun searchWorkers(
        skills: List<String>,
        maxDistanceKm: Int,
        userLocation: GeoPoint?,
        minRating: Float,
        onlyAvailable: Boolean
    ): Flow<List<Worker>> = callbackFlow {
        var query: com.google.firebase.firestore.Query = workersCollection

        if (skills.isNotEmpty()) {
            query = query.whereArrayContainsAny("skills", skills)
        }

        if (onlyAvailable) {
            query = query.whereEqualTo("isAvailable", true)
        }

        if (minRating > 0) {
            query = query.whereGreaterThanOrEqualTo("avgRating", minRating)
        }

        val listener = query.addSnapshotListener { snapshot, e ->
            if (e != null) {
                close(e)
                return@addSnapshotListener
            }

            val workers = snapshot?.documents?.mapNotNull { doc ->
                doc.toObject(Worker::class.java)
            } ?: emptyList()

            // Filter by distance if location is provided
            val filteredWorkers = if (userLocation != null) {
                workers.filter { worker ->
                    worker.geoPoint?.let { geoPoint ->
                        calculateDistance(userLocation, geoPoint) <= maxDistanceKm
                    } ?: true
                }
            } else {
                workers
            }

            trySend(filteredWorkers)
        }

        awaitClose { listener.remove() }
    }

    private fun calculateDistance(loc1: GeoPoint, loc2: GeoPoint): Double {
        val earthRadius = 6371.0 // km
        val dLat = Math.toRadians(loc2.latitude - loc1.latitude)
        val dLon = Math.toRadians(loc2.longitude - loc1.longitude)
        val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(loc1.latitude)) * Math.cos(Math.toRadians(loc2.latitude)) *
                Math.sin(dLon / 2) * Math.sin(dLon / 2)
        val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
        return earthRadius * c
    }
}
