package com.umay.pdfreader.data.repository

import com.umay.pdfreader.core.*
import com.umay.pdfreader.data.*

import com.umay.pdfreader.weather.*
import com.umay.pdfreader.prayer.*
import com.umay.pdfreader.vault.*
import com.umay.pdfreader.shelf.*
import com.umay.pdfreader.ai.*
import com.umay.pdfreader.tts.*
import com.umay.pdfreader.*

import android.content.Context
import com.umay.pdfreader.data.AnalyticsStore
import com.umay.pdfreader.domain.repository.ReadingStatsRepository

/**
 * v5.2 — ReadingStatsRepository uygulaması: AnalyticsStore ince sarmalayıcısı.
 */
class ReadingStatsRepositoryImpl : ReadingStatsRepository {

    override fun minutesOn(ctx: Context, day: String): Int =
        AnalyticsStore.minutesOn(ctx, day)

    override fun addMinutes(ctx: Context, minutes: Int) =
        AnalyticsStore.addMinutes(ctx, minutes)

    override fun lastDays(ctx: Context, n: Int): List<Pair<String, Int>> =
        AnalyticsStore.lastDays(ctx, n)

    override fun totalMinutes(ctx: Context): Int =
        AnalyticsStore.totalMinutes(ctx)
}
