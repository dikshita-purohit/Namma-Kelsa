package com.example.mindmatrixnammakelsa.data.repository

import com.example.mindmatrixnammakelsa.data.model.Inquiry
import com.example.mindmatrixnammakelsa.data.model.InquiryStatus
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InquiryRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private val inquiriesCollection = firestore.collection("inquiries")

    suspend fun createInquiry(inquiry: Inquiry): Result<Unit> = try {
        inquiriesCollection.document(inquiry.id).set(inquiry).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun getWorkerInquiries(workerUid: String): Result<List<Inquiry>> = try {
        val snapshot = inquiriesCollection
            .whereEqualTo("workerUid", workerUid)
            .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .get()
            .await()
        val inquiries = snapshot.documents.mapNotNull { it.toObject(Inquiry::class.java) }
        Result.success(inquiries)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun getHomeownerInquiries(homeownerUid: String): Result<List<Inquiry>> = try {
        val snapshot = inquiriesCollection
            .whereEqualTo("homeownerUid", homeownerUid)
            .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .get()
            .await()
        val inquiries = snapshot.documents.mapNotNull { it.toObject(Inquiry::class.java) }
        Result.success(inquiries)
    } catch (e: Exception) {
        Result.failure(e)
    }

    fun getWorkerInquiriesFlow(workerUid: String): Flow<List<Inquiry>> = callbackFlow {
        val listener = inquiriesCollection
            .whereEqualTo("workerUid", workerUid)
            .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    close(e)
                    return@addSnapshotListener
                }

                val inquiries = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Inquiry::class.java)
                } ?: emptyList()

                trySend(inquiries)
            }

        awaitClose { listener.remove() }
    }

    suspend fun updateInquiryStatus(
        inquiryId: String,
        status: InquiryStatus
    ): Result<Unit> = try {
        inquiriesCollection.document(inquiryId).update("status", status).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
}
