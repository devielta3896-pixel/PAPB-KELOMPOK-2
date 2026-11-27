package com.ormawasmart.app.data

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson

/** Penyimpanan token, data user, dan alamat server (SharedPreferences). */
object Session {
    const val DEFAULT_SERVER = "http://10.0.2.2:8000/" // alamat laptop dari emulator Android

    private lateinit var prefs: SharedPreferences
    private val gson = Gson()

    fun init(context: Context) {
        prefs = context.getSharedPreferences("ormawasmart", Context.MODE_PRIVATE)
    }

    var token: String?
        get() = prefs.getString("token", null)
        set(v) { prefs.edit().putString("token", v).apply() }

    var user: User?
        get() = prefs.getString("user", null)?.let { runCatching { gson.fromJson(it, User::class.java) }.getOrNull() }
        set(v) { prefs.edit().putString("user", v?.let { gson.toJson(it) }).apply() }

    var serverUrl: String
        get() = prefs.getString("server", DEFAULT_SERVER) ?: DEFAULT_SERVER
        set(v) { prefs.edit().putString("server", if (v.endsWith("/")) v else "$v/").apply() }

    val apiUrl: String get() = serverUrl + "api/"
    val isLoggedIn: Boolean get() = !token.isNullOrEmpty()

    fun clear() {
        prefs.edit().remove("token").remove("user").apply()
    }
}
