package com.example.planerpodryzaliczenie.data.remote

import com.example.planerpodryzaliczenie.data.remote.dto.DirectionsRequest
import com.example.planerpodryzaliczenie.data.remote.dto.DirectionsResponse
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path

interface OrsApi {
    @POST("v2/directions/{profile}/geojson")
    suspend fun directions(
        @Path("profile") profile: String,
        @Body body: DirectionsRequest
    ): DirectionsResponse
}
