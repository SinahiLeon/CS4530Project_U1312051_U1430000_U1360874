package com.example.klspaint.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import com.example.klspaint.data.CloudRepository
import kotlinx.coroutines.launch

class CloudViewModel(
    private val cloudRepository: CloudRepository
) : ViewModel() {

    val message get() = cloudRepository.message
    val dataString get() = cloudRepository.dataString


    fun getCloudImages() {
        viewModelScope.launch {
            cloudRepository.getCloudImages()
        }
    }

    fun saveToCloud(title: String, imagePath: String) {
        viewModelScope.launch {
            cloudRepository.saveToCloud(title, imagePath)
        }
    }
}

object CloudViewModelProvider {
    val Factory = androidx.lifecycle.viewmodel.viewModelFactory {
        initializer {
            CloudViewModel(CloudRepository())
        }
    }
}
