package me.bookk.android

import android.app.Application
import android.os.StrictMode
import me.bookk.di.initBusinessApp
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger

class BookkMeApp : Application() {
    override fun onCreate() {
        super.onCreate()
        StrictMode.setThreadPolicy(
            StrictMode.ThreadPolicy.Builder()
                .detectAll()
                .build(),
        )
        StrictMode.setVmPolicy(
            StrictMode.VmPolicy.Builder()
                .detectAll()
                .build(),
        )
        initBusinessApp(AndroidStateFactoryCreator(this)) {
            androidLogger()
            androidContext(this@BookkMeApp)
        }
    }
}
