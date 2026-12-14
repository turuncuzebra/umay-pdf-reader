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

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec
import org.junit.Assert.assertArrayEquals
import org.junit.Test

/**
 * v47 — ESKİ KASA DOSYALARI (v24–v45) regresyon testi.
 *
 * Gerçek hata: 4 baytlık başlık ayrı akıştan okunup dosya baştan açılıyordu;
 * IV bozuk kuruluyor ve gövde 12 bayt kayıyordu → CBC'de
 * WRONG_FINAL_BLOCK_LENGTH. Bu test, eski biçimde yazılmış bir dosyanın
 * doğru çözüldüğünü doğrular.
 */
class VaultLegacyTest {

    private val key = SecretKeySpec(ByteArray(32) { (it + 1).toByte() }, "AES")

    /** V1: 16 bayt IV + AES-CBC/PKCS5. */
    private fun cbcBlob(plain: ByteArray): ByteArray {
        val iv = ByteArray(16) { (it * 3).toByte() }
        val c = Cipher.getInstance("AES/CBC/PKCS5Padding").apply {
            init(Cipher.ENCRYPT_MODE, key, IvParameterSpec(iv))
        }
        return iv + c.doFinal(plain)
    }

    @Test
    fun `v1 cbc dosyasi cozulur`() {
        val plain = ("PDF-1.7 merhaba kasa".toByteArray() + ByteArray(100) { it.toByte() })
        val blob = cbcBlob(plain)
        val out = ByteArrayOutputStream()
        VaultLegacy.decryptCbc(ByteArrayInputStream(blob), out, key)
        assertArrayEquals(plain, out.toByteArray())
    }

    @Test
    fun `v2 gcm dosyasi cozulur`() {
        val plain = "UMV2 icerik".toByteArray()
        val iv = ByteArray(12) { (it + 7).toByte() }
        val c = Cipher.getInstance("AES/GCM/NoPadding").apply {
            init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(128, iv))
        }
        val blob = "UMV2".toByteArray() + iv + c.doFinal(plain)
        val input = ByteArrayInputStream(blob)
        // V2 sihirini çağıran okur (uygulamada SecureVault yapar).
        input.read(ByteArray(4))
        val out = ByteArrayOutputStream()
        VaultLegacy.decryptGcm(input, out, key)
        assertArrayEquals(plain, out.toByteArray())
    }
}
