package com.example.alexeduapp

import android.app.Application
import com.example.alexeduapp.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class TimesTablesApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@TimesTablesApplication)
            modules(appModule)
        }
    }
}
