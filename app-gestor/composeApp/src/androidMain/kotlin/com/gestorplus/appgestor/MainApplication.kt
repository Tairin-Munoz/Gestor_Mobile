package com.gestorplus.appgestor

import android.app.Application
import com.gestorplus.appgestor.data.local.getDatabaseBuilder
import com.gestorplus.appgestor.data.local.getRoomDatabase
import com.gestorplus.appgestor.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.koin.dsl.module

class MainApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@MainApplication)
            modules(appModule, module {
                // Configuración de Room específica para Android
                single { getRoomDatabase(getDatabaseBuilder(get())) }
                single { get<com.gestorplus.appgestor.data.local.AppDatabase>().configDao() }
                single { get<com.gestorplus.appgestor.data.local.AppDatabase>().eventDao() }
                single { get<com.gestorplus.appgestor.data.local.AppDatabase>().formDao() }
            })
        }
    }
}
