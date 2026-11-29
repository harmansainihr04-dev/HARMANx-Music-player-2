package com.example

import android.app.Activity
import android.app.ActivityManager
import android.app.AlarmManager
import android.app.Application
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.os.Process
import android.os.SystemClock
import android.util.Log
import androidx.core.content.ContextCompat
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.example.audio.AudioPlayerEngine
import com.example.audio.HarmanxMediaBrowserService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit
import kotlin.system.exitProcess

class HarmanxApplication : Application(), ImageLoaderFactory {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _isAppInForeground = MutableStateFlow(false)
    private var startedActivityCount = 0

    private var idleKillJob: Job? = null
    @Volatile
    private var idleStartElapsedMs: Long = 0L

    private val idleKillReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == ACTION_IDLE_BACKGROUND_KILL) {
                checkAndKillIfIdle()
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        registerAppLifecycleObserver()
        registerIdleKillReceiver()
        startIdleBackgroundMonitor()
    }

    private fun registerAppLifecycleObserver() {
        registerActivityLifecycleCallbacks(object : ActivityLifecycleCallbacks {
            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
            override fun onActivityStarted(activity: Activity) {
                startedActivityCount++
                _isAppInForeground.value = startedActivityCount > 0
            }

            override fun onActivityResumed(activity: Activity) {}
            override fun onActivityPaused(activity: Activity) {}
            override fun onActivityStopped(activity: Activity) {
                startedActivityCount = (startedActivityCount - 1).coerceAtLeast(0)
                _isAppInForeground.value = startedActivityCount > 0
            }

            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
            override fun onActivityDestroyed(activity: Activity) {}
        })
    }

    private fun registerIdleKillReceiver() {
        try {
            ContextCompat.registerReceiver(
                this,
                idleKillReceiver,
                IntentFilter(ACTION_IDLE_BACKGROUND_KILL),
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
        } catch (e: Exception) {
            Log.d(TAG, "Idle receiver register error: ${e.message}")
        }
    }

    private fun startIdleBackgroundMonitor() {
        appScope.launch {
            val engine = AudioPlayerEngine.getInstance(applicationContext)
            combine(
                _isAppInForeground,
                engine.isPlaying,
                engine.isBuffering
            ) { inForeground, isPlaying, isBuffering ->
                !inForeground && !isPlaying && !isBuffering
            }
                .distinctUntilChanged()
                .collect { shouldCountIdle ->
                    if (shouldCountIdle) {
                        scheduleIdleKill()
                    } else {
                        cancelIdleKill()
                    }
                }
        }
    }

    private fun scheduleIdleKill() {
        if (idleKillJob?.isActive == true) return
        val startMs = SystemClock.elapsedRealtime()
        idleStartElapsedMs = startMs
        scheduleIdleAlarm(startMs + IDLE_KILL_TIMEOUT_MS)

        idleKillJob = appScope.launch {
            while (true) {
                delay(60_000L)
                val started = idleStartElapsedMs
                if (started > 0L && SystemClock.elapsedRealtime() - started >= IDLE_KILL_TIMEOUT_MS) {
                    checkAndKillIfIdle()
                    break
                }
            }
        }
    }

    private fun cancelIdleKill() {
        idleStartElapsedMs = 0L
        idleKillJob?.cancel()
        idleKillJob = null
        cancelIdleAlarm()
    }

    private fun idleKillPendingIntent(): PendingIntent {
        val intent = Intent(ACTION_IDLE_BACKGROUND_KILL).setPackage(packageName)
        return PendingIntent.getBroadcast(
            this,
            IDLE_ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun scheduleIdleAlarm(triggerAtElapsedMs: Long) {
        try {
            val alarmManager = getSystemService(AlarmManager::class.java) ?: return
            alarmManager.set(AlarmManager.ELAPSED_REALTIME, triggerAtElapsedMs, idleKillPendingIntent())
        } catch (e: Exception) {
            Log.d(TAG, "Unable to schedule idle alarm: ${e.message}")
        }
    }

    private fun cancelIdleAlarm() {
        try {
            val alarmManager = getSystemService(AlarmManager::class.java) ?: return
            alarmManager.cancel(idleKillPendingIntent())
        } catch (_: Exception) {}
    }

    private fun checkAndKillIfIdle() {
        val engine = AudioPlayerEngine.getInstance(applicationContext)
        if (_isAppInForeground.value || engine.isPlaying.value || engine.isBuffering.value) {
            cancelIdleKill()
            return
        }
        val started = idleStartElapsedMs
        if (started <= 0L || SystemClock.elapsedRealtime() - started < IDLE_KILL_TIMEOUT_MS) {
            return
        }

        Log.i(TAG, "App idle in background for 2 hours with no playback; terminating process cleanly.")
        cancelIdleKill()

        try {
            engine.release()
        } catch (_: Exception) {}
        try {
            engine.getNotificationManager().release()
        } catch (_: Exception) {}
        try {
            stopService(Intent(applicationContext, HarmanxMediaBrowserService::class.java))
        } catch (_: Exception) {}
        try {
            val activityManager = getSystemService(ActivityManager::class.java)
            activityManager?.appTasks?.forEach { task ->
                try {
                    task.finishAndRemoveTask()
                } catch (_: Exception) {}
            }
        } catch (_: Exception) {}

        Process.killProcess(Process.myPid())
        exitProcess(0)
    }

    override fun newImageLoader(): ImageLoader {
        val imageHttpClient = OkHttpClient.Builder()
            .connectTimeout(6, TimeUnit.SECONDS)
            .readTimeout(8, TimeUnit.SECONDS)
            .build()

        return ImageLoader.Builder(this)
            .okHttpClient(imageHttpClient)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.15)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("image_cache"))
                    .maxSizeBytes(25L * 1024L * 1024L) // 25 MB cap
                    .build()
            }
            .respectCacheHeaders(false)
            .crossfade(false)
            .build()
    }

    companion object {
        private const val TAG = "HarmanxApplication"
        private const val ACTION_IDLE_BACKGROUND_KILL = "com.example.action.IDLE_BACKGROUND_KILL"
        private const val IDLE_ALARM_REQUEST_CODE = 4202
        private const val IDLE_KILL_TIMEOUT_MS = 2L * 60L * 60L * 1000L // 2 hours
    }
}
