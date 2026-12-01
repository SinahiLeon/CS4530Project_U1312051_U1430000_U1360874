package com.example.klspaint.data

import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await

class CloudRepository {

    private val auth = FirebaseAuth.getInstance()

    // get currently signed-in user
    val currentUser get() = auth.currentUser

    // create a new account
    suspend fun signUp(email: String, password: String) {
        auth.createUserWithEmailAndPassword(email, password).await()
    }

    // Sign into an existing account
    suspend fun signIn(email: String, password: String) {
        auth.signInWithEmailAndPassword(email, password).await()
    }

    // sign out of the current account
    fun signOut() {
        auth.signOut()
    }


}