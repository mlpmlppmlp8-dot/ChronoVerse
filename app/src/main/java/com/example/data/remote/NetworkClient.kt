package com.example.data.remote

import android.content.Context
import com.squareup.moshi.Moshi
import okhttp3.Cache
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.io.File
import java.util.concurrent.TimeUnit

object NetworkClient {
    private const val ZH_WIKI_BASE_URL = "https://zh.wikipedia.org/"
    private const val EN_WIKI_BASE_URL = "https://en.wikipedia.org/"

    fun createOkHttpClient(context: Context): OkHttpClient {
        val cacheDir = File(context.cacheDir, "chrono_http_cache")
        val cache = Cache(cacheDir, 15L * 1024L * 1024L) // 15 MB HTTP cache
        return OkHttpClient.Builder()
            .cache(cache)
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .header(
                        "User-Agent",
                        "ChronoAtlasAndroid/1.0 (https://github.com/chronoatlas; educational history explorer)"
                    )
                    .header("Accept", "application/json")
                    .build()
                chain.proceed(request)
            }
            .build()
    }

    fun createZhWikiService(okHttpClient: OkHttpClient): WikimediaApiService {
        val moshi = Moshi.Builder().build()
        return Retrofit.Builder()
            .baseUrl(ZH_WIKI_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(WikimediaApiService::class.java)
    }

    fun createEnWikiService(okHttpClient: OkHttpClient): WikimediaApiService {
        val moshi = Moshi.Builder().build()
        return Retrofit.Builder()
            .baseUrl(EN_WIKI_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(WikimediaApiService::class.java)
    }
}
