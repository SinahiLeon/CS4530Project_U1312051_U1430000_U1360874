package com.example.klspaint.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.klspaint.data.CloudRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class AuthViewModel(
    private val repository: CloudRepository
) : ViewModel() {

    // Authentication state
    var currentUser by mutableStateOf(repository.currentUser)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf("")
        private set

    // Create a new account
    fun signUp(email: String, password: String) {
        authenticate { repository.signUp(email.trim(), password) }
    }

    // Sign-in to an existing account
    fun signIn(email: String, password: String) {
        authenticate { repository.signIn(email.trim(), password)}
    }

    // Handle asynchronous authentication requests
    private fun authenticate(action: suspend () -> Unit) {
        if (isLoading)
            return

        isLoading = true
        errorMessage = ""

        viewModelScope.launch {
            try {
                action()
                currentUser = repository.currentUser
            }
            catch (e: CancellationException) {
                throw e
            } catch(e: Exception) {
                errorMessage = e.localizedMessage
                    ?: "Authentication failed."
            } finally {
                isLoading = false
            }
        }
    }

    // sign out of the current account
    fun signOut(onSignedOut: () -> Unit = {}) {
        if (isLoading) return

        repository.signOut()
        currentUser = null
        errorMessage = ""
        onSignedOut()
    }


}