package com.example.klspaint.data

import android.net.Uri
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await
import com.google.firebase.Firebase
import com.google.firebase.firestore.QuerySnapshot
import com.google.firebase.firestore.firestore
import com.google.firebase.storage.storage
import java.io.File

class CloudRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = Firebase.firestore
    private val storageRef = Firebase.storage.reference
    var message by mutableStateOf("")
    var dataString by mutableStateOf("")

    // get currently signed-in user
    val currentUser get() = auth.currentUser

    // create a new account
    suspend fun signUp(email: String, password: String) {
        auth.createUserWithEmailAndPassword(email, password).await()
    }

    // Sign in to an existing account
    suspend fun signIn(email: String, password: String) {
        auth.signInWithEmailAndPassword(email, password).await()
    }

    // sign out of the current account
    fun signOut() {
        auth.signOut()
        message = ""
        dataString = ""
    }

    // Retrieves all drawings that are stored to the cloud
    suspend fun getCloudImages(): QuerySnapshot? {
        val user = currentUser
        if (user != null) {
            try {
                // Query Firestore for documents matching their userId
                val snapshot = db.collection("CloudDrawings")
                    .whereEqualTo("userId", user.uid)
                    .get()
                    .await()
                val doc = snapshot.documents.joinToString("\n") { it.data.toString() }
                dataString = doc.ifEmpty { "No cloud drawings found" }
                return snapshot
            } catch (e: Exception) {
                Log.e("Firestore", "Error fetching", e)
                message = "Error fetching cloud images: ${e.message}"
            }
        } else {
            message = "User not signed in"
        }
        return null
    }

    suspend fun saveToCloud(title: String, imagePath: String) {
        val user = currentUser
        if (user == null) {
            message = "User not signed in"
            return
        }

        try {
            message = "Uploading image to Firebase Storage..."
            val file = File(imagePath)
            if (!file.exists()) {
                message = "Local image file not found"
                return
            }

            val imagePathInStorage = "drawings/${user.uid}/$title.png"

            // store drawing image in storage
            val fileRef = storageRef.child(imagePathInStorage)
            fileRef.putFile(Uri.fromFile(file)).await()

            // get the url of the image we just added
            val downloadUrl = fileRef.downloadUrl.await().toString()

            // store metadata in firestore, plus url of drawing
            val newData = hashMapOf(
                "userId" to user.uid,
                "imageUrl" to downloadUrl,
                "timestamp" to System.currentTimeMillis(),
                "title" to title,
            )

            val docRef = db.collection("CloudDrawings").add(newData).await()
            message = "Data saved with ID: ${docRef.id}"

        } catch (e: Exception) {
            message = "Error saving to cloud: ${e.message}"
            Log.e("Firestore", "Error saving", e)
        }
    }

    suspend fun shareToCloud(title: String, imagePath: String, email: String) {
        // if sharing on cloud, reuse image, else add image to storage
        val user = currentUser
        if (user == null) {
            message = "User not signed in"
            return
        }

        try {
            message = "Sharing image to Firebase Storage..."

            val downloadUrl: String

            if (imagePath.startsWith("https://")) {
                // Reuse the existing cloud image URL
                downloadUrl = imagePath
            } else {
                val file = File(imagePath)

                if (!file.exists()) {
                    message = "Local image file not found"
                    return
                }

                val imagePathInStorage = "drawings/${user.uid}/$title.png"

                // Store drawing image in storage
                val fileRef = storageRef.child(imagePathInStorage)

                fileRef.putFile(Uri.fromFile(file)).await()

                // Get the URL of the image
                downloadUrl = fileRef.downloadUrl.await().toString()
            }

            // Store metadata in Firestore, plus URL of drawing
            val newData = hashMapOf(
                "senderId" to user.uid,
                "imageUrl" to downloadUrl,
                "receiverEmail" to email.trim().lowercase(),
                "senderEmail" to user.email?.lowercase(),
                "timestamp" to System.currentTimeMillis(),
                "title" to title,
            )

            val docRef = db.collection("SharedDrawings").add(newData).await()
            message = "Data saved with ID: ${docRef.id}"
            Log.d("Firestore", message)

        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            message = "Error sharing to cloud: ${e.message}"
            Log.e("Firestore", "Error sharing", e)
        }
    }

    suspend fun getSharedImages(isReceiver: Boolean): QuerySnapshot? {
        val user = currentUser
        if (user != null) {
            try {
                if(!isReceiver){
                    val snapshot = db.collection("SharedDrawings")
                        .whereEqualTo("receiverEmail", user.email?.lowercase())
                        .get()
                        .await()
                    val doc = snapshot.documents.joinToString("\n") { it.data.toString() }
                    dataString = doc.ifEmpty { "No shared drawings found" }
                    return snapshot
                } else {
                    val snapshot = db.collection("SharedDrawings")
                        .whereEqualTo("senderId", user.uid)
                        .get()
                        .await()
                    val doc = snapshot.documents.joinToString("\n") { it.data.toString() }
                    dataString = doc.ifEmpty { "No shared drawings found" }
                    return snapshot
                }
            } catch (e: Exception) {
                Log.e("Firestore", "Error fetching", e)
                message = "Error fetching shared images: ${e.message}"
            }
        } else {
            message = "User not signed in"
        }
        return null
    }


    suspend fun unshareDrawing(drawingId: String) {
        if (currentUser == null)
        {
            message = "User not signed in"
            return
        }
        try {
            db.collection("SharedDrawings")
                .document(drawingId)
                .delete()
                .await()
            message = "Drawing unshared successfully"
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            message = "Error unsharing drawing: ${e.message}"
            Log.e("Firestore", "Error unsharing", e)

        }
    }
}
