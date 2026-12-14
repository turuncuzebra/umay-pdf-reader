package com.umay.pdfreader.vault

import com.umay.pdfreader.core.*
import com.umay.pdfreader.data.*

import com.umay.pdfreader.weather.*
import com.umay.pdfreader.prayer.*
import com.umay.pdfreader.shelf.*
import com.umay.pdfreader.ai.*
import com.umay.pdfreader.tts.*
import com.umay.pdfreader.*
import java.io.InputStream
import java.io.OutputStream
import javax.crypto.Cipher
import javax.crypto.CipherInputStream
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.IvParameterSpec

/**
 * v47 — ESKİ KASA BİÇİMLERİ (v24–v45).
 *
 * Neden ayrı dosya: eski çözücü, 4 baytlık başlığı AYRI bir akıştan okuyup
 * sonra dosyayı BAŞTAN açıyordu. Bu yüzden IV yanlış kuruluyor (ilk 4 bayt
 * iki kez) ve şifreli gövde 12. bayttan başlıyordu. Sonuç: blok boyu 16'nın
 * katı olmadığı için `IllegalBlockSizeException: WRONG_FINAL_BLOCK_LENGTH`
 * → "dosya veya PIN hatası". Burada akış tek kez, doğru sırayla okunur.
 *
 * Biçimler:
 *  - V2: "UMV2" + 12 bayt IV + AES-GCM akışı
 *  - V1: 16 bayt IV + AES-CBC/PKCS5 akışı (başlık yok)
 */
object VaultLegacy {

    private val MAGIC_V2 = byteArrayOf('U'.code.toByte(), 'M'.code.toByte(),
        'V'.code.toByte(), '2'.code.toByte())

    fun isV2(input: InputStream): Boolean {
        val head = ByteArray(4)
        var done = 0
        while (done < 4) {
            val n = input.read(head, done, 4 - done)
            if (n <= 0) return false
            done += n
        }
        if (!head.contentEquals(MAGIC_V2)) {
            // V1: bu 4 bayt IV'nin ilk parçası; geri kalanı çağıran okur.
            throw NotV2(head)
        }
        return true
    }

    /** V1 CBC çözme: IV 16 bayt, ardından şifreli gövde. */
    fun decryptCbc(input: InputStream, out: OutputStream, key: SecretKey) {
        val iv = ByteArray(16)
        readFully(input, iv)
        val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding").apply {
            init(Cipher.DECRYPT_MODE, key, IvParameterSpec(iv))
        }
        stream(input, out, cipher)
    }

    /** V2 GCM çözme: 4 bayt sihir okunmuş olarak gelir, sonra 12 bayt IV. */
    fun decryptGcm(input: InputStream, out: OutputStream, key: SecretKey) {
        val iv = ByteArray(12)
        readFully(input, iv)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding").apply {
            init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, iv))
        }
        stream(input, out, cipher)
    }

    private fun stream(input: InputStream, out: OutputStream, cipher: Cipher) {
        CipherInputStream(java.io.BufferedInputStream(input, 64 * 1024), cipher).use { cin ->
            java.io.BufferedOutputStream(out, 64 * 1024).use { bos ->
                cin.copyTo(bos, 64 * 1024)
            }
        }
    }

    private fun readFully(input: InputStream, buf: ByteArray) {
        var done = 0
        while (done < buf.size) {
            val n = input.read(buf, done, buf.size - done)
            if (n <= 0) throw java.io.EOFException("kasa başlığı eksik")
            done += n
        }
    }

    /** V1 dosyası: ilk 4 bayt IV'ye ait, çağıran yeniden okumalı. */
    class NotV2(val first4: ByteArray) : Exception()
}
