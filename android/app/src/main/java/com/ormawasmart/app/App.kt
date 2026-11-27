package com.ormawasmart.app

import android.app.Application
import com.ormawasmart.app.data.Session

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        instance = this
        Session.init(this)
    }

    companion object {
        lateinit var instance: App
            private set
    }
}
