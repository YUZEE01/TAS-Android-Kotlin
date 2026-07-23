package com.faris.tasapplication

import retrofit2.http.GET

interface ApiService {
    @GET("v1/a8d23a9c-b132-487c-b492-a09454ae3574")
    suspend fun getWisataResmi(): ApiResponse
}