package com.example.callorycounter

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import java.util.Date

class FoodViewModel : androidx.lifecycle.ViewModel(){
    var productData by mutableStateOf<Product?>(null)
    var isLoading by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)
    private var lastScannedBarcode: String? = null
    private val db = FirebaseFirestore.getInstance()

    fun fetchProduct(barcode : String){

        if (barcode == lastScannedBarcode || isLoading) {
            return
        }
        lastScannedBarcode = barcode
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            productData = null

            try {
                val response = RetrofitInstance.api.foodApiService(barcode)

                if (response.status == 1 && response.product != null) {
                    productData = response.product
                    saveToFirebase(response.product)
                } else {
                    errorMessage = "Product not found in database."
                }

            }catch (e : Exception){
                e.printStackTrace()

                errorMessage = "Network Error: Check your internet."
                lastScannedBarcode = null
            }finally {
                isLoading = false
            }
        }
    }
    private fun saveToFirebase(product: Product) {
        val historyItem = hashMapOf(
            "name" to (product.product_name ?: "Unknown"),
            "calories" to (product.nutriments?.calories ?: 0),
            "protein" to (product.nutriments?.protein ?: 0.0),
            "timestamp" to Date()
        )

        db.collection("scan_history")
            .add(historyItem)
            .addOnSuccessListener { Log.d("Firebase", "DocumentSnapshot added") }
            .addOnFailureListener { e -> Log.w("Firebase", "Error adding document", e) }
    }
}