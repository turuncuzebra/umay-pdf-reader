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

import android.content.Context
import java.util.Calendar

/**
 * v51 — GÜZ DÖNEMİ NOTLARI + FİNAL HAFTASI (yalnız `github` flavor).
 *
 * Kullanıcının verdiği vize notları ve ders içi ağırlıklar:
 *
 *   BLG205 Nesne Tabanlı Programlama : vize 15 (%20) · final (%30) · proje (%50)
 *   BLG203 Veri Yapıları             : vize 36 (%20) · final (%30) · proje (%50)
 *   BLG207 Ayrık Matematik           : vize 20 (%40) · quiz 10 (%10) · final (%50)
 *   MAT205 Lineer Cebir              : vize 40 (%50) · final (%50)
 *   MAT203 Olasılık ve İstatistik    : vize 53 (%40) · quiz (%5) · proje (%5) · final (%50)
 *   YPZ201 Makine Öğrenmesi          : vize 72 (%20) · final (%30) · proje (%50)
 *
 * Ayrıca:
 *  • Tüm derslerin finali 4 Ocak 2027'de (final haftası başlangıcı).
 *  • 27 Aralık 2026'da "Final haftası başlıyor" hatırlatması (alarm açık).
 *
 * Tohum bir kez çalışır; kullanıcı notları sonradan değiştirirse geri gelmez.
 */
object SemesterSeedV2 {

    private const val FLAG = "seed_2027_final_v1"

    /** Ders kodu → not satırları (tür, puan, yüzde). Puanı olmayanlar -1. */
    private data class SeedGrade(val kind: String, val score: Double, val weight: Double)

    private val GRADES: Map<String, List<SeedGrade>> = mapOf(
        "BLG205" to listOf(
            SeedGrade("vize", 15.0, 20.0),
            SeedGrade("final", -1.0, 30.0),
            SeedGrade("proje", -1.0, 50.0)
        ),
        "BLG203" to listOf(
            SeedGrade("vize", 36.0, 20.0),
            SeedGrade("final", -1.0, 30.0),
            SeedGrade("proje", -1.0, 50.0)
        ),
        "BLG207" to listOf(
            SeedGrade("vize", 20.0, 40.0),
            SeedGrade("quiz", 10.0, 10.0),
            SeedGrade("final", -1.0, 50.0)
        ),
        "MAT205" to listOf(
            SeedGrade("vize", 40.0, 50.0),
            SeedGrade("final", -1.0, 50.0)
        ),
        "MAT203" to listOf(
            SeedGrade("vize", 53.0, 40.0),
            SeedGrade("quiz", -1.0, 5.0),
            SeedGrade("proje", -1.0, 5.0),
            SeedGrade("final", -1.0, 50.0)
        ),
        "YPZ201" to listOf(
            SeedGrade("vize", 72.0, 20.0),
            SeedGrade("final", -1.0, 30.0),
            SeedGrade("proje", -1.0, 50.0)
        )
    )

    /** Final sınavının ders içi ağırlığı (sınav ekranındaki yüzde). */
    private val FINAL_WEIGHT = mapOf(
        "BLG205" to 30, "BLG203" to 30, "BLG207" to 50,
        "MAT205" to 50, "MAT203" to 50, "YPZ201" to 30
    )

    fun seedIfNeeded(ctx: Context) {
        if (AppPrefs.getBool(ctx, FLAG, false)) return
        try {
            // Kitaplık boşaltıldıysa dersler de gitmiştir. Önce temel tohumları
            // yeniden kur, sonra notları yaz.
            if (CourseStore.courses(ctx).isEmpty()) {
                AppPrefs.putBool(ctx, "seed_2026_guz_v1", false)
                AppPrefs.putBool(ctx, AppPrefs.KEY_SCHEDULE_SEED_V16, false)
                try { SemesterSeed.seedIfNeeded(ctx) } catch (_: Throwable) {}
                try { ScheduleSeed.seedOnce(ctx) } catch (_: Throwable) {}
                try { ProjectSeed.applyOnce(ctx) } catch (_: Throwable) {}
            }
            seed(ctx)
            AppPrefs.putBool(ctx, FLAG, true)
            try { Reminder.scheduleDailyCheck(ctx) } catch (_: Throwable) {}
            CrashLog.log(ctx, "seed v2: notlar + final haftası yazıldı")
        } catch (t: Throwable) {
            BookStore.logError(ctx, "SemesterSeedV2.seedIfNeeded", t)
        }
    }

    private fun seed(ctx: Context) {
        val courses = CourseStore.courses(ctx)

        GRADES.forEach { (code, rows) ->
            val course = courses.firstOrNull { it.name.startsWith(code) } ?: return@forEach
            rows.forEach { g ->
                val score = if (g.score < 0.0) null else g.score
                GradeStore.setGrade(ctx, course.id, g.kind, score, g.weight)
            }
        }

        // Final haftası: 4 Ocak 2027, 09:00 — her ders için tek sınav satırı.
        val finalAt = millis(2027, 1, 4, 9, 0)
        FINAL_WEIGHT.forEach { (code, weight) ->
            val course = courses.firstOrNull { it.name.startsWith(code) } ?: return@forEach
            val exists = CourseStore.examsOf(ctx, course.id).any {
                it.type.equals("Final", true) &&
                    kotlin.math.abs(it.atMillis - finalAt) < 12 * 3600_000L
            }
            if (!exists) {
                CourseStore.addExam(
                    ctx, course.id,
                    title = "Final • Final haftası",
                    atMillis = finalAt,
                    note = "Final haftası 4 Ocak 2027'de başlıyor",
                    type = "Final",
                    weight = weight,
                    alarm = true
                )
            }
        }

        // 27 Aralık 2026 hatırlatması: final haftasına 8 gün kala.
        val reminderAt = millis(2026, 12, 27, 9, 0)
        val anchor = courses.firstOrNull { it.name.startsWith("BLG203") } ?: courses.firstOrNull()
        if (anchor != null) {
            val exists = CourseStore.examsOf(ctx, anchor.id).any {
                it.type.equals("Hatırlatma", true) &&
                    kotlin.math.abs(it.atMillis - reminderAt) < 12 * 3600_000L
            }
            if (!exists) {
                CourseStore.addExam(
                    ctx, anchor.id,
                    title = "Final haftası başlıyor • 4 Ocak",
                    atMillis = reminderAt,
                    note = "Tüm derslerin finali 4 Ocak 2027'de başlıyor",
                    type = "Hatırlatma",
                    weight = 0,
                    alarm = true
                )
            }
        }
    }

    private fun millis(year: Int, month: Int, day: Int, hour: Int, minute: Int): Long {
        val c = Calendar.getInstance()
        c.clear()
        c.set(year, month - 1, day, hour, minute, 0)
        return c.timeInMillis
    }
}
