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

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class BackupZipTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private fun zip(vararg entries: Pair<String, String>): ByteArray {
        val out = ByteArrayOutputStream()
        ZipOutputStream(out).use { zos ->
            entries.forEach { (name, body) ->
                zos.putNextEntry(ZipEntry(name))
                zos.write(body.toByteArray())
                zos.closeEntry()
            }
        }
        return out.toByteArray()
    }

    @Test
    fun normal_girdi_kok_altina_yazilir() {
        val root = tmp.newFolder("books")
        val ok = BackupZip.extract(
            ByteArrayInputStream(zip("kitap/source.pdf" to "abc")), root
        )
        assertTrue(ok)
        assertTrue(File(root, "kitap/source.pdf").exists())
    }

    @Test
    fun zip_slip_reddedilir() {
        val root = tmp.newFolder("books")
        val ok = BackupZip.extract(
            ByteArrayInputStream(zip("../kacak.txt" to "x")), root
        )
        assertFalse(ok)
        assertFalse(File(root.parentFile, "kacak.txt").exists())
    }

    @Test
    fun mutlak_yol_reddedilir() {
        val root = tmp.newFolder("books")
        assertFalse(
            BackupZip.extract(
                ByteArrayInputStream(zip("/etc/passwd" to "x")), root
            )
        )
    }

    @Test
    fun safe_target_kok_disarini_vermez() {
        val root = tmp.newFolder("books")
        assertNull(BackupZip.safeTarget(root, "../x"))
        assertNull(BackupZip.safeTarget(root, "a/../../x"))
        assertNotNull(BackupZip.safeTarget(root, "a/b.pdf"))
    }

    @Test
    fun boyut_tavani_asilirsa_reddedilir() {
        val root = tmp.newFolder("books")
        val ok = BackupZip.extract(
            ByteArrayInputStream(zip("a.bin" to "0123456789")),
            root,
            maxEntry = 5,
            maxTotal = 100
        )
        assertFalse(ok)
    }

    @Test
    fun izinli_kok_dosyasi_yazilir() {
        val root = tmp.newFolder("books")
        val profile = File(tmp.root, "profile.json")
        val ok = BackupZip.extract(
            ByteArrayInputStream(zip("profile.json" to "{\"a\":1}")),
            root,
            rootTargets = mapOf("profile.json" to profile)
        )
        assertTrue(ok)
        assertTrue(profile.readText().contains("\"a\""))
    }
}
