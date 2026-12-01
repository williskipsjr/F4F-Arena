package com.f4f.arena.data.model

import com.google.gson.annotations.SerializedName

data class PlayDateItem(
    @SerializedName("date") val date: String,
    @SerializedName("note") val note: String? = null
)

data class PlayDatesListResponse(
    @SerializedName("data") val data: List<PlayDateItem>
)

data class TogglePlayDateRequest(
    @SerializedName("date") val date: String,
    @SerializedName("note") val note: String? = null
)

data class TogglePlayDateResponse(
    @SerializedName("marked") val marked: Boolean,
    @SerializedName("data") val data: List<PlayDateItem>
)

data class SetPlayDatesRequest(
    @SerializedName("dates") val dates: List<String>
)
