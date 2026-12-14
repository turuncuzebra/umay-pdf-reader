package com.umay.pdfreader.core

import com.umay.pdfreader.*
import com.umay.pdfreader.core.*
import com.umay.pdfreader.data.*
import com.umay.pdfreader.weather.*
import com.umay.pdfreader.prayer.*
import com.umay.pdfreader.vault.*
import com.umay.pdfreader.shelf.*
import com.umay.pdfreader.ai.*
import com.umay.pdfreader.tts.*

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.widget.Toast
import androidx.core.content.FileProvider
import java.io.File
import java.io.IOException

/**
 * v5.7 — TEK DOKUNUŞLA APK KURULUMU.
 *
 * Eski davranış yalnız `Download/UmayPDF_Guncel.apk` adını arıyordu; dosya
 * farklı adla indirildiğinde "bulunamadı" diyordu (kullanıcı raporu).
 * Artık:
 *  1. Önbelleğe alınmış güncelleme (cacheDir/update içindeki apk dosyaları)
 *  2. `Download` klasöründeki **en yeni** APK (adında "umay" geçenler öncelikli)
 *  3. Hiçbiri yoksa: İndirilenler klasörünü açar (kullanıcı dosyayı görsün)
 * Dosya önce önbelleğe birebir kopyalanır (FUSE yolundan doğrudan kurulum
 * "paket ayrıştırılamadı" hatası veriyordu), sonra sistem kurucusu açılır.
 * REQUEST_INSTALL_PACKAGES izni manifestte tanımlıdır.
 *
 * v5.8 — "APK SEÇ VE KUR": kullanıcı indirdiği dosyayı kendisi seçebilir
 * (WhatsApp/Telegram ile gelen APK'lar Download dışında olabiliyor).
 */
object Updater {

    private fun downloadsDir(): File =
        Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)

    /** Kurulacak APK dosyasını seçer (yoksa null). */
    fun findApk(ctx: Context): File? {
        val candidates = mutableListOf<File>()

        // 1) Önbellekteki hazır güncelleme
        File(ctx.cacheDir, "update").listFiles()
            ?.filter { it.isFile && it.name.endsWith(".apk", true) && it.length() > 0 }
            ?.let { candidates.addAll(it) }

        // 2) Download klasörü — önce adında "umay" geçenler, sonra tüm APK'lar
        val download = downloadsDir()
        val apks = download.listFiles()
            ?.filter { it.isFile && it.name.endsWith(".apk", true) && it.length() > 0 }
            .orEmpty()
        val named = apks.filter { it.name.contains("umay", ignoreCase = true) }
        candidates.addAll(if (named.isNotEmpty()) named else apks)

        return candidates.filter { it.exists() && it.length() > 0 }
            .maxByOrNull { it.lastModified() }
    }

    /** Seçilen APK'yı kurulum ekranında açar. Başarılıysa true. */
    fun installLatest(ctx: Context): Boolean {
        val target = findApk(ctx)
        if (target == null) {
            showNoApkDialog(ctx)
            return false
        }
        return installFile(ctx, target)
    }

    /** Bilinen bir dosyayı kurar (kopyalama + kurulum ekranı). */
    fun installFile(ctx: Context, target: File): Boolean {
        return try {
            val cacheDir = File(ctx.cacheDir, "update").apply { mkdirs() }
            val cached = File(cacheDir, "umay-update.apk")
            if (cached.exists()) cached.delete()
            target.inputStream().use { input ->
                cached.outputStream().use { output -> input.copyTo(output) }
            }
            if (!cached.exists() || cached.length() != target.length()) {
                throw IOException("APK kopyalanamadı (${cached.length()} / ${target.length()} bayt)")
            }
            // v46 — GÜVENLİK: paket adı + imza kurulu uygulamayla aynı olmalı.
            signatureError(ctx, cached)?.let { err ->
                try { cached.delete() } catch (_: Throwable) {}
                Toast.makeText(ctx, err, Toast.LENGTH_LONG).show()
                return false
            }
            launchInstaller(ctx, cached)
            Toast.makeText(
                ctx,
                ctx.getString(R.string.ay_apk_kuruluyor, target.name),
                Toast.LENGTH_SHORT
            ).show()
            true
        } catch (t: Throwable) {
            BookStore.logError(ctx, "Updater.installFile", t)
            Toast.makeText(
                ctx,
                ctx.getString(R.string.apk_install_failed, t.message ?: "?"),
                Toast.LENGTH_LONG
            ).show()
            false
        }
    }

    /**
     * Dosya seçiciden dönen APK'yı kurar. SAF `content://` adresi doğrudan
     * kuruluma verilemediği için önce önbelleğe kopyalanır.
     */
    fun installFromUri(ctx: Context, uri: Uri?): Boolean {
        if (uri == null) return false
        return try {
            val cacheDir = File(ctx.cacheDir, "update").apply { mkdirs() }
            val cached = File(cacheDir, "umay-picked.apk")
            ctx.contentResolver.openInputStream(uri).use { input ->
                if (input == null) throw IOException("Dosya açılamadı")
                cached.outputStream().use { output -> input.copyTo(output) }
            }
            if (!cached.exists() || cached.length() == 0L) {
                throw IOException("Boş dosya")
            }
            signatureError(ctx, cached)?.let { err ->
                try { cached.delete() } catch (_: Throwable) {}
                Toast.makeText(ctx, err, Toast.LENGTH_LONG).show()
                return false
            }
            launchInstaller(ctx, cached)
            true
        } catch (t: Throwable) {
            BookStore.logError(ctx, "Updater.installFromUri", t)
            Toast.makeText(
                ctx,
                ctx.getString(R.string.apk_install_failed, t.message ?: "?"),
                Toast.LENGTH_LONG
            ).show()
            false
        }
    }

    /** Dosya seçici açar (APK). */
    fun pickApk(activity: Activity, requestCode: Int) {
        try {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "*/*"
                putExtra(
                    Intent.EXTRA_MIME_TYPES,
                    arrayOf("application/vnd.android.package-archive")
                )
            }
            activity.startActivityForResult(intent, requestCode)
        } catch (t: Throwable) {
            BookStore.logError(activity, "Updater.pickApk", t)
            Toast.makeText(activity, R.string.apk_pick_failed, Toast.LENGTH_LONG).show()
        }
    }

    /**
     * v46 — APK DOĞRULAMA.
     *  • Paket adı kurulu uygulamayla aynı mı?
     *  • İmza sertifikası SHA-256 özeti kurulu imzayla eşleşiyor mu?
     * Hata varsa kurulum açılmaz; kullanıcıya net mesaj döner.
     */
    private fun signatureError(ctx: Context, apk: File): String? {
        return try {
            val pm = ctx.packageManager
            val flagCert = android.content.pm.PackageManager.GET_SIGNING_CERTIFICATES
            val archive = if (android.os.Build.VERSION.SDK_INT >= 33) {
                pm.getPackageArchiveInfo(
                    apk.absolutePath,
                    android.content.pm.PackageManager.PackageInfoFlags.of(flagCert.toLong())
                )
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageArchiveInfo(apk.absolutePath, flagCert)
            } ?: return "APK okunamadı (bozuk dosya)"

            if (archive.packageName != ctx.packageName) {
                return "Bu APK başka bir uygulamaya ait (${archive.packageName})"
            }
            val newSigs = archive.signingInfo?.apkContentsSigners
                ?: return "APK imzası okunamadı"
            val installed = if (android.os.Build.VERSION.SDK_INT >= 33) {
                pm.getPackageInfo(
                    ctx.packageName,
                    android.content.pm.PackageManager.PackageInfoFlags.of(flagCert.toLong())
                )
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(ctx.packageName, flagCert)
            }
            val oldSigs = installed.signingInfo?.apkContentsSigners
                ?: return "Kurulu imza okunamadı"

            fun sha(sig: android.content.pm.Signature): String =
                java.security.MessageDigest.getInstance("SHA-256")
                    .digest(sig.toByteArray())
                    .joinToString("") { "%02x".format(it) }

            val a = newSigs.map { sha(it) }.toSet()
            val b = oldSigs.map { sha(it) }.toSet()
            if (a.intersect(b).isEmpty()) {
                "İmza uyuşmuyor — bu güncelleme güvenli değil, kurulmadı"
            } else null
        } catch (t: Throwable) {
            BookStore.logError(ctx, "Updater.signature", t)
            "APK doğrulanamadı: ${t.message ?: "?"}"
        }
    }

    private fun launchInstaller(ctx: Context, apk: File) {
        val uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", apk)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(
                Intent.FLAG_GRANT_READ_URI_PERMISSION or
                    Intent.FLAG_ACTIVITY_NEW_TASK
            )
        }
        ctx.startActivity(intent)
    }

    /** Güncelleme dosyası yoksa: yolu göster + dosya seçiciyi öner. */
    private fun showNoApkDialog(ctx: Context) {
        val msg = ctx.getString(R.string.ay_guncelleme_yok)
        try {
            android.app.AlertDialog.Builder(ctx)
                .setTitle(R.string.ay_apk_kur)
                .setMessage(msg)
                .setPositiveButton(R.string.apk_open_downloads) { _, _ ->
                    try {
                        ctx.startActivity(
                            Intent(android.app.DownloadManager.ACTION_VIEW_DOWNLOADS)
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        )
                    } catch (t: Throwable) {
                        Toast.makeText(ctx, R.string.apk_pick_failed, Toast.LENGTH_LONG).show()
                    }
                }
                .setNegativeButton(R.string.kapat, null)
                .show()
        } catch (_: Throwable) {
            Toast.makeText(ctx, msg, Toast.LENGTH_LONG).show()
        }
    }
}
