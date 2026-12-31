package com.example

import com.example.service.OtpPipeline
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class OtpPipelineTest {

    @Before
    fun setUp() {
        OtpPipeline.resetDedupeForTest()
    }

    @Test
    fun dedupe_blocksDuplicateWithinFifteenSeconds() {
        val t0 = 1_000_000L
        assertFalse(OtpPipeline.isDuplicateAndRecord("code:144464", t0))
        assertTrue(OtpPipeline.isDuplicateAndRecord("code:144464", t0 + 14_999L))
    }

    @Test
    fun dedupe_allowsSameCodeAfterFifteenSeconds() {
        val t0 = 1_000_000L
        assertFalse(OtpPipeline.isDuplicateAndRecord("code:144464", t0))
        assertFalse(OtpPipeline.isDuplicateAndRecord("code:144464", t0 + 15_000L))
    }

    @Test
    fun dedupe_allowsDifferentCodesWithinWindow() {
        val t0 = 1_000_000L
        assertFalse(OtpPipeline.isDuplicateAndRecord("code:144464", t0))
        assertFalse(OtpPipeline.isDuplicateAndRecord("code:313889", t0 + 1_000L))
    }
}
