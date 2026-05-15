package com.example.mindmatrixnammakelsa.data.repository

import android.net.Uri
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StorageRepository @Inject constructor(
    private val storage: FirebaseStorage
) {
    private val storageRef = storage.reference

    suspend fun uploadProfilePhoto(uid: String, uri: Uri): Result<String> = try {
        val ref = storageRef.child("profile_photos/$uid.jpg")
        ref.putFile(uri).await()
        val downloadUrl = ref.downloadUrl.await()
        Result.success(downloadUrl.toString())
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun uploadGalleryImage(uid: String, imageIndex: Int, uri: Uri): Result<String> = try {
        val ref = storageRef.child("work_gallery/$uid/image_$imageIndex.jpg")
        ref.putFile(uri).await()
        val downloadUrl = ref.downloadUrl.await()
        Result.success(downloadUrl.toString())
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun deleteGalleryImage(uid: String, imageIndex: Int): Result<Unit> = try {
        val ref = storageRef.child("work_gallery/$uid/image_$imageIndex.jpg")
        ref.delete().await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun deleteProfilePhoto(uid: String): Result<Unit> = try {
        val ref = storageRef.child("profile_photos/$uid.jpg")
        ref.delete().await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
}
