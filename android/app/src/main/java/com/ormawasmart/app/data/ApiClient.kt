package com.ormawasmart.app.data

import android.content.Intent
import android.os.Handler
import android.os.Looper
import com.google.gson.Gson
import com.ormawasmart.app.App
import com.ormawasmart.app.ui.auth.LoginActivity
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.util.concurrent.CancellationException
import java.util.concurrent.TimeUnit

object ApiClient {
    private var cachedUrl: String? = null
    private var cachedService: ApiService? = null

    /** Membangun ulang Retrofit hanya jika alamat server berubah. */
    @get:Synchronized
    val service: ApiService
        get() {
            val url = Session.apiUrl
            if (cachedService == null || cachedUrl != url) {
                val client = OkHttpClient.Builder()
                    .connectTimeout(15, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .writeTimeout(60, TimeUnit.SECONDS)
                    .addInterceptor(authInterceptor)
                    .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
                    .build()
                cachedService = Retrofit.Builder()
                    .baseUrl(url)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
                    .create(ApiService::class.java)
                cachedUrl = url
            }
            return cachedService!!
        }

    private val authInterceptor = Interceptor { chain ->
        val builder = chain.request().newBuilder().header("Accept", "application/json")
        Session.token?.let { builder.header("Authorization", "Bearer $it") }
        val response = chain.proceed(builder.build())

        // Token kedaluwarsa/dicabut -> paksa kembali ke halaman login
        val isLoginCall = chain.request().url.encodedPath.endsWith("/login")
        if (response.code == 401 && !isLoginCall && Session.isLoggedIn) {
            Session.clear()
            Handler(Looper.getMainLooper()).post {
                val app = App.instance
                app.startActivity(
                    Intent(app, LoginActivity::class.java)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                        .putExtra("expired", true)
                )
            }
        }
        response
    }
}

/** Hasil pemanggilan API yang seragam: sukses atau error (termasuk gagal jaringan). */
sealed class Resource<out T> {
    data class Success<T>(val data: T?, val message: String?, val peringatan: String?, val meta: Meta?) : Resource<T>()
    data class Error(
        val message: String,
        val network: Boolean = false,
        val fieldErrors: Map<String, String> = emptyMap()
    ) : Resource<Nothing>()
}

suspend fun <T> apiCall(block: suspend () -> Response<ApiResponse<T>>): Resource<T> {
    return try {
        val r = block()
        if (r.isSuccessful) {
            val b = r.body()
            Resource.Success(b?.data, b?.message, b?.peringatan, b?.meta)
        } else {
            val raw = runCatching { r.errorBody()?.string() }.getOrNull()
            val err = runCatching { Gson().fromJson(raw, ErrorBody::class.java) }.getOrNull()
            val fields = err?.errors?.mapValues { it.value.firstOrNull() ?: "" } ?: emptyMap()
            val msg = fields.values.firstOrNull { it.isNotBlank() } ?: err?.message ?: "Terjadi kesalahan (kode ${r.code()})"
            Resource.Error(msg, false, fields)
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: IOException) {
        Resource.Error("Tidak dapat terhubung ke server. Periksa koneksi internet/Wi-Fi dan alamat server.", true)
    } catch (e: Exception) {
        Resource.Error(e.message ?: "Terjadi kesalahan tidak terduga")
    }
}
