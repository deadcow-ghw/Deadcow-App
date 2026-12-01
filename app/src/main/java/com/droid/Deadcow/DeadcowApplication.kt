package com.droid.Deadcow

import android.app.Application
import android.content.Context
import com.droid.Deadcow.plugin.PluginManager
import com.droid.Deadcow.plugin.PluginDownloadPolicy

class DeadcowApplication : Application() {

    companion object {
        lateinit var instance: DeadcowApplication
            private set
    }

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(AppLocale.wrap(base))
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
        DeadcowDiscordLogger.init(this)
        DeadcowBackupManager.autoRestoreIfEmpty(this)
        PluginDownloadPolicy.initialize(this)
        val previousHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            val log = buildString {
                append("Thread: ")
                append(thread.name)
                append('\n')
                append("Time: ")
                append(java.time.Instant.now().toString())
                append('\n')
                append(android.util.Log.getStackTraceString(throwable))
            }
            runCatching { java.io.File(filesDir, "crash_stack.txt").writeText(log) }
            runCatching { DeadcowDiscordLogger.logAppCrash(this, thread, throwable) }
            if (PluginManager.hasRunningPlugins()) {
                PluginManager.activateSafeModeFromCrash(this, log)
            }
            previousHandler?.uncaughtException(thread, throwable)
        }
        try {
            PluginManager.initialize(this)
        } catch (t: Throwable) {
            android.util.Log.e("DeadcowApplication", "Plugin init failed", t)
            runCatching { DeadcowDiscordLogger.logPluginEvent(this, "Initialisation", "Échec d'initialisation", t.message) }
        }
        runCatching { DeadcowDiscordLogger.logAppStartup(this) }
    }
}

