package com.faris.tasapplication

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class WisataViewModel : ViewModel() {
    private val _wisataResmi = MutableLiveData<List<WisataResmi>>()
    val wisataResmi: LiveData<List<WisataResmi>> = _wisataResmi

    fun fetchWisataResmi() {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.apiService.getWisataResmi()
                if (response.status == "success") {
                    _wisataResmi.postValue(response.dataWisata)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}