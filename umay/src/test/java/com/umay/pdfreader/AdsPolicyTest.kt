package com.umay.pdfreader

import com.umay.pdfreader.*
import com.umay.pdfreader.core.*
import com.umay.pdfreader.data.*

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** v58 (11.5) — banner/ödüllü yerleşim kuralları. */
class AdsPolicyTest {

    @Test fun banner_only_home() {
        assertTrue(AdsPolicy.bannerAllowed("home"))
        assertFalse(AdsPolicy.bannerAllowed("reader"))
        assertFalse(AdsPolicy.bannerAllowed("chat"))
        assertFalse(AdsPolicy.bannerAllowed("vault"))
        assertFalse(AdsPolicy.bannerAllowed("settings"))
        assertFalse(AdsPolicy.bannerAllowed("tv"))
    }

    @Test fun rewarded_ai_screens() {
        assertTrue(AdsPolicy.rewardedAllowed("home"))
        assertTrue(AdsPolicy.rewardedAllowed("chat"))
        assertTrue(AdsPolicy.rewardedAllowed("reader"))
        assertFalse(AdsPolicy.rewardedAllowed("vault"))
        assertFalse(AdsPolicy.rewardedAllowed("settings"))
    }

    @Test fun show_requires_three_conditions() {
        assertTrue(AdsPolicy.canShow(true, true, true))
        assertFalse(AdsPolicy.canShow(false, true, true))
        assertFalse(AdsPolicy.canShow(true, false, true))
        assertFalse(AdsPolicy.canShow(true, true, false))
    }
}
