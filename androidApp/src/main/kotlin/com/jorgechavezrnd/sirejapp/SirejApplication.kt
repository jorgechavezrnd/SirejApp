package com.jorgechavezrnd.sirejapp

import android.app.Application
import com.jorgechavezrnd.sirejapp.di.initKoin
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger

class SirejApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin {
            androidLogger()
            androidContext(this@SirejApplication)
        }
    }
}
