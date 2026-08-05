package com.example.physioappvii

import androidx.lifecycle.ViewModel
import com.example.physioappvii.network.ApiService
import com.example.physioappvii.network.RetrofitInstance

class MainViewModel : ViewModel() {
    // This line defines the 'apiService' property that the screen is trying to reference.
    val apiService: ApiService = RetrofitInstance.apiService
}