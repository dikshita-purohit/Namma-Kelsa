package com.example.mindmatrixnammakelsa.data.model

data class SearchFilters(
    val skills: List<String> = emptyList(),
    val maxDistanceKm: Int = 5,
    val minRating: Float = 0.0f,
    val maxDailyRate: Int? = null,
    val onlyAvailable: Boolean = true
)
