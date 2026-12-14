package com.umay.pdfreader

import com.umay.pdfreader.*
import com.umay.pdfreader.core.*
import com.umay.pdfreader.data.*

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** v58 (11.5) — banner/ödüllü yerleşim kuralları. */
class AdsPolicyTest {

    @Test fun banner_only_top_level_screens() {
        assertTrue(AdsPolicy.bannerAllowed("home"))
        assertTrue(AdsPolicy.bannerAllowed("courses"))
        assertTrue(AdsPolicy.bannerAllowed("settings"))
        assertFalse(AdsPolicy.bannerAllowed("reader"))
        assertFalse(AdsPolicy.bannerAllowed("chat"))
        assertFalse(AdsPolicy.bannerAllowed("vault"))
        assertFalse(AdsPolicy.bannerAllowed("tv"))
        assertFalse(AdsPolicy.bannerAllowed("scanner"))
    }

    @Test fun rewarded_ai_screens() {
        assertTrue(AdsPolicy.rewardedAllowed("home"))
        assertTrue(AdsPolicy.rewardedAllowed("chat"))
        assertTrue(AdsPolicy.rewardedAllowed("reader"))
        assertFalse(AdsPolicy.rewardedAllowed("vault"))
        assertFalse(AdsPolicy.rewardedAllowed("settings"))
    }

    @Test fun interstitial_only_heavy_jobs() {
        assertTrue(AdsPolicy.interstitialAllowed("home"))
        assertTrue(AdsPolicy.interstitialAllowed("scanner"))
        assertFalse(AdsPolicy.interstitialAllowed("reader"))
        assertFalse(AdsPolicy.interstitialAllowed("chat"))
    }

    @Test fun show_requires_three_conditions() {
        assertTrue(AdsPolicy.canShow(true, true, true))
        assertFalse(AdsPolicy.canShow(false, true, true))
        assertFalse(AdsPolicy.canShow(true, false, true))
        assertFalse(AdsPolicy.canShow(true, true, false))
    }
}
