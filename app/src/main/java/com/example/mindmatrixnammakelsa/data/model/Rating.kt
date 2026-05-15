package com.example.mindmatrixnammakelsa.data.model

data class Rating(
    val ratingId: String = "",
    val workerUid: String = "",
    val homeownerUid: String = "",
    val rating: Float = 0.0f,
    val review: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
