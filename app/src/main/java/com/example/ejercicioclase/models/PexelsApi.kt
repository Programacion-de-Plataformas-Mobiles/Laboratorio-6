package com.example.ejercicioclase.models

import com.example.ejercicioclase.BuildConfig
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface PexelsApi {
    @GET("curated")
    fun getCurated(
        @Header("Authorization") apiKey: String = BuildConfig.PEXELS_API_KEY,
        @Query("page") page: Int,
        @Query("per_page") perPage: Int
    ): Call<PexelsResponse>

    @GET("search")
    fun searchPhotos(
        @Header("Authorization") apiKey: String = BuildConfig.PEXELS_API_KEY,
        @Query("query") query: String,
        @Query("page") page: Int,
        @Query("per_page") perPage: Int
    ): Call<PexelsResponse> // Asumimos que la respuesta de búsqueda es igual a curated
}