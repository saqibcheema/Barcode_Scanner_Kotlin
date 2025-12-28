package com.example.callorycounter

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class FoodViewModel : androidx.lifecycle.ViewModel(){
    var productData by mutableStateOf<Product?>(null)
    var isLoading by mutableStateOf(false)

    fun fetchProduct(barcode : String){
        viewModelScope.launch {
            isLoading = true

            try {
                val response = RetrofitInstance.api.foodApiService(barcode)
                productData = response.product
            }catch (e : Exception){
                e.printStackTrace()
            }finally {
                isLoading = false
            }
        }
    }
}