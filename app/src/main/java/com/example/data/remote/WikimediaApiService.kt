package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Path

@JsonClass(generateAdapter = true)
data class OnThisDayResponse(
    val selected: List<WikiEventDto>? = null,
    val events: List<WikiEventDto>? = null,
    val births: List<WikiEventDto>? = null,
    val deaths: List<WikiEventDto>? = null,
    val holidays: List<WikiEventDto>? = null
)

@JsonClass(generateAdapter = true)
data class WikiEventDto(
    val text: String? = null,
    val year: Int? = null,
    val pages: List<WikiPageDto>? = null
)

@JsonClass(generateAdapter = true)
data class WikiPageDto(
    val title: String? = null,
    val normalizedtitle: String? = null,
    val extract: String? = null,
    val thumbnail: WikiThumbnailDto? = null,
    @Json(name = "content_urls") val contentUrls: WikiContentUrlsDto? = null
)

@JsonClass(generateAdapter = true)
data class WikiThumbnailDto(
    val source: String? = null,
    val width: Int? = null,
    val height: Int? = null
)

@JsonClass(generateAdapter = true)
data class WikiContentUrlsDto(
    val desktop: WikiUrlItemDto? = null,
    val mobile: WikiUrlItemDto? = null
)

@JsonClass(generateAdapter = true)
data class WikiUrlItemDto(
    val page: String? = null
)

interface WikimediaApiService {
    @GET("api/rest_v1/feed/onthisday/all/{month}/{day}")
    suspend fun getOnThisDay(
        @Path("month") month: String,
        @Path("day") day: String
    ): OnThisDayResponse
}
