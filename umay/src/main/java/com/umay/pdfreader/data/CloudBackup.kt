package com.umay.pdfreader.data

import com.umay.pdfreader.*
import com.umay.pdfreader.core.*
import com.umay.pdfreader.data.*

import com.umay.pdfreader.weather.*
import com.umay.pdfreader.prayer.*
import com.umay.pdfreader.vault.*
import com.umay.pdfreader.shelf.*
import com.umay.pdfreader.ai.*
import com.umay.pdfreader.tts.*

import android.content.Context
import android.net.Uri
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/**
 * CloudBackup — Gömme (nested zipped) tümü (books.json, profile.json, shelves.json)
 * içeren bir zip dosyası üzerinden kütüphane yapısını dışarıdan içe aktarır.
 * Tamamınes gölgesinde uzunluk/boyut kontrolü uygulanmıştır.
 */
object CloudBackup {

    private const val TAG = "CloudBackup"

    /** Park/kazanına ZIP'i indirip buraya bırakın — geri yükleme için. */
    const val BACKUP_FILE_NAME = "umay_backup.zip"

    /** v46 — Zip bomb koruması. */
    private const val MAX_ENTRY_BYTES = 200L * 1024 * 1024
    private const val MAX_TOTAL_BYTES = 2L * 1024 * 1024 * 1024

    /** Geri yükleme sırasında kullanılan geçici dosya dizini. */
    private const val TEMP_DIR_NAME = "umay_backup_tmp"

    /**
     * Yedek oluşturur: books.json + books/ (pdf + kapaklar) + profile.json +
     * shelves.json → `cacheDir/umay_backup.zip`. Oluşturulan dosya döner.
     * (v5.0 — SettingsActivity çağırıyor.)
     */
    fun create(ctx: Context): File? {
        return try {
            // v46 — GEÇİCİ DOSYA: zip önce cache'te kurulur, sonra
            // `publish()` ile MediaStore'daki Documents/UmayPDF'e yazılır.
            // `getExternalFilesDir` kullanılmıyor: uygulama silinince orası da
            // silinir ve Android 11+ dosya yöneticisi oraya erişemez.
            val zipFile = File(ctx.cacheDir, BACKUP_FILE_NAME)
            if (zipFile.exists()) zipFile.delete()
            val zos = ZipOutputStream(BufferedOutputStream(FileOutputStream(zipFile)))
            try {
                // books.json (kitaplık indeksi)
                val index = File(BookStore.booksDir(ctx), "books.json")
                if (index.exists()) {
                    zos.putNextEntry(ZipEntry("books.json"))
                    index.inputStream().use { it.copyTo(zos) }
                    zos.closeEntry()
                }
                // books/ — tüm kitap dizinleri (source.pdf, kapaklar vb.)
                BookStore.booksDir(ctx).listFiles()?.forEach { dir ->
                    if (!dir.isDirectory) return@forEach
                    dir.listFiles()?.forEach { f ->
                        if (!f.isFile) return@forEach
                        // v47 — BOYUT: sayfa metni/kutu dosyaları yeniden
                        // üretilebilir (PDF'ten çıkarılır). Yedeğe yalnız
                        // kaynak dosya, kapak ve OCR metni girer.
                        val n = f.name
                        val keep = n.startsWith("source.") || n == "cover.jpg" ||
                            (n.startsWith("ocr_") && n.endsWith(".txt"))
                        if (!keep) return@forEach
                        zos.putNextEntry(ZipEntry("books/${dir.name}/${f.name}"))
                        f.inputStream().use { it.copyTo(zos) }
                        zos.closeEntry()
                    }
                }
                // profile.json (AppPrefs.KEY_PROFILE)
                val profileJson = AppPrefs.getString(ctx, AppPrefs.KEY_PROFILE)
                if (profileJson.isNotBlank()) {
                    zos.putNextEntry(ZipEntry("profile.json"))
                    zos.write(profileJson.toByteArray(Charsets.UTF_8))
                    zos.closeEntry()
                }
                // shelves.json (ShelfManager SharedPreferences)
                val shelvesRaw = ctx.getSharedPreferences("umay_shelves", 0)
                    .getString("shelves", null)
                if (!shelvesRaw.isNullOrBlank()) {
                    zos.putNextEntry(ZipEntry("shelves.json"))
                    zos.write(shelvesRaw.toByteArray(Charsets.UTF_8))
                    zos.closeEntry()
                }
                // v46 — YER İMLERİ (kasa ve AI anahtarları DIŞARIDA)
                // v47 — bookmarks.json HER ZAMAN yazılır (boş olsa da),
                // böylece geri yükleme yer imlerini temizler.
                val marks = ctx.getSharedPreferences("umay_bookmarks", 0).all
                val o = org.json.JSONObject()
                marks.forEach { (k, v) -> if (v is String) o.put(k, v) }
                zos.putNextEntry(ZipEntry("bookmarks.json"))
                zos.write(o.toString().toByteArray(Charsets.UTF_8))
                zos.closeEntry()
                // v46 — AKADEMİK TABLOLAR: library.db tek dosya olarak taşınır
                // (courses, documents, exams, homework, schedule, grades).
                // v46 — AÇIK SQLITE: WAL'ı diske boşalt; aksi hâlde -wal'deki
                // son kayıtlar zip'e girmez ve yedek eksik olur.
                try {
                    LibraryDb.get(ctx).writableDatabase.rawQuery(
                        "PRAGMA wal_checkpoint(TRUNCATE)", null
                    ).use { it.moveToFirst() }
                } catch (_: Throwable) {}
                val db = try { ctx.getDatabasePath("library.db") } catch (_: Throwable) { null }
                if (db != null && db.exists() && db.length() > 0) {
                    zos.putNextEntry(ZipEntry("library.db"))
                    db.inputStream().use { it.copyTo(zos) }
                    zos.closeEntry()
                }
            } finally {
                zos.close()
            }
            zipFile.takeIf { it.exists() && it.length() > 0 }
        } catch (t: Throwable) {
            BookStore.logError(ctx, "$TAG.create", t)
            null
        }
    }

    /**
     * v46 — YEDEĞİ KAMUYA AÇIK YERE YAZAR (API 29+).
     * MediaStore `Documents/UmayPDF` altına izinsiz yazar; kullanıcı dosya
     * yöneticisinden görür, başka cihaza kopyalar. API < 29 için null döner
     * ve çağıran cache dosyasını kullanır.
     */
    fun publish(ctx: Context, zip: File): Uri? {
        if (android.os.Build.VERSION.SDK_INT < 29 || !zip.exists()) return null
        return try {
            val resolver = ctx.contentResolver
            val values = android.content.ContentValues().apply {
                put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME, BACKUP_FILE_NAME)
                put(android.provider.MediaStore.MediaColumns.MIME_TYPE, "application/zip")
                put(
                    android.provider.MediaStore.MediaColumns.RELATIVE_PATH,
                    "Documents/UmayPDF"
                )
                put(android.provider.MediaStore.MediaColumns.IS_PENDING, 1)
            }
            val collection = android.provider.MediaStore.Files.getContentUri("external")
            val uri = resolver.insert(collection, values) ?: return null
            resolver.openOutputStream(uri)?.use { out ->
                zip.inputStream().use { it.copyTo(out) }
            } ?: return null
            values.clear()
            values.put(android.provider.MediaStore.MediaColumns.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            uri
        } catch (t: Throwable) {
            BookStore.logError(ctx, "$TAG.publish", t)
            null
        }
    }

    // ── v16 (YENİ GÖREV 8) — SAF JSON YEDEK AL / GERİ YÜKLE ───────────

    /**
     * JSON dışa aktarım (SAF CreateDocument → kullanıcı seçtiği yere yazar).
     * İçerik: kitaplık indeksi (books.json) + profil + raflar — tek `.json`.
     * PDF dosyalarının kendisi zip yedeğindedir (JSON taşınabilirlik/metadatadır).
     */
    fun exportJson(ctx: Context, out: java.io.OutputStream) {
        fun rawArray(s: String?): org.json.JSONArray =
            if (s.isNullOrBlank()) org.json.JSONArray()
            else try {
                org.json.JSONArray(s)
            } catch (_: Throwable) {
                try {
                    org.json.JSONArray().put(org.json.JSONObject(s))
                } catch (_: Throwable) {
                    org.json.JSONArray()
                }
            }

        val booksRaw = File(BookStore.booksDir(ctx), "books.json")
            .takeIf { it.exists() }?.readText()
        val shelvesRaw = ctx.getSharedPreferences("umay_shelves", 0)
            .getString("shelves", null)
        val profileRaw = AppPrefs.getString(ctx, AppPrefs.KEY_PROFILE)

        val root = org.json.JSONObject().apply {
            put("format", "umay-json-backup")
            put("version", 1)
            put("exportedAt", System.currentTimeMillis())
            put("books", rawArray(booksRaw))
            put("shelves", rawArray(shelvesRaw))
            put(
                "profile",
                if (profileRaw.isNullOrBlank()) org.json.JSONObject()
                else try {
                    org.json.JSONObject(profileRaw)
                } catch (_: Throwable) {
                    org.json.JSONObject()
                }
            )
        }
        out.write(root.toString(2).toByteArray(Charsets.UTF_8))
    }

    /** JSON yedeğini geri yükler (books.json + profil + raflar). */
    fun importJson(ctx: Context, input: java.io.InputStream): Boolean = try {
        val root = org.json.JSONObject(input.bufferedReader().use { it.readText() })
        root.optJSONArray("books")?.let { arr ->
            File(BookStore.booksDir(ctx), "books.json").apply { parentFile?.mkdirs() }
                .writeText(arr.toString())
        }
        root.optJSONArray("shelves")?.let { arr ->
            ctx.getSharedPreferences("umay_shelves", 0).edit()
                .putString("shelves", arr.toString()).apply()
        }
        root.optJSONObject("profile")?.let { p ->
            if (p.length() > 0) AppPrefs.putString(ctx, AppPrefs.KEY_PROFILE, p.toString())
        }
        true
    } catch (t: Throwable) {
        BookStore.logError(ctx, "$TAG.importJson", t)
        false
    }

    /** Sınırlı kopyalama: tek girdi ve toplam boyut tavanı. */
    private fun copyLimited(input: InputStream, out: java.io.OutputStream, declared: Long): Long {
        var total = 0L
        val buf = ByteArray(64 * 1024)
        while (true) {
            val n = input.read(buf)
            if (n < 0) break
            if (n == 0) continue
            total += n
            if (total > MAX_ENTRY_BYTES || total > MAX_TOTAL_BYTES) break
            out.write(buf, 0, n)
        }
        return total
    }

    /**
     * Zip'i park/kazanına indirirseniz, oradan geri yükleme yapabilirsiniz.
     * Örnek kullanım:
     *   val okundu = CloudBackup.restore(context, uri)
     *   if (okundu) { // kütüphane yeniden kuruldu }
     */
    fun restore(ctx: Context, uri: Uri): Boolean {
        val input: InputStream = try {
            ctx.contentResolver.openInputStream(uri) ?: return false
        } catch (t: Throwable) {
            BookStore.logError(ctx, "$TAG.restore(open)", t)
            return false
        }
        val zis = ZipInputStream(BufferedInputStream(input))
        var totalBytes = 0L
        return try {
            var entry: ZipEntry? = zis.nextEntry
            while (entry != null) {
                if (!entry.isDirectory) {
                    val name = entry.name
                    if (name.contains("..")) return false
                    val root = File(ctx.filesDir, "books").canonicalFile
                    val target: File? = when {
                        name == "books.json" || name.startsWith("books/") -> {
                            val rel = name.removePrefix("books/")
                            File(root, rel).canonicalFile
                        }
                        name == "profile.json" -> File(ctx.cacheDir, "bk_profile.json")
                        name == "shelves.json" -> File(ctx.cacheDir, "bk_shelves.json")
                        name == "bookmarks.json" -> File(ctx.cacheDir, "bk_bookmarks.json")
                        name == "library.db" -> File(ctx.cacheDir, "bk_library.db")
                        else -> null
                    }
                    // v46 — ZIP-SLIP: hedef, izin verilen kökün ALTINDA olmalı.
                    if (target != null) {
                        val inside = name == "profile.json" || name == "shelves.json" ||
                            name == "bookmarks.json" || name == "library.db" ||
                            target.path.startsWith(root.path + File.separator)
                        if (!inside) return false
                        val declared = entry.size
                        if (declared > MAX_ENTRY_BYTES ||
                            (declared > 0 && totalBytes + declared > MAX_TOTAL_BYTES)
                        ) {
                            return false
                        }
                        target.parentFile?.mkdirs()
                        target.outputStream().use { out ->
                            val copied = copyLimited(zis, out, declared)
                            totalBytes += copied
                            if (copied > MAX_ENTRY_BYTES) return false
                        }
                    }
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
            zis.close()
            // v46 — GERİ YÜKLEME UYGULA: dosyalar yazıldıktan sonra profil ve
            // raflar belleğe alınır; kitaplık önbelleği tazelenir.
            try {
                File(ctx.cacheDir, "bk_profile.json").takeIf { it.exists() }?.let { f ->
                    AppPrefs.putString(ctx, AppPrefs.KEY_PROFILE, f.readText())
                    f.delete()
                }
                File(ctx.cacheDir, "bk_shelves.json").takeIf { it.exists() }?.let { f ->
                    ctx.getSharedPreferences("umay_shelves", 0).edit()
                        .putString("shelves", f.readText()).apply()
                    f.delete()
                }
                File(ctx.cacheDir, "bk_bookmarks.json").takeIf { it.exists() }?.let { f ->
                    val o = org.json.JSONObject(f.readText())
                    val e = ctx.getSharedPreferences("umay_bookmarks", 0).edit()
                    o.keys().forEach { k -> e.putString(k, o.optString(k)) }
                    e.apply()
                    f.delete()
                }
                // library.db: uygulama kapalıyken dosya kopyalanır; açıkken
                // tablo içeriği Books + akademik kayıtlar olarak yeniden yazılır.
                File(ctx.cacheDir, "bk_library.db").takeIf { it.exists() }?.let { f ->
                    try {
                        val db = ctx.getDatabasePath("library.db")
                        BookStore.invalidateCache()
                        LibraryDb.get(ctx).close()
                        // v46 — AÇIK SQLITE: yan dosyalar silinmeden üzerine
                        // yazmak SQLiteDatabaseCorruptException üretiyordu.
                        listOf("", "-wal", "-shm", "-journal").forEach { suffix ->
                            try { File(db.path + suffix).delete() } catch (_: Throwable) {}
                        }
                        f.copyTo(db, overwrite = true)
                        f.delete()
                    } catch (t: Throwable) {
                        BookStore.logError(ctx, "$TAG.restore(db)", t)
                    }
                }
                BookStore.invalidateCache()
                try { LibraryDb.get(ctx).replaceAll(BookStore.loadBooks(ctx)) } catch (_: Throwable) {}
            } catch (t: Throwable) {
                BookStore.logError(ctx, "$TAG.restore(apply)", t)
            }
            true
        } catch (t: Throwable) {
            try {
                zis.close()
            } catch (_: Throwable) {
            }
            BookStore.logError(ctx, "$TAG.restore", t)
            false
        }
    }
}
