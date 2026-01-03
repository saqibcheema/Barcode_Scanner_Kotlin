package com.example.callorycounter

import com.google.gson.annotations.SerializedName

// This is the class your API returns. It MUST have 'product' and 'status'.
data class ProductResponse(
    val product: Product?,
    val status: Int
)

data class Product(
    val product_name: String?,
    val nutriments: Nutriments?
)

data class Nutriments(
    @SerializedName("energy-kcal_100g") val calories: Double?,
    @SerializedName("proteins_100g") val protein: Double?,
    @SerializedName("carbohydrates_100g") val carbs: Double?,
    @SerializedName("fat_100g") val fat: Double?
)