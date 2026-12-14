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

import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.util.zip.ZipInputStream

/**
 * v46 — YEDEK ZIP GÜVENLİĞİ (saf; JVM testinde çalışır).
 *
 * Kurallar:
 *  • Girdi adı `..`, mutlak yol veya sürücü harfi içeremez.
 *  • Hedef, kök klasörün canonical yolu ALTINDA olmalı (Zip-Slip).
 *  • Tek girdi ve toplam boyut tavanı vardır (Zip bomb).
 */
object BackupZip {

    const val MAX_ENTRY_BYTES = 200L * 1024 * 1024
    const val MAX_TOTAL_BYTES = 2L * 1024 * 1024 * 1024

    /** Güvenli hedef yol; kural dışıysa null. */
    fun safeTarget(root: File, name: String): File? {
        if (name.isBlank()) return null
        if (name.contains("..")) return null
        if (name.startsWith("/") || name.startsWith("\\")) return null
        if (name.length > 1 && name[1] == ':') return null
        val canonicalRoot = root.canonicalFile
        val target = File(canonicalRoot, name).canonicalFile
        return if (target.path.startsWith(canonicalRoot.path + File.separator)) target else null
    }

    /**
     * Zip'i kök klasöre çıkarır. `rootTargets` verilirse o adlar kök dışına
     * yazılabilir (profil, raf, yer imi, veritabanı gibi tek dosyalar).
     * @return tüm girdiler güvenliyse true.
     */
    fun extract(
        input: InputStream,
        root: File,
        rootTargets: Map<String, File> = emptyMap(),
        maxEntry: Long = MAX_ENTRY_BYTES,
        maxTotal: Long = MAX_TOTAL_BYTES
    ): Boolean {
        var total = 0L
        ZipInputStream(input).use { zis ->
            while (true) {
                val entry = zis.nextEntry ?: break
                if (!entry.isDirectory) {
                    val mapped = rootTargets[entry.name]
                    val target = mapped ?: safeTarget(root, entry.name)
                        ?: return false
                    if (entry.size > maxEntry) return false
                    target.parentFile?.mkdirs()
                    target.outputStream().use { out ->
                        val n = copyLimited(zis, out, maxEntry, maxTotal - total)
                        total += n
                        if (n < 0) return false
                    }
                }
                zis.closeEntry()
            }
        }
        return true
    }

    /** -1 dönerse tavan aşıldı. */
    private fun copyLimited(
        input: InputStream,
        out: OutputStream,
        maxEntry: Long,
        remainingTotal: Long
    ): Long {
        var total = 0L
        val buf = ByteArray(64 * 1024)
        while (true) {
            val n = input.read(buf)
            if (n < 0) break
            if (n == 0) continue
            total += n
            if (total > maxEntry || total > remainingTotal) return -1
            out.write(buf, 0, n)
        }
        return total
    }
}
