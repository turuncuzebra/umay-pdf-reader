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

/**
 * v47 — KİŞİSEL TOHUM VERİSİ (yalnız `github` flavor).
 *
 * Kullanıcıya ait ders adları, öğretim üyeleri, sınıflar ve TÜBİTAK proje
 * kitabı bu flavor'da yüklenir. `play` flavor'ında bu dosya BOŞTUR →
 * kişisel veri mağaza APK'sına hiç girmez.
 */
object PersonalSeeds {

    fun install(ctx: Context) {
        try { SemesterSeed.seedIfNeeded(ctx) } catch (_: Throwable) {}
        try { SemesterSeedV2.seedIfNeeded(ctx) } catch (_: Throwable) {}
        try { ScheduleSeed.seedOnce(ctx) } catch (_: Throwable) {}
        try { ProjectSeed.applyOnce(ctx) } catch (_: Throwable) {}
        try { TubitakDoc.ensureImported(ctx) } catch (_: Throwable) {}
    }
}
