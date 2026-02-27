package com.magicbump

import android.app.Application
import android.content.Intent
import android.os.Build
import com.magicbump.core.ForegroundProximityService

class MagicBumpApp : Application() {
    override fun onCreate() {
        super.onCreate()
        val serviceIntent = Intent(this, ForegroundProximityService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent)
        } else {
            startService(serviceIntent)
        }
    }
}
