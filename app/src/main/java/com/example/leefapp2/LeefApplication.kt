package com.example.leefapp2

import android.app.Application
import com.example.leefapp2.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class LeefApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidLogger()
            androidContext(this@LeefApplication)
            modules(appModule)
        }
    }
} 