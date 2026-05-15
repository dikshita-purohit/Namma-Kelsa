package com.example.mindmatrixnammakelsa.data.repository

import com.example.mindmatrixnammakelsa.data.model.User
import com.example.mindmatrixnammakelsa.data.model.UserRole
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {
    private val usersCollection = firestore.collection("users")

    suspend fun createUser(user: User): Result<Unit> = try {
        usersCollection.document(user.uid).set(user).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun getUser(uid: String): Result<User?> = try {
        val document = usersCollection.document(uid).get().await()
        Result.success(document.toObject(User::class.java))
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun updateUserRole(uid: String, role: UserRole): Result<Unit> = try {
        usersCollection.document(uid).update("role", role.name).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun updateUserOnboarding(uid: String, isOnboarded: Boolean): Result<Unit> = try {
        usersCollection.document(uid).update("isOnboarded", isOnboarded).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    fun getCurrentUserId(): String? = auth.currentUser?.uid

    fun signOut() = auth.signOut()
}
