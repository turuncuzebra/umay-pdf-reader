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

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.security.SecureRandom
import javax.crypto.spec.SecretKeySpec

class VaultCryptoTest {

    private val key = SecretKeySpec(ByteArray(32) { it.toByte() }, "AES")

    private fun roundTrip(data: ByteArray): ByteArray {
        val enc = ByteArrayOutputStream()
        VaultCrypto.encrypt(ByteArrayInputStream(data), enc, key)
        val out = ByteArrayOutputStream()
        assertTrue(VaultCrypto.decrypt(ByteArrayInputStream(enc.toByteArray()), out, key))
        return out.toByteArray()
    }

    @Test
    fun kucuk_veri_gidis_donus() {
        val data = "UMAY kasa testi".toByteArray()
        assertTrue(roundTrip(data).contentEquals(data))
    }

    @Test
    fun tam_blok_gidis_donus() {
        val data = ByteArray(VaultCrypto.CHUNK) { (it % 251).toByte() }
        assertTrue(roundTrip(data).contentEquals(data))
    }

    @Test
    fun cok_bloklu_veri_gidis_donus() {
        val data = ByteArray(VaultCrypto.CHUNK * 3 + 777).also { SecureRandom().nextBytes(it) }
        assertTrue(roundTrip(data).contentEquals(data))
    }

    @Test
    fun bos_dosya_gidis_donus() {
        assertTrue(roundTrip(ByteArray(0)).isEmpty())
    }

    @Test
    fun baslik_umv3() {
        val enc = ByteArrayOutputStream()
        VaultCrypto.encrypt(ByteArrayInputStream(ByteArray(10)), enc, key)
        val bytes = enc.toByteArray()
        assertTrue(bytes.size > 4)
        assertEquals("UMV3", String(bytes.copyOfRange(0, 4), Charsets.US_ASCII))
    }

    @Test
    fun her_blok_kendi_etiketini_tasir() {
        val data = ByteArray(VaultCrypto.CHUNK * 2)
        val enc = ByteArrayOutputStream()
        VaultCrypto.encrypt(ByteArrayInputStream(data), enc, key)
        val bytes = enc.toByteArray()
        // başlık + 2 tam blok + 1 boş "son" blok
        val full = 12 + 4 + VaultCrypto.CHUNK + 16
        val emptyFinal = 12 + 4 + 16
        assertEquals(4 + 2 * full + emptyFinal, bytes.size)
    }

    @Test
    fun blok_sirasi_degistirilirse_reddedilir() {
        val data = ByteArray(VaultCrypto.CHUNK * 2) { it.toByte() }
        val enc = ByteArrayOutputStream()
        VaultCrypto.encrypt(ByteArrayInputStream(data), enc, key)
        val bytes = enc.toByteArray()
        val full = 12 + 4 + VaultCrypto.CHUNK + 16
        val a = bytes.copyOfRange(4, 4 + full)
        val b = bytes.copyOfRange(4 + full, 4 + 2 * full)
        b.copyInto(bytes, 4)
        a.copyInto(bytes, 4 + full)
        val out = ByteArrayOutputStream()
        assertFalse(VaultCrypto.decrypt(ByteArrayInputStream(bytes), out, key))
    }

    @Test
    fun son_blok_kesilirse_reddedilir() {
        val data = ByteArray(VaultCrypto.CHUNK * 2) { 5 }
        val enc = ByteArrayOutputStream()
        VaultCrypto.encrypt(ByteArrayInputStream(data), enc, key)
        val bytes = enc.toByteArray()
        val truncated = bytes.copyOfRange(0, bytes.size - 32)
        val out = ByteArrayOutputStream()
        assertFalse(VaultCrypto.decrypt(ByteArrayInputStream(truncated), out, key))
    }

    @Test
    fun bozulan_bayt_reddedilir() {
        val data = ByteArray(VaultCrypto.CHUNK * 2) { 7 }
        val enc = ByteArrayOutputStream()
        VaultCrypto.encrypt(ByteArrayInputStream(data), enc, key)
        val bytes = enc.toByteArray()
        bytes[bytes.size / 2] = (bytes[bytes.size / 2] + 1).toByte()
        val out = ByteArrayOutputStream()
        assertFalse(VaultCrypto.decrypt(ByteArrayInputStream(bytes), out, key))
    }

    @Test
    fun yanlis_anahtar_reddedilir() {
        val enc = ByteArrayOutputStream()
        VaultCrypto.encrypt(ByteArrayInputStream(ByteArray(500) { 3 }), enc, key)
        val wrong = SecretKeySpec(ByteArray(32) { 9 }, "AES")
        val out = ByteArrayOutputStream()
        assertFalse(VaultCrypto.decrypt(ByteArrayInputStream(enc.toByteArray()), out, wrong))
    }

    @Test
    fun yabanci_baslik_reddedilir() {
        val out = ByteArrayOutputStream()
        assertFalse(
            VaultCrypto.decrypt(
                ByteArrayInputStream("ABCD0000".toByteArray()), out, key
            )
        )
    }
}
