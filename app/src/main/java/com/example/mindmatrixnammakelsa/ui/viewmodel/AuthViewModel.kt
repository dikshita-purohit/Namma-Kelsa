package com.example.mindmatrixnammakelsa.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mindmatrixnammakelsa.data.model.User
import com.example.mindmatrixnammakelsa.data.model.UserRole
import com.example.mindmatrixnammakelsa.data.repository.UserRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val auth: FirebaseAuth,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Initial)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _isAuthenticated = MutableStateFlow(false)
    val isAuthenticated: StateFlow<Boolean> = _isAuthenticated.asStateFlow()

    init {
        checkAuth()
    }

    private fun checkAuth() {
        val uid = auth.currentUser?.uid
        if (uid != null) {
            loadUser(uid)
            _isAuthenticated.value = true
        } else {
            _isAuthenticated.value = false
        }
    }

    fun signInWithEmailAndPassword(email: String, password: String) {
        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            try {
                auth.signInWithEmailAndPassword(email, password).await()
                val uid = auth.currentUser?.uid ?: throw Exception("Failed to get user ID")
                loadUser(uid)
                _isAuthenticated.value = true
                _uiState.value = AuthUiState.Success
            } catch (e: Exception) {
                _uiState.value = AuthUiState.Error(e.message ?: "Authentication failed")
            }
        }
    }

    fun signUpWithEmailAndPassword(email: String, password: String) {
        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            try {
                auth.createUserWithEmailAndPassword(email, password).await()
                val uid = auth.currentUser?.uid ?: throw Exception("Failed to get user ID")
                
                // Create user document
                val user = User(
                    uid = uid,
                    role = UserRole.NONE,
                    isOnboarded = false
                )
                userRepository.createUser(user)
                
                _currentUser.value = user
                _isAuthenticated.value = true
                _uiState.value = AuthUiState.Success
            } catch (e: Exception) {
                _uiState.value = AuthUiState.Error(e.message ?: "Authentication failed")
            }
        }
    }

    fun signInAnonymously() {
        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            try {
                auth.signInAnonymously().await()
                val uid = auth.currentUser?.uid ?: throw Exception("Failed to get user ID")
                
                // Create user document
                val user = User(
                    uid = uid,
                    role = UserRole.NONE,
                    isOnboarded = false
                )
                userRepository.createUser(user)
                
                _currentUser.value = user
                _isAuthenticated.value = true
                _uiState.value = AuthUiState.Success
            } catch (e: Exception) {
                _uiState.value = AuthUiState.Error(e.message ?: "Authentication failed")
            }
        }
    }

    fun selectRole(role: UserRole) {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            userRepository.updateUserRole(uid, role)
            _currentUser.value?.let { user ->
                _currentUser.value = user.copy(role = role)
            }
        }
    }

    fun completeOnboarding() {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            userRepository.updateUserOnboarding(uid, true)
            _currentUser.value?.let { user ->
                _currentUser.value = user.copy(isOnboarded = true)
            }
        }
    }

    private fun loadUser(uid: String) {
        viewModelScope.launch {
            val result = userRepository.getUser(uid)
            if (result.isSuccess) {
                _currentUser.value = result.getOrNull()
            } else {
                // User might not exist yet, create default
                val user = User(
                    uid = uid,
                    role = UserRole.NONE,
                    isOnboarded = false
                )
                userRepository.createUser(user)
                _currentUser.value = user
            }
        }
    }

    fun signOut() {
        auth.signOut()
        _currentUser.value = null
        _isAuthenticated.value = false
        _uiState.value = AuthUiState.Initial
    }

    fun resetUiState() {
        _uiState.value = AuthUiState.Initial
    }

    fun getCurrentUserId(): String? {
        return auth.currentUser?.uid
    }
}

sealed class AuthUiState {
    object Initial : AuthUiState()
    object Loading : AuthUiState()
    object Success : AuthUiState()
    data class Error(val message: String) : AuthUiState()
}
