package ai.elimu.kukariri

import android.app.Application
import android.util.Log

class BaseApplication : Application() {
    override fun onCreate() {
        Log.i(javaClass.name, "onCreate")
        super.onCreate()
    }
}
