package com.example.mindmatrixnammakelsa.ui.viewmodel

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mindmatrixnammakelsa.data.model.Worker
import com.example.mindmatrixnammakelsa.data.repository.StorageRepository
import com.example.mindmatrixnammakelsa.data.repository.WorkerRepository
import com.google.firebase.firestore.GeoPoint
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WorkerViewModel @Inject constructor(
    private val workerRepository: WorkerRepository,
    private val storageRepository: StorageRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<WorkerUiState>(WorkerUiState.Initial)
    val uiState: StateFlow<WorkerUiState> = _uiState.asStateFlow()

    private val _worker = MutableStateFlow<Worker?>(null)
    val worker: StateFlow<Worker?> = _worker.asStateFlow()

    fun createWorker(
        uid: String,
        name: String,
        skills: List<String>,
        dailyRate: Int,
        locality: String,
        geoPoint: GeoPoint,
        phoneNumber: String,
        profilePhotoUri: Uri?
    ) {
        Log.d("WorkerViewModel", "createWorker called - uid: $uid, name: $name")
        _uiState.value = WorkerUiState.Loading
        viewModelScope.launch {
            try {
                var photoUrl = ""
                profilePhotoUri?.let {
                    Log.d("WorkerViewModel", "Uploading profile photo...")
                    val result = storageRepository.uploadProfilePhoto(uid, it)
                    if (result.isSuccess) {
                        photoUrl = result.getOrNull() ?: ""
                        Log.d("WorkerViewModel", "Photo upload success: $photoUrl")
                    } else {
                        Log.e("WorkerViewModel", "Photo upload failed: ${result.exceptionOrNull()?.message}")
                    }
                }

                val worker = Worker(
                    uid = uid,
                    name = name,
                    skills = skills,
                    dailyRate = dailyRate,
                    locality = locality,
                    geoPoint = geoPoint,
                    phoneNumber = phoneNumber,
                    photoUrl = photoUrl
                )

                Log.d("WorkerViewModel", "Creating worker in Firestore...")
                workerRepository.createWorker(worker)
                Log.d("WorkerViewModel", "Worker created successfully, setting state to Success")
                _uiState.value = WorkerUiState.Success
            } catch (e: Exception) {
                Log.e("WorkerViewModel", "Error creating worker: ${e.message}", e)
                _uiState.value = WorkerUiState.Error(e.message ?: "Failed to create worker profile")
            }
        }
    }

    fun loadWorker(uid: String) {
        _uiState.value = WorkerUiState.Loading
        viewModelScope.launch {
            val result = workerRepository.getWorker(uid)
            if (result.isSuccess) {
                _worker.value = result.getOrNull()
                _uiState.value = WorkerUiState.Success
            } else {
                _uiState.value = WorkerUiState.Error(result.exceptionOrNull()?.message ?: "Failed to load worker")
            }
        }
    }

    fun updateWorker(worker: Worker) {
        _uiState.value = WorkerUiState.Loading
        viewModelScope.launch {
            val result = workerRepository.updateWorker(worker)
            if (result.isSuccess) {
                _worker.value = worker
                _uiState.value = WorkerUiState.Success
            } else {
                _uiState.value = WorkerUiState.Error("Failed to update worker")
            }
        }
    }

    fun updateAvailability(uid: String, isAvailable: Boolean) {
        viewModelScope.launch {
            workerRepository.updateAvailability(uid, isAvailable)
            _worker.value?.let { worker ->
                _worker.value = worker.copy(isAvailable = isAvailable)
            }
        }
    }

    fun uploadGalleryImage(uid: String, imageIndex: Int, uri: Uri) {
        viewModelScope.launch {
            val result = storageRepository.uploadGalleryImage(uid, imageIndex, uri)
            if (result.isSuccess) {
                val imageUrl = result.getOrNull() ?: ""
                _worker.value?.let { worker ->
                    val updatedGallery = worker.galleryUrls.toMutableList()
                    if (updatedGallery.size <= imageIndex) {
                        updatedGallery.add(imageUrl)
                    } else {
                        updatedGallery[imageIndex] = imageUrl
                    }
                    val updatedWorker = worker.copy(galleryUrls = updatedGallery)
                    workerRepository.updateWorker(updatedWorker)
                    _worker.value = updatedWorker
                }
            }
        }
    }

    fun resetUiState() {
        _uiState.value = WorkerUiState.Initial
    }
}

sealed class WorkerUiState {
    object Initial : WorkerUiState()
    object Loading : WorkerUiState()
    object Success : WorkerUiState()
    data class Error(val message: String) : WorkerUiState()
}
