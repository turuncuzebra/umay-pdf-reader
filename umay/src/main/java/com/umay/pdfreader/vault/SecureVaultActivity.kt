package com.umay.pdfreader.vault

import com.umay.pdfreader.core.*
import com.umay.pdfreader.data.*

import com.umay.pdfreader.weather.*
import com.umay.pdfreader.prayer.*
import com.umay.pdfreader.shelf.*
import com.umay.pdfreader.ai.*
import com.umay.pdfreader.tts.*
import com.umay.pdfreader.*
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.InputType
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.appcompat.app.AppCompatActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/**
 * v13 (T9c) — Şifreli GİZLİ KASA.
 *
 * Güvenlik modeli (bilinçli sınır, bkz. OZELLIK_LISTESI §8):
 *  • Kapı: PIN (4–6 hane, PBKDF2-WithHmacSHA256 + 120.000 tur ile hash'lenir)
 *    ve varsa DONANIM biyometriği (BiometricPrompt).
 *  • İçerik: kitabın source.pdf dosyası AES-256/CBC/PKCS5Padding ile şifrelenip
 *    filesDir/vault/<id>.enc dosyasına yazılır; ham dosya SİLİNİR ve kitap
 *    kütüphane raflarından gizlenir (SecureVault.vaultedIds).
 *  • PDFRenderer şifreli PDF'i AÇAMAZ → kasa "erişim korumalı gizli raf"
 *    olarak kurgulandı; "Kütüphaneye Geri Al" ile şifre çözülür ve kitap
 *    yeniden normal kitaplığa eklenir.
 */
object SecureVault {

    private const val PREFS = "umay_vault"
    private const val ITERATIONS = 120_000
    private const val PIN_ITERATIONS = 120_000
    /** Yeni şifreli dosya biçimi: "UMV2" + 12 bayt IV + AES-GCM akışı. */
    private val MAGIC_V2 = byteArrayOf('U'.code.toByte(), 'M'.code.toByte(), 'V'.code.toByte(), '2'.code.toByte())

    private fun prefs(ctx: Context) =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun vaultDir(ctx: Context): File = File(ctx.filesDir, "vault").apply { mkdirs() }

    fun hasPin(ctx: Context): Boolean =
        !prefs(ctx).getString("pin_hash", null).isNullOrBlank()

    private fun saltBytes(ctx: Context): ByteArray {
        val p = prefs(ctx)
        var hex = p.getString("salt", null)
        if (hex.isNullOrBlank()) {
            val rnd = ByteArray(16).also { java.security.SecureRandom().nextBytes(it) }
            hex = rnd.joinToString("") { "%02x".format(it) }
            p.edit().putString("salt", hex).apply()
        }
        return hex.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
    }

    /**
     * v46 — PIN artık PBKDF2-HMAC-SHA256 (120.000 tur) ile saklanır.
     * Eski sürümlerde tek tur SHA-256 vardı; 4 haneli PIN için bu çok zayıftı.
     */
    fun setPin(ctx: Context, pin: String) {
        prefs(ctx).edit()
            .putString("pin_hash", pbkdf2Hex(pin, saltBytes(ctx)))
            .putInt("pin_ver", 2)
            .apply()
    }

    private fun pbkdf2Hex(pin: String, salt: ByteArray): String {
        val spec = PBEKeySpec(pin.toCharArray(), salt, PIN_ITERATIONS, 256)
        try {
            val raw = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(spec).encoded
            return raw.joinToString("") { "%02x".format(it) }
        } finally {
            spec.clearPassword()
        }
    }

    private fun legacyPinHash(pin: String, salt: ByteArray): String =
        sha256Hex((pin + salt.joinToString("") { "%02x".format(it) }).toByteArray())

    fun verifyPin(ctx: Context, pin: String): Boolean {
        val stored = prefs(ctx).getString("pin_hash", null) ?: return false
        val salt = saltBytes(ctx)
        val newer = prefs(ctx).getInt("pin_ver", 1) >= 2
        val hash = if (newer) pbkdf2Hex(pin, salt) else legacyPinHash(pin, salt)
        val ok = MessageDigest.isEqual(
            stored.toByteArray(Charsets.UTF_8), hash.toByteArray(Charsets.UTF_8)
        )
        // Eski biçim doğruysa sessizce yeni biçime yükselt.
        if (ok && !newer) setPin(ctx, pin)
        return ok
    }

    // ── v25 (H4) — Yanlış PIN'de ARTAN BEKLEME ────────────────
    //  Kasa PIN'i 4 haneli olabildiği için kaba kuvvet (brute force) gerçek
    //  bir tehdit. 3. yanlış denemeden sonra bekleme: 30 sn → 60 → 120 → 240
    //  → en fazla 300 sn. Doğru PIN girilince sayaç sıfırlanır.

    /** Kalan bekleme (ms); 0 = giriş serbest. */
    fun lockRemainingMs(ctx: Context): Long {
        val until = prefs(ctx).getLong("lock_until", 0L)
        return (until - System.currentTimeMillis()).coerceAtLeast(0L)
    }

    fun failCount(ctx: Context): Int = prefs(ctx).getInt("fail_count", 0)

    fun registerWrongPin(ctx: Context) {
        val n = failCount(ctx) + 1
        val delay = when {
            n <= 2 -> 0L
            else -> minOf(30_000L shl (n - 3).coerceAtMost(4), 300_000L)
        }
        prefs(ctx).edit()
            .putInt("fail_count", n)
            .putLong("lock_until", System.currentTimeMillis() + delay)
            .apply()
    }

    fun clearWrongPins(ctx: Context) {
        prefs(ctx).edit().putInt("fail_count", 0).putLong("lock_until", 0L).apply()
    }

    private fun sha256Hex(b: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(b).joinToString("") { "%02x".format(it) }

    // ── Kasa içeriği ─────────────────────────────────────────

    /**
     * v24 — Kasa artık YALNIZ kitap değil; resim / video / belge de tutar.
     * `kind`: book | image | video | doc | other — her tür kendi rafında görünür.
     * Geriye dönük uyum: eski kayıtlarda "kind" yok → "book" kabul edilir
     * ve `bookId` = id olur (kitaplıkla bağ korunur).
     */
    data class Item(
        val id: String,
        val title: String,
        val kind: String = "book",
        val ext: String = "pdf",
        val size: Long = 0L,
        val addedAt: Long = 0L,
        /** kind=book ise kütüphane kitap kimliği (kitaplıktan gizlemek için). */
        val bookId: String? = null,
        /** Kasa dışındaki orijinal yol ("orijinali sil" için). */
        val originalPath: String? = null
    )

    fun items(ctx: Context): MutableList<Item> {
        val out = mutableListOf<Item>()
        try {
            val raw = prefs(ctx).getString("items", null) ?: return out
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val kind = o.optString("kind", "book")
                val id = o.getString("id")
                out.add(
                    Item(
                        id = id,
                        title = o.optString("title", "Kitap"),
                        kind = kind,
                        ext = o.optString("ext", "pdf"),
                        size = o.optLong("size", 0L),
                        addedAt = o.optLong("addedAt", 0L),
                        bookId = o.optString("bookId", if (kind == "book") id else "")
                            .takeIf { it.isNotBlank() },
                        originalPath = o.optString("originalPath", "").takeIf { it.isNotBlank() }
                    )
                )
            }
        } catch (_: Throwable) {
        }
        return out
    }

    /** Yalnız KİTAP kayıtları kitaplıktan gizlenir. */
    fun vaultedIds(ctx: Context): Set<String> =
        try {
            items(ctx).filter { it.kind == "book" }.mapNotNull { it.bookId ?: it.id }.toSet()
        } catch (_: Throwable) { emptySet() }

    fun saveItems(ctx: Context, list: List<Item>) {
        try {
            val arr = JSONArray()
            list.forEach {
                arr.put(
                    JSONObject()
                        .put("id", it.id).put("title", it.title).put("kind", it.kind)
                        .put("ext", it.ext).put("size", it.size).put("addedAt", it.addedAt)
                        .put("bookId", it.bookId ?: "")
                        .put("originalPath", it.originalPath ?: "")
                )
            }
            prefs(ctx).edit().putString("items", arr.toString()).apply()
        } catch (_: Throwable) {
        }
    }

    fun remove(ctx: Context, id: String) {
        val rest = items(ctx).toMutableList()
        rest.removeAll { it.id == id }
        saveItems(ctx, rest)
        try { File(vaultDir(ctx), "$id.enc").delete() } catch (_: Throwable) {}
    }

    // ── Parmak iziyle açılış: PIN'i Android Keystore ile sarmala ──
    //  PIN düz metin olarak ASLA saklanmaz. Keystore anahtarı donanıma bağlıdır
    //  (çıkarılamaz); biyometrik doğrulama geçince PIN çözülür → AES anahtarı
    //  türetilir. Biyometrik başarısız/iptal ise kapı yine PIN'e düşer.

    private const val KS_ALIAS = "umay_vault_pin_wrap"

    private fun wrapKey(ctx: Context): SecretKey? = try {
        val ks = java.security.KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val existing = (ks.getEntry(KS_ALIAS, null) as? java.security.KeyStore.SecretKeyEntry)?.secretKey
        if (existing != null) existing else {
            val gen = javax.crypto.KeyGenerator.getInstance(
                android.security.keystore.KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore"
            )
            val b = android.security.keystore.KeyGenParameterSpec.Builder(
                KS_ALIAS,
                android.security.keystore.KeyProperties.PURPOSE_ENCRYPT or
                    android.security.keystore.KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(android.security.keystore.KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(android.security.keystore.KeyProperties.ENCRYPTION_PADDING_NONE)
            // v46 — DONANIM BAĞI: anahtar her kullanımda biyometrik doğrulama
            // ister ve cihaza yeni parmak izi eklenince GEÇERSİZ olur.
            b.setUserAuthenticationRequired(true)
            if (android.os.Build.VERSION.SDK_INT >= 30) {
                b.setUserAuthenticationParameters(
                    0, android.security.keystore.KeyProperties.AUTH_BIOMETRIC_STRONG
                )
            } else {
                @Suppress("DEPRECATION")
                b.setUserAuthenticationValidityDurationSeconds(-1)
            }
            b.setInvalidatedByBiometricEnrollment(true)
            val spec = b.build()
            gen.init(spec)
            gen.generateKey()
        }
    } catch (t: Throwable) {
        BookStore.logError(ctx, "vault.wrapKey", t)
        null
    }

    /**
     * v46 — Sarmalama şifresi (ENCRYPT). `setUserAuthenticationRequired`
     * olduğu için bu şifre `BiometricPrompt.CryptoObject` ile kullanılmalıdır.
     */
    fun wrapCipher(ctx: Context): Cipher? {
        val key = wrapKey(ctx) ?: return null
        return Cipher.getInstance("AES/GCM/NoPadding").apply { init(Cipher.ENCRYPT_MODE, key) }
    }

    /** Kayıtlı sarmalı çözecek şifre (DECRYPT); doğrulama CryptoObject ile yapılır. */
    fun unwrapCipher(ctx: Context): Cipher? {
        val raw = prefs(ctx).getString("pin_wrapped", null)
        if (raw.isNullOrBlank()) return null
        val blob = android.util.Base64.decode(raw, android.util.Base64.NO_WRAP)
        if (blob.size < 13) return null
        val iv = blob.copyOfRange(0, 12)
        val key = wrapKey(ctx) ?: return null
        return Cipher.getInstance("AES/GCM/NoPadding").apply {
            init(Cipher.DECRYPT_MODE, key, javax.crypto.spec.GCMParameterSpec(128, iv))
        }
    }

    /** Biyometrik doğrulama sonrası (CryptoObject içindeki şifre ile) PIN'i yazar. */
    fun saveWrappedPin(ctx: Context, pin: String, cipher: Cipher): Boolean = try {
        val ct = cipher.doFinal(pin.toByteArray())
        val blob = cipher.iv + ct
        prefs(ctx).edit()
            .putString("pin_wrapped", android.util.Base64.encodeToString(blob, android.util.Base64.NO_WRAP))
            .apply()
        true
    } catch (t: Throwable) {
        BookStore.logError(ctx, "vault.saveWrappedPin", t)
        false
    }

    /** Biyometrik doğrulama sonrası PIN'i okur. */
    fun readWrappedPin(ctx: Context, cipher: Cipher): String? {
        return try {
            val raw = prefs(ctx).getString("pin_wrapped", null) ?: return null
            val blob = android.util.Base64.decode(raw, android.util.Base64.NO_WRAP)
            if (blob.size < 13) return null
            String(cipher.doFinal(blob.copyOfRange(12, blob.size)))
        } catch (t: Throwable) {
            BookStore.logError(ctx, "vault.readWrappedPin", t)
            null
        }
    }

    /**
     * v46 — Güvenli düşüş: anahtar geçersizse (yeni parmak izi eklendi) ya da
     * cihazda güçlü biyometri yoksa anahtarı ve sarmalı siler; kullanıcı PIN
     * ile girmeye devam eder. Kilitlenme olmaz.
     */
    /** v47 — Parmak iziyle hızlı açma kaydı var mı? */
    fun hasWrappedPin(ctx: Context): Boolean =
        !prefs(ctx).getString("pin_wrapped", null).isNullOrBlank()

    fun clearBiometric(ctx: Context) {
        try {
            val ks = java.security.KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
            if (ks.containsAlias(KS_ALIAS)) ks.deleteEntry(KS_ALIAS)
        } catch (_: Throwable) {}
        prefs(ctx).edit().remove("pin_wrapped").apply()
    }

    /** v24 — Biyometrik kaydı geçersiz kıl (PIN değişince / kapatınca). */
    fun forgetBiometricPin(ctx: Context) {
        prefs(ctx).edit().remove("pin_wrapped").apply()
    }

    // ── Şifreleme (AES-256/GCM, akışlı; eski CBC dosyaları okunur) ─────────

    private fun deriveKey(pin: String, salt: ByteArray): SecretKey {
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val spec = PBEKeySpec(pin.toCharArray(), salt, ITERATIONS, 256)
        val raw = factory.generateSecret(spec).encoded
        return SecretKeySpec(raw, "AES")
    }

    /** source.pdf → vault/<id>.enc (şifreli). Başarıda true. */
    fun encryptToVault(ctx: Context, id: String, pin: String, input: File, outputExt: String = ".enc"): Boolean {
        return try {
            if (!input.exists()) return false
            val key = deriveKey(pin, saltBytes(ctx))
            val out = File(vaultDir(ctx), "$id$outputExt")
            out.parentFile?.mkdirs()
            // v46 — CHUNK AEAD: her 64 KB bloğun kendi nonce'u ve GCM etiketi
            // var (VaultCrypto). Tek CipherOutputStream yerine bu biçim bozuk
            // bloğu hemen yakalar ve belleği sabit tutar.
            val tmp = File(out.parentFile, "${out.name}.tmp")
            try {
                java.io.FileOutputStream(tmp).use { fos ->
                    java.io.BufferedOutputStream(fos, 64 * 1024).use { buffered ->
                        input.inputStream().use { ins ->
                            VaultCrypto.encrypt(ins, buffered, key)
                        }
                    }
                }
                if (!tmp.renameTo(out)) {
                    tmp.copyTo(out, overwrite = true)
                    tmp.delete()
                }
            } catch (t: Throwable) {
                try { tmp.delete() } catch (_: Throwable) {}
                throw t
            }
            try { input.delete() } catch (_: Throwable) { /* best-effort */ }
            true
        } catch (t: Throwable) {
            BookStore.logError(ctx, "vault.encrypt", t)
            false
        }
    }

    /**
     * v24 — MEDYA / BELGE EKLEME. URI'den geçici kopya alınır, AES ile
     * şifrelenir ve geçici kopya silinir. Kaynak URI'ye DOKUNULMAZ;
     * "orijinali sil" ayrı ve açık onaylı bir adımdır.
     */
    fun addUriToVault(
        ctx: Context,
        pin: String,
        uri: Uri,
        title: String,
        kind: String,
        ext: String
    ): Item? {
        val tmp = File(ctx.cacheDir, "vault_in_${System.currentTimeMillis()}_$ext")
        return try {
            val input = ctx.contentResolver.openInputStream(uri) ?: return null
            tmp.outputStream().use { out -> input.use { it.copyTo(out) } }
            // file:// ise gerçek yol saklanır ("kasadan çıkart" oraya yazsın);
            // SAF/content URI'de yol yok → türüne göre uygun klasöre çıkarılır.
            val original = if (uri.scheme == "file") uri.path else null
            addFileToVault(ctx, pin, tmp, title, kind, ext, original)
        } catch (t: Throwable) {
            BookStore.logError(ctx, "vault.addUri", t)
            try { tmp.delete() } catch (_: Throwable) {}
            null
        }
    }

    /** Dosya yolundan kasaya ekleme (cihaz testi / paylaş menüsü). */
    fun addFileToVault(
        ctx: Context,
        pin: String,
        src: File,
        title: String,
        kind: String,
        ext: String,
        originalPath: String? = null
    ): Item? {
        return try {
            if (!src.exists() || src.length() == 0L) return null
            val id = "v" + java.util.UUID.randomUUID().toString().replace("-", "").take(16)
            if (!encryptToVault(ctx, id, pin, src)) return null
            val item = Item(
                id = id,
                title = title,
                kind = kind,
                ext = ext,
                size = try { File(vaultDir(ctx), "$id.enc").length() } catch (_: Throwable) { 0L },
                addedAt = System.currentTimeMillis(),
                originalPath = originalPath ?: src.absolutePath
            )
            val list = items(ctx)
            list.add(item)
            saveItems(ctx, list)
            item
        } catch (t: Throwable) {
            BookStore.logError(ctx, "vault.addFile", t)
            null
        }
    }

    /** Kasayı açmadan önce çağrılmaz; PIN elde varsa içeriği çözer. */
    fun decryptFileTo(ctx: Context, item: Item, pin: String): File? {
        val dst = File(ctx.cacheDir, "vault_view/${item.id}.${item.ext.ifBlank { "bin" }}")
        return if (decryptTo(ctx, item.id, pin, dst)) dst else null
    }

    private fun readFully(input: java.io.InputStream, buf: ByteArray): Boolean {
        var off = 0
        while (off < buf.size) {
            val n = input.read(buf, off, buf.size - off)
            if (n <= 0) return false
            off += n
        }
        return true
    }

    /**
     * vault/<id>.enc → verilen dosyaya (şifre çözme). Başarıda true.
     * Üç biçim okunur: V3 (chunk AEAD), V2 (tek GCM), eski CBC.
     */
    fun decryptTo(ctx: Context, id: String, pin: String, dst: File): Boolean {
        val f = File(vaultDir(ctx), "$id.enc")
        if (!f.exists()) return false
        // v47 — ESKİ ANAHTAR UYUMSUZLUĞU: v46 öncesi dosyalar SHA-256(pin)
        // veya SHA-256(pin+salt) ile şifrelenmişti. `verifyPin` eski PIN'i
        // doğrulayıp `pin_ver`i sessizce 2'ye yükseltiyordu; dosyalar eski
        // anahtarla kaldığı için "dosya veya PIN hatası" çıkıyordu.
        // Doğru PIN'le sırayla aday anahtarlar denenir; ilk açan kullanılır.
        for (key in candidateKeys(ctx, pin)) {
            try { dst.delete() } catch (_: Throwable) {}
            if (decryptWithKey(ctx, id, key, dst)) return true
        }
        return false
    }

    /** Eski (v24–v45) ve yeni (v46) anahtar türetmelerinin tümü. */
    private fun candidateKeys(ctx: Context, pin: String): List<SecretKey> {
        val out = mutableListOf<SecretKey>()
        val salt = try { saltBytes(ctx) } catch (_: Throwable) { ByteArray(0) }
        runCatching { out.add(deriveKey(pin, salt)) }
        runCatching {
            out.add(
                SecretKeySpec(
                    MessageDigest.getInstance("SHA-256")
                        .digest(pin.toByteArray(Charsets.UTF_8)), "AES"
                )
            )
        }
        if (salt.isNotEmpty()) runCatching {
            val hex = salt.joinToString("") { "%02x".format(it) }
            out.add(
                SecretKeySpec(
                    MessageDigest.getInstance("SHA-256")
                        .digest((pin + hex).toByteArray(Charsets.UTF_8)), "AES"
                )
            )
        }
        if (salt.isNotEmpty()) runCatching {
            val raw = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(PBEKeySpec(pin.toCharArray(), salt, 10_000, 256)).encoded
            out.add(SecretKeySpec(raw, "AES"))
        }
        return out
    }

    private fun decryptWithKey(ctx: Context, id: String, key: SecretKey, dst: File): Boolean {
        return try {
            val f = File(vaultDir(ctx), "$id.enc")
            if (!f.exists()) return false
            dst.parentFile?.mkdirs()

            val head = ByteArray(4)
            java.io.FileInputStream(f).use { fis ->
                if (fis.read(head) != 4) return false
            }

            if (VaultCrypto.isV3(head)) {
                val ok = java.io.FileInputStream(f).use { fis ->
                    java.io.FileOutputStream(dst).use { fos ->
                        java.io.BufferedOutputStream(fos, 64 * 1024).use { out ->
                            VaultCrypto.decrypt(
                                java.io.BufferedInputStream(fis, 64 * 1024), out, key
                            )
                        }
                    }
                }
                if (!ok) {
                    try { dst.delete() } catch (_: Throwable) {}
                    return false
                }
                return true
            }

            // v47 — ESKİ BİÇİMLER: akış TEK kez, baştan okunur.
            // V2 = "UMV2" + 12 bayt IV + GCM; V1 = 16 bayt IV + CBC.
            // (Eski kod 4 baytı iki kez okuyordu → yanlış IV + kaymış gövde
            //  → WRONG_FINAL_BLOCK_LENGTH.)
            java.io.FileInputStream(f).use { fis ->
                java.io.BufferedOutputStream(
                    java.io.FileOutputStream(dst), 64 * 1024
                ).use { out ->
                    if (head.contentEquals(MAGIC_V2)) {
                        VaultLegacy.decryptGcm(fis, out, key)
                    } else {
                        VaultLegacy.decryptCbc(fis, out, key)
                    }
                }
            }
            true
        } catch (t: Throwable) {
            BookStore.logError(ctx, "vault.decrypt", t)
            // v46 — yarım kalan çözülmüş kopya diskte kalmasın.
            try { dst.delete() } catch (_: Throwable) {}
            false
        }
    }
}

/**
 * v13 (T9c) — Kasa ekranı: kapı (PIN/biyometrik) → kasa içeriği.
 */
