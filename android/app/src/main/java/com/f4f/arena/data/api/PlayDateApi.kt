package com.f4f.arena.data.api

import com.f4f.arena.data.model.PlayDatesListResponse
import com.f4f.arena.data.model.SetPlayDatesRequest
import com.f4f.arena.data.model.TogglePlayDateRequest
import com.f4f.arena.data.model.TogglePlayDateResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

interface PlayDateApi {
    @GET("api/v1/play-dates")
    suspend fun listPlayDates(): Response<PlayDatesListResponse>

    @POST("api/v1/play-dates/toggle")
    suspend fun togglePlayDate(
        @Header("Authorization") bearerToken: String,
        @Body request: TogglePlayDateRequest
    ): Response<TogglePlayDateResponse>

    @POST("api/v1/play-dates/set")
    suspend fun setPlayDates(
        @Header("Authorization") bearerToken: String,
        @Body request: SetPlayDatesRequest
    ): Response<PlayDatesListResponse>
}
