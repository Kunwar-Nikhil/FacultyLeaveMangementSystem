package com.facultyms.mobile.data.remote

import android.util.Log
import com.facultyms.mobile.BuildConfig
import com.facultyms.mobile.data.local.SessionManager
import okhttp3.CertificatePinner
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient {
    private const val TAG = "ApiClient"

    fun create(sessionManager: SessionManager): ApiService {
        val authInterceptor = AuthTokenInterceptor(sessionManager)
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }

        val certificatePinner = buildCertificatePinner(
            baseUrl = BuildConfig.BASE_URL,
            pinsCsv = BuildConfig.SSL_PINS,
        )

        if (!BuildConfig.DEBUG && BuildConfig.BASE_URL.startsWith("https://") && certificatePinner == null) {
            Log.w(TAG, "SSL pinning is not active. Configure BuildConfig.SSL_PINS before release.")
        }

        val clientBuilder = OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(loggingInterceptor)
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)

        certificatePinner?.let { clientBuilder.certificatePinner(it) }
        val client = clientBuilder.build()

        return Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(client)
            .build()
            .create(ApiService::class.java)
    }

    private fun buildCertificatePinner(baseUrl: String, pinsCsv: String): CertificatePinner? {
        val url = baseUrl.toHttpUrlOrNull() ?: return null
        if (url.scheme != "https") return null

        val pins = pinsCsv
            .split(",")
            .map { it.trim() }
            .filter { it.startsWith("sha256/") }

        if (pins.isEmpty()) return null

        val builder = CertificatePinner.Builder()
        pins.forEach { pin -> builder.add(url.host, pin) }
        return builder.build()
    }
}
