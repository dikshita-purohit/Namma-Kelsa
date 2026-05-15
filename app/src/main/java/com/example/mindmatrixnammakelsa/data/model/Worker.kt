package com.example.mindmatrixnammakelsa.data.model

import com.google.firebase.firestore.GeoPoint

data class Worker(
    val uid: String = "",
    val name: String = "",
    val skills: List<String> = emptyList(),
    val dailyRate: Int = 0,
    val locality: String = "",
    val geoPoint: GeoPoint? = null,
    val isAvailable: Boolean = true,
    val avgRating: Float = 0.0f,
    val photoUrl: String = "",
    val galleryUrls: List<String> = emptyList(),
    val phoneNumber: String = "",
    val totalRatings: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)
