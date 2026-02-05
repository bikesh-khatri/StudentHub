package com.example.studenthub

import android.app.Application
import com.cloudinary.android.MediaManager

class MyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        val config = mapOf(
            "cloud_name" to "ddun2f4rq"
        )
        MediaManager.init(this, config)
    }
}