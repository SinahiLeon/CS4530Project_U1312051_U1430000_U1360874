package com.example.klspaint.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.klspaint.data.CloudRepository
import com.google.firebase.firestore.QuerySnapshot
import kotlinx.coroutines.launch

class CloudViewModel(
    private val cloudRepository: CloudRepository
) : ViewModel() {

    val message get() = cloudRepository.message
    val dataString get() = cloudRepository.dataString


    var cloudSnapshot by mutableStateOf<QuerySnapshot?>(null)
        private set
    var sharedWithSnapshot by mutableStateOf<QuerySnapshot?>(null)
        private set
    var sharedBySnapshot by mutableStateOf<QuerySnapshot?>(null)
        private set

    fun getCloudImages() {
        viewModelScope.launch {
            cloudSnapshot = cloudRepository.getCloudImages()
        }
    }

    fun getSharedImages() {
        viewModelScope.launch {
            sharedWithSnapshot = cloudRepository.getSharedImages(isReceiver = false)
            sharedBySnapshot = cloudRepository.getSharedImages(isReceiver = true)
        }
    }

    fun saveToCloud(title: String, imagePath: String) {
        viewModelScope.launch {
            cloudRepository.saveToCloud(title, imagePath)
        }
    }

    fun shareToCloud(title: String, imagePath: String, email: String) {
        viewModelScope.launch {
            cloudRepository.shareToCloud(title, imagePath, email)
        }
    }

    fun resetState() {
        cloudSnapshot = null
        sharedWithSnapshot = null
        sharedBySnapshot = null
    }


    fun unshareDrawing(drawingId: String) {
        viewModelScope.launch {
            cloudRepository.unshareDrawing(drawingId)
            sharedBySnapshot = cloudRepository.getSharedImages(isReceiver = true)
        }
    }
}

object CloudViewModelProvider {
    fun Factory(repository: CloudRepository) = viewModelFactory {
        initializer {
            CloudViewModel(repository)
        }
    }
}
