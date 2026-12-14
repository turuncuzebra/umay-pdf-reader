package com.umay.pdfreader

import com.umay.pdfreader.*
import com.umay.pdfreader.core.*
import com.umay.pdfreader.data.*

import com.umay.pdfreader.weather.*
import com.umay.pdfreader.prayer.*
import com.umay.pdfreader.vault.*
import com.umay.pdfreader.shelf.*
import com.umay.pdfreader.ai.*
import com.umay.pdfreader.tts.*

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.MediaRecorder
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import java.io.File

/**
 * v46 — MİKROFON ÖN PLAN SERVİSİ.
 *
 * Neden? Android 14+ (targetSdk 34+) arka planda mikrofon kullanımını
 * kısıtlar. Kayıt Activity içinde yapılınca ekran kapanınca kayıt kesiliyor
 * ve dosya silinebiliyordu.
 *
 * Bu servis:
 *  • `foregroundServiceType="microphone"` ile çalışır,
 *  • yalnızca RECORD_AUDIO izni verilmişken ve uygulama ön plandayken başlar,
 *  • bildirimde "Durdur" düğmesi taşır,
 *  • kaydı dosyaya yazar; ekran kapansa da sürer.
 *
 * Aynı süreçte çalıştığı için `stopNow()` senkron çalışır: Activity dosyayı
 * hemen okuyabilir.
 */
class MicRecordingService : Service() {

    companion object {
        const val ACTION_START = "com.umay.pdfreader.MIC_START"
        const val ACTION_STOP = "com.umay.pdfreader.MIC_STOP"
        const val EXTRA_PATH = "path"
        const val EXTRA_COURSE_ID = "courseId"
        private const val CHANNEL = "umay_mic_record"
        private const val NOTIF_ID = 4711

        @Volatile
        var instance: MicRecordingService? = null
            private set

        @Volatile
        var recording = false
            private set

        @Volatile
        var currentFile: File? = null
            private set

        @Volatile
        var startedAt = 0L
            private set

        @Volatile
        var courseId: String? = null
            private set

        /** Kaydı başlatır. Activity ön plandayken çağrılmalı. */
        fun start(ctx: Context, file: File, courseId: String? = null): Boolean {
            if (recording) return false
            return try {
                val i = Intent(ctx, MicRecordingService::class.java)
                    .setAction(ACTION_START)
                    .putExtra(EXTRA_PATH, file.absolutePath)
                    .putExtra(EXTRA_COURSE_ID, courseId)
                ContextCompat.startForegroundService(ctx, i)
                true
            } catch (t: Throwable) {
                BookStore.logError(ctx, "MicRecording.start", t)
                false
            }
        }

        /** Senkron durdurur; kaydedilen dosyayı döndürür (yoksa null). */
        fun stopNow(): File? {
            val svc = instance
            if (svc != null) {
                val f = currentFile
                svc.stopRecording(keep = true)
                return f
            }
            recording = false
            return currentFile
        }

        fun forget() {
            currentFile = null
            startedAt = 0L
        }
    }

    private var recorder: MediaRecorder? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        instance = this
        createChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                val path = intent.getStringExtra(EXTRA_PATH)
                if (path == null) {
                    stopSelf()
                    return START_NOT_STICKY
                }
                courseId = intent.getStringExtra(EXTRA_COURSE_ID)
                if (!startRecorder(File(path))) {
                    stopSelf()
                    return START_NOT_STICKY
                }
            }
            ACTION_STOP -> {
                // v46 — bildirimden durdurma: ders kimliği varsa kayıt doğrudan
                // dersin ses rafına eklenir (Activity kapalı olsa bile).
                val f = currentFile
                stopRecording(keep = true)
                if (f != null && f.exists() && f.length() > 1_500L) {
                    val cid = courseId
                    if (cid != null) {
                        try {
                            val dst = File(
                                CourseAudioStore.audioDir(this),
                                "rec_${System.currentTimeMillis()}.m4a"
                            )
                            if (!f.renameTo(dst)) {
                                f.copyTo(dst, overwrite = true)
                                f.delete()
                            }
                            CourseAudioStore.addExisting(
                                this, cid, dst,
                                "Ders kaydı · " + java.text.SimpleDateFormat(
                                    "dd.MM.yyyy HH:mm", java.util.Locale("tr", "TR")
                                ).format(java.util.Date())
                            )
                        } catch (t: Throwable) {
                            BookStore.logError(this, "MicRecording.saveToCourse", t)
                        }
                    }
                }
                stopSelf()
                return START_NOT_STICKY
            }
        }
        return START_STICKY
    }

    private fun startRecorder(file: File): Boolean {
        if (recording) return true
        return try {
            file.parentFile?.mkdirs()
            val r = if (Build.VERSION.SDK_INT >= 31) MediaRecorder(this)
            else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            r.setAudioSource(MediaRecorder.AudioSource.MIC)
            r.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            r.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            r.setAudioEncodingBitRate(96_000)
            r.setAudioSamplingRate(44_100)
            r.setOutputFile(file.absolutePath)
            r.prepare()
            r.start()
            recorder = r
            currentFile = file
            startedAt = System.currentTimeMillis()
            recording = true
            startForegroundNow()
            true
        } catch (t: Throwable) {
            BookStore.logError(this, "MicRecording.startRecorder", t)
            try { recorder?.release() } catch (_: Throwable) {}
            recorder = null
            recording = false
            currentFile = null
            false
        }
    }

    private fun startForegroundNow() {
        val open = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val stop = PendingIntent.getService(
            this, 1,
            Intent(this, MicRecordingService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notif: Notification = NotificationCompat.Builder(this, CHANNEL)
            .setSmallIcon(R.drawable.ic_app)
            .setContentTitle("Ses kaydı sürüyor")
            .setContentText("Ekran kapansa da kayıt devam eder")
            .setOngoing(true)
            .setContentIntent(open)
            .addAction(0, "Durdur", stop)
            .build()
        val type = if (Build.VERSION.SDK_INT >= 29)
            ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE else 0
        ServiceCompat.startForeground(this, NOTIF_ID, notif, type)
    }

    /** Kaydı bitirir. Dosya SİLİNMEZ; çağıran karar verir. */
    private fun stopRecording(keep: Boolean) {
        val r = recorder
        recorder = null
        try { r?.stop() } catch (_: Throwable) {}
        try { r?.release() } catch (_: Throwable) {}
        recording = false
        if (!keep) {
            try { currentFile?.delete() } catch (_: Throwable) {}
            currentFile = null
        }
        try {
            ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        } catch (_: Throwable) {}
    }

    override fun onDestroy() {
        if (recording) stopRecording(keep = true)
        instance = null
        super.onDestroy()
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT < 26) return
        val nm = getSystemService(NotificationManager::class.java) ?: return
        if (nm.getNotificationChannel(CHANNEL) != null) return
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL, "Ses kaydı", NotificationManager.IMPORTANCE_LOW)
        )
    }
}
