package com.example.mindmatrixnammakelsa.data.model

enum class UserRole {
    WORKER,
    HOMEOWNER,
    NONE
}

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val phoneNumber: String = "",
    val role: UserRole = UserRole.NONE,
    val isOnboarded: Boolean = false
)
