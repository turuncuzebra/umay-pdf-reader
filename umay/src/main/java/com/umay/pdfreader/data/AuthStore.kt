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
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * v46 — YEREL HESAP PAROLASI.
 *
 * Eski kayıt: `SHA-256("umay|email|pass")`, tuzsuz. Aynı parola her cihazda
 * aynı özeti veriyordu ve yedekte taşınıyordu.
 *
 * Yeni kayıt: hesap başına rastgele 16 bayt tuz + PBKDF2-HMAC-SHA256,
 * 120.000 tur, 256 bit. Karşılaştırma sabit süreli (`MessageDigest.isEqual`).
 * Kayıtlar ayrı prefs dosyasında (`umay_auth`) durur; yedek kuralları bu
 * dosyayı dışlar.
 */
object AuthStore {

    private const val PREFS = "umay_auth"
    private const val ITERATIONS = 120_000
    private const val KEY = "accounts"

    private fun prefs(ctx: Context) =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun hex(b: ByteArray): String = b.joinToString("") { "%02x".format(it) }

    private fun pbkdf2(pass: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(pass.toCharArray(), salt, ITERATIONS, 256)
        return try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    /** Hesabı yazar; parola güncellenirse yeni tuz üretilir. */
    fun register(ctx: Context, email: String, pass: String) {
        try {
            val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
            val hash = pbkdf2(pass, salt)
            val accounts = accounts(ctx)
            accounts.put(
                email,
                org.json.JSONObject()
                    .put("salt", hex(salt))
                    .put("hash", hex(hash))
                    .put("iter", ITERATIONS)
                    .put("v", 2)
            )
            prefs(ctx).edit().putString(KEY, accounts.toString()).apply()
        } catch (t: Throwable) {
            BookStore.logError(ctx, "AuthStore.register", t)
        }
    }

    /** Doğrular. Eski tuzsuz kayıt varsa doğru parolada sessizce yükseltir. */
    fun verify(ctx: Context, email: String, pass: String): Boolean {
        return try {
            val accounts = accounts(ctx)
            val rec = accounts.optJSONObject(email) ?: return legacyVerify(ctx, email, pass)
            val salt = rec.optString("salt", "")
            if (salt.isBlank()) return legacyVerify(ctx, email, pass)
            val saltBytes = salt.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
            val expected = hex(pbkdf2(pass, saltBytes))
            MessageDigest.isEqual(
                expected.toByteArray(Charsets.UTF_8),
                rec.optString("hash").toByteArray(Charsets.UTF_8)
            )
        } catch (t: Throwable) {
            BookStore.logError(ctx, "AuthStore.verify", t)
            false
        }
    }

    /**
     * v46 — ESKİ KAYIT GÖÇÜ. Eski özet `AppPrefs.KEY_AUTH_ACCOUNTS` içinde
     * duruyor; doğru parolada yeni biçime taşınır ve eski kayıt silinir.
     */
    private fun legacyVerify(ctx: Context, email: String, pass: String): Boolean {
        return try {
            val raw = AppPrefs.getString(ctx, AppPrefs.KEY_AUTH_ACCOUNTS).orEmpty()
            if (raw.isBlank()) return false
            val old = org.json.JSONObject(raw)
            val stored = old.optString(email, "")
            if (stored.isEmpty()) return false
            val digest = MessageDigest.getInstance("SHA-256")
                .digest("umay|$email|$pass".toByteArray())
                .joinToString("") { "%02x".format(it) }
            if (!MessageDigest.isEqual(
                    stored.toByteArray(Charsets.UTF_8),
                    digest.toByteArray(Charsets.UTF_8)
                )
            ) return false
            register(ctx, email, pass)
            old.remove(email)
            AppPrefs.putString(ctx, AppPrefs.KEY_AUTH_ACCOUNTS, old.toString())
            true
        } catch (_: Throwable) {
            false
        }
    }

    private fun accounts(ctx: Context): org.json.JSONObject {
        val raw = prefs(ctx).getString(KEY, null)
        return if (raw.isNullOrBlank()) org.json.JSONObject()
        else try {
            org.json.JSONObject(raw)
        } catch (_: Throwable) {
            org.json.JSONObject()
        }
    }
}
