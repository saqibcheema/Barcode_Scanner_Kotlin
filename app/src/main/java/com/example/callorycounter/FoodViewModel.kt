package com.example.callorycounter

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class FoodViewModel : androidx.lifecycle.ViewModel(){
    var productData by mutableStateOf<Product?>(null)
    var isLoading by mutableStateOf(false)

    var errorMessage by mutableStateOf<String?>(null)

    fun fetchProduct(barcode : String){
        viewModelScope.launch {
            isLoading = true
            errorMessage = null // Reset error before new search
            productData = null  // Reset old data

            try {
                val response = RetrofitInstance.api.foodApiService(barcode)

                if (response.status == 1 && response.product != null) {
                    productData = response.product
                } else {
                    errorMessage = "Product not found in database."
                }

            }catch (e : Exception){
                e.printStackTrace()
                // Handle network errors (no internet, timeout)
                errorMessage = "Network Error: Check your internet."
            }finally {
                isLoading = false
            }
        }
    }
}