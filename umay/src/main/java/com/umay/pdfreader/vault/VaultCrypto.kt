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
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * v46 — KASA ŞİFRELEME BİÇİMİ (chunk bazlı AEAD).
 *
 * Neden tek `CipherInputStream` değil?
 *  • Tek GCM akışında etiket yalnız dosya SONUNDA doğrulanır; büyük videoda
 *    bozuk tek bayt tüm dosyayı okunamaz yapar ve hata geç fark edilir.
 *  • Chunk bazlı biçimde her 64 KB bloğun kendi nonce'u ve kendi GCM etiketi
 *    vardır. Bozuk blok hemen anlaşılır; bellek kullanımı sabit kalır.
 *
 * Biçim:
 *   "UMV3"                                  4 bayt
 *   tekrar: [nonce 12][uzunluk 4][şifre + 16 bayt etiket]
 *   uzunluk = şifreli blok + etiket boyu (büyük-endian)
 *
 * Anahtar PIN + tuzdan PBKDF2 ile türetilir (SecureVault.deriveKey).
 */
object VaultCrypto {

    const val CHUNK = 64 * 1024
    const val TAG_BITS = 128
    const val TAG_BYTES = TAG_BITS / 8
    const val NONCE_BYTES = 12
    private const val HEADER_BYTES = 4
    private const val LEN_BYTES = 4

    private val MAGIC = byteArrayOf('U'.code.toByte(), 'M'.code.toByte(),
        'V'.code.toByte(), '3'.code.toByte())
    private const val FINAL_BIT = 0x80000000.toInt()
    private val rnd = SecureRandom()

    fun isV3(header: ByteArray): Boolean =
        header.size >= HEADER_BYTES && header.copyOfRange(0, HEADER_BYTES).contentEquals(MAGIC)

    /** Girdiyi şifreler; yazılan düz metin bayt sayısını döndürür. */
    fun encrypt(input: InputStream, output: OutputStream, key: SecretKey): Long {
        output.write(MAGIC)
        var buf = ByteArray(CHUNK)
        var total = 0L
        var index = 0
        while (true) {
            var n = 0
            while (n < CHUNK) {
                val r = input.read(buf, n, CHUNK - n)
                if (r < 0) break
                n += r
            }
            // v46 — Son blok işareti: kısa blok = son. Dosya 64 KB'ın tam
            // katıysa ya da boşsa, sonuna boş bir "son" blok eklenir.
            val last = n < CHUNK
            val nonce = ByteArray(NONCE_BYTES).also { rnd.nextBytes(it) }
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(TAG_BITS, nonce))
            cipher.updateAAD(aad(index, last))
            val ct = cipher.doFinal(buf, 0, n)
            output.write(nonce)
            val len = ct.size or (if (last) FINAL_BIT else 0)
            output.write(byteArrayOf(
                (len ushr 24).toByte(), (len ushr 16).toByte(),
                (len ushr 8).toByte(), len.toByte()
            ))
            output.write(ct)
            total += n
            index++
            if (last) break
        }
        output.flush()
        return total
    }

    /**
     * V3 akışını çözer. Bozuk/eksik blokta `false` döner (yarım dosya yazılmaz
     * demek değildir; çağıran hedef dosyayı siler).
     */
    fun decrypt(input: InputStream, output: OutputStream, key: SecretKey): Boolean {
        val magic = ByteArray(HEADER_BYTES)
        if (!readFully(input, magic, 0, HEADER_BYTES)) return false
        if (!magic.contentEquals(MAGIC)) return false
        var sawFinal = false
        var index = 0

        while (true) {
            val nonce = ByteArray(NONCE_BYTES)
            val first = input.read()
            if (first < 0) break           // dosya sonu (temiz)
            nonce[0] = first.toByte()
            if (!readFully(input, nonce, 1, NONCE_BYTES - 1)) return false

            val lenBuf = ByteArray(LEN_BYTES)
            if (!readFully(input, lenBuf, 0, LEN_BYTES)) return false
            val rawLen = ((lenBuf[0].toInt() and 0xff) shl 24) or
                ((lenBuf[1].toInt() and 0xff) shl 16) or
                ((lenBuf[2].toInt() and 0xff) shl 8) or
                (lenBuf[3].toInt() and 0xff)
            // v46 — blok indeksi + son bayrağı AAD'de: sıra değiştirme,
            // blok kesme ve son bloğu atma saldırıları reddedilir.
            val last = (rawLen and FINAL_BIT) != 0
            val len = rawLen and FINAL_BIT.inv()
            if (len < TAG_BYTES || len > CHUNK + TAG_BYTES) return false

            val ct = ByteArray(len)
            if (!readFully(input, ct, 0, len)) return false

            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(TAG_BITS, nonce))
            cipher.updateAAD(aad(index, last))
            val pt = try {
                cipher.doFinal(ct)
            } catch (_: Throwable) {
                return false               // AEAD etiketi tutmadı
            }
            output.write(pt)
            index++
            if (last) {
                sawFinal = true
                // Son bloktan sonra veri kalmamalı.
                if (input.read() >= 0) return false
                break
            }
        }
        output.flush()
        // v46 — kesilmiş dosya: son blok hiç gelmediyse kabul etme.
        return sawFinal
    }

    /** AAD: 4 bayt blok indeksi (büyük-endian) + 1 bayt son bayrağı. */
    private fun aad(index: Int, last: Boolean): ByteArray = byteArrayOf(
        (index ushr 24).toByte(), (index ushr 16).toByte(),
        (index ushr 8).toByte(), index.toByte(),
        if (last) 1 else 0
    )

    private fun readFully(input: InputStream, buf: ByteArray, off: Int, len: Int): Boolean {
        var done = 0
        while (done < len) {
            val n = input.read(buf, off + done, len - done)
            if (n <= 0) return false
            done += n
        }
        return true
    }
}
