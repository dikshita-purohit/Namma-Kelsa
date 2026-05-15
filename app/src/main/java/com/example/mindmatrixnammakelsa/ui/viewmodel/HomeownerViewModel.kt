package com.example.mindmatrixnammakelsa.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mindmatrixnammakelsa.data.model.Inquiry
import com.example.mindmatrixnammakelsa.data.model.InquiryStatus
import com.example.mindmatrixnammakelsa.data.model.SearchFilters
import com.example.mindmatrixnammakelsa.data.model.Worker
import com.example.mindmatrixnammakelsa.data.repository.InquiryRepository
import com.example.mindmatrixnammakelsa.data.repository.WorkerRepository
import com.google.firebase.firestore.GeoPoint
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeownerViewModel @Inject constructor(
    private val workerRepository: WorkerRepository,
    private val inquiryRepository: InquiryRepository
) : ViewModel() {

    private val _searchResults = MutableStateFlow<List<Worker>>(emptyList())
    val searchResults: StateFlow<List<Worker>> = _searchResults.asStateFlow()

    private val _selectedWorker = MutableStateFlow<Worker?>(null)
    val selectedWorker: StateFlow<Worker?> = _selectedWorker.asStateFlow()

    private val _uiState = MutableStateFlow<HomeownerUiState>(HomeownerUiState.Initial)
    val uiState: StateFlow<HomeownerUiState> = _uiState.asStateFlow()

    private var currentFilters = SearchFilters()

    fun searchWorkers(
        skills: List<String> = emptyList(),
        maxDistanceKm: Int = 5,
        userLocation: GeoPoint? = null,
        minRating: Float = 0.0f,
        onlyAvailable: Boolean = false
    ) {
        // Safe check: If the UI layers passed down a list still containing "All", filter it out 
        // to prevent querying the literal string "All" against your worker collections.
        val processedSkills = if (skills.contains("All")) {
            skills.filter { it != "All" }
        } else {
            skills
        }
        currentFilters = SearchFilters(
            skills = skills,
            maxDistanceKm = maxDistanceKm,
            minRating = minRating,
            onlyAvailable = onlyAvailable
        )

        viewModelScope.launch {
            workerRepository.searchWorkers(
                skills = skills,
                maxDistanceKm = maxDistanceKm,
                userLocation = userLocation,
                minRating = minRating,
                onlyAvailable = false
            ).collect { workers ->
                _searchResults.value = workers
            }
        }
    }

    fun selectWorker(worker: Worker) {
        _selectedWorker.value = worker
    }

    fun clearSelectedWorker() {
        _selectedWorker.value = null
    }

    fun sendInquiry(
        workerUid: String,
        homeownerUid: String,
        homeownerName: String,
        homeownerPhone: String,
        message: String
    ) {
        _uiState.value = HomeownerUiState.Loading
        viewModelScope.launch {
            try {
                val inquiry = Inquiry(
                    id = java.util.UUID.randomUUID().toString(),
                    workerUid = workerUid,
                    homeownerUid = homeownerUid,
                    homeownerName = homeownerName,
                    homeownerPhone = homeownerPhone,
                    message = message,
                    status = InquiryStatus.PENDING
                )
                inquiryRepository.createInquiry(inquiry)
                _uiState.value = HomeownerUiState.InquirySent
            } catch (e: Exception) {
                _uiState.value = HomeownerUiState.Error(e.message ?: "Failed to send inquiry")
            }
        }
    }

    fun loadWorker(uid: String) {
        viewModelScope.launch {
            val result = workerRepository.getWorker(uid)
            if (result.isSuccess) {
                _selectedWorker.value = result.getOrNull()
            } else {
                _uiState.value = HomeownerUiState.Error("Failed to load worker")
            }
        }
    }

    fun resetUiState() {
        _uiState.value = HomeownerUiState.Initial
    }
}

sealed class HomeownerUiState {
    object Initial : HomeownerUiState()
    object Loading : HomeownerUiState()
    object InquirySent : HomeownerUiState()
    data class Error(val message: String) : HomeownerUiState()
}
