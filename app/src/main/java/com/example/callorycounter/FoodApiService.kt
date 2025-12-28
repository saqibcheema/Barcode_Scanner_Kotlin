package com.example.callorycounter
import retrofit2.http.GET
import retrofit2.http.Path

interface FoodApiService {

    @GET("api/v0/product/{barcode}.json")
    suspend fun foodApiService(
        @Path("barcode") barcode : String
    ) : ProductResponse
}
