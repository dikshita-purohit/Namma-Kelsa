package com.example.mindmatrixnammakelsa.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mindmatrixnammakelsa.data.model.Rating
import com.example.mindmatrixnammakelsa.data.model.Worker
import com.example.mindmatrixnammakelsa.data.repository.RatingRepository
import com.example.mindmatrixnammakelsa.data.repository.WorkerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RatingViewModel @Inject constructor(
    private val ratingRepository: RatingRepository,
    private val workerRepository: WorkerRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<RatingUiState>(RatingUiState.Initial)
    val uiState: StateFlow<RatingUiState> = _uiState.asStateFlow()

    private val _workerRatings = MutableStateFlow<List<Rating>>(emptyList())
    val workerRatings: StateFlow<List<Rating>> = _workerRatings.asStateFlow()

    private val _hasRated = MutableStateFlow(false)
    val hasRated: StateFlow<Boolean> = _hasRated.asStateFlow()

    fun loadWorkerRatings(workerUid: String) {
        viewModelScope.launch {
            ratingRepository.getWorkerRatingsFlow(workerUid).collect { ratings ->
                _workerRatings.value = ratings
            }
        }
    }

    fun checkIfUserRated(workerUid: String, homeownerUid: String) {
        viewModelScope.launch {
            val result = ratingRepository.hasUserRated(workerUid, homeownerUid)
            if (result.isSuccess) {
                _hasRated.value = result.getOrNull() ?: false
            } else {
                _hasRated.value = false
            }
        }
    }

    fun submitRating(
        workerUid: String,
        homeownerUid: String,
        rating: Float,
        review: String,
        currentWorker: Worker
    ) {
        _uiState.value = RatingUiState.Loading
        viewModelScope.launch {
            try {
                val ratingId = java.util.UUID.randomUUID().toString()
                val newRating = Rating(
                    ratingId = ratingId,
                    workerUid = workerUid,
                    homeownerUid = homeownerUid,
                    rating = rating,
                    review = review
                )

                ratingRepository.createRating(newRating)

                // Update worker's average rating
                val ratings = ratingRepository.getWorkerRatings(workerUid).getOrNull() ?: emptyList()
                val allRatings = ratings + newRating
                val avgRating = allRatings.map { it.rating }.average().toFloat()
                val totalRatings = allRatings.size

                workerRepository.updateRating(workerUid, avgRating, totalRatings)

                _hasRated.value = true
                _uiState.value = RatingUiState.Success
            } catch (e: Exception) {
                _uiState.value = RatingUiState.Error(e.message ?: "Failed to submit rating")
            }
        }
    }

    fun resetUiState() {
        _uiState.value = RatingUiState.Initial
    }
}

sealed class RatingUiState {
    object Initial : RatingUiState()
    object Loading : RatingUiState()
    object Success : RatingUiState()
    data class Error(val message: String) : RatingUiState()
}
