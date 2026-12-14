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
import com.umay.pdfreader.data.StreakStore
import com.umay.pdfreader.domain.repository.StreakRepository

/**
 * v5.2 — StreakRepository uygulaması: StreakStore ince sarmalayıcısı.
 */
class StreakRepositoryImpl : StreakRepository {

    override fun recordDay(ctx: Context) = StreakStore.recordDay(ctx)

    override fun currentStreak(ctx: Context): Int = StreakStore.currentStreak(ctx)

    override fun streakText(ctx: Context): String = StreakStore.streakText(ctx)
}
