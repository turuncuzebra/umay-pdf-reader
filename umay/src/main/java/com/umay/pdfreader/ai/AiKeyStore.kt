package com.umay.pdfreader.ai

import com.umay.pdfreader.core.*
import com.umay.pdfreader.data.*

import com.umay.pdfreader.weather.*
import com.umay.pdfreader.prayer.*
import com.umay.pdfreader.vault.*
import com.umay.pdfreader.shelf.*
import com.umay.pdfreader.tts.*
import com.umay.pdfreader.*
import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * v46 — AI API ANAHTARLARI.
 *
 * Anahtarlar düz `umay_prefs` içinde duruyordu ve yedeğe giriyordu.
 * Artık Android Keystore'daki AES-GCM anahtarıyla şifrelenir ve ayrı
 * `umay_ai_keys` dosyasında saklanır. Bu dosya iki yedek kuralında da dışlanır.
 *
 * Eski düz kayıt ilk okumada otomatik taşınır ve `umay_prefs`ten silinir.
 */
object AiKeyStore {

    private const val PREFS = "umay_ai_keys"
    private const val KS_ALIAS = "umay_ai_keys_aes"
    private const val PLAIN_PREFS = "umay_prefs"

    private fun prefs(ctx: Context) =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun key(): SecretKey {
        val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (ks.getEntry(KS_ALIAS, null) as? KeyStore.SecretKeyEntry)?.secretKey?.let { return it }
        val gen = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore"
        )
        gen.init(
            KeyGenParameterSpec.Builder(
                KS_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .build()
        )
        return gen.generateKey()
    }

    /** Anahtarı okur; eski düz kayıt varsa şifreliye taşır. */
    fun get(ctx: Context, name: String): String {
        val stored = prefs(ctx).getString(name, null)
        if (!stored.isNullOrBlank()) {
            try {
                val blob = Base64.decode(stored, Base64.NO_WRAP)
                if (blob.size > 13) {
                    val iv = blob.copyOfRange(0, 12)
                    val ct = blob.copyOfRange(12, blob.size)
                    val c = Cipher.getInstance("AES/GCM/NoPadding")
                    c.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(128, iv))
                    return String(c.doFinal(ct))
                }
            } catch (t: Throwable) {
                BookStore.logError(ctx, "AiKeyStore.get", t)
            }
        }
        // Göç: düz kayıt → şifreli kayıt
        val plain = ctx.getSharedPreferences(PLAIN_PREFS, Context.MODE_PRIVATE)
            .getString(name, null).orEmpty()
        if (plain.isNotBlank()) {
            put(ctx, name, plain)
            ctx.getSharedPreferences(PLAIN_PREFS, Context.MODE_PRIVATE)
                .edit().remove(name).apply()
        }
        return plain
    }

    fun put(ctx: Context, name: String, value: String) {
        if (value.isBlank()) {
            remove(ctx, name)
            return
        }
        try {
            val c = Cipher.getInstance("AES/GCM/NoPadding")
            c.init(Cipher.ENCRYPT_MODE, key())
            val blob = c.iv + c.doFinal(value.toByteArray(Charsets.UTF_8))
            prefs(ctx).edit()
                .putString(name, Base64.encodeToString(blob, Base64.NO_WRAP))
                .apply()
            // Aynı anahtar düz prefs'te kalmasın.
            ctx.getSharedPreferences(PLAIN_PREFS, Context.MODE_PRIVATE)
                .edit().remove(name).apply()
        } catch (t: Throwable) {
            BookStore.logError(ctx, "AiKeyStore.put", t)
        }
    }

    fun remove(ctx: Context, name: String) {
        prefs(ctx).edit().remove(name).apply()
    }
}
