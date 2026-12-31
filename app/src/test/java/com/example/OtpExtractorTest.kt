package com.example

import com.example.core.OtpExtractor
import com.example.core.OtpRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OtpExtractorTest {

    @Test
    fun rule1_extractsOhidSplitPrefixAndDiscardsPrefix() {
        val result = OtpExtractor.extract("Your passcode is 8462 -- 144464")
        assertTrue(result.isMatch)
        assertEquals("144464", result.extractedCode)
        assertEquals(OtpRule.RULE_1_SPLIT_PREFIX, result.matchedRule)
        assertEquals("8462", result.discardedPrefix)
        assertEquals("passcode", result.matchedKeyword?.lowercase())
    }

    @Test
    fun rule1_handlesEnDashAndEmDash() {
        val enDash = OtpExtractor.extract("OHID security code: 1234 – 654321")
        assertEquals("654321", enDash.extractedCode)
        assertEquals(OtpRule.RULE_1_SPLIT_PREFIX, enDash.matchedRule)

        val emDash = OtpExtractor.extract("Your verify code is 9988 — 442211")
        assertEquals("442211", emDash.extractedCode)
        assertEquals(OtpRule.RULE_1_SPLIT_PREFIX, emDash.matchedRule)
    }

    @Test
    fun rule2_extractsCashAppHyphenatedCode() {
        val result = OtpExtractor.extract("Code: 313-889. Never share this code.")
        assertTrue(result.isMatch)
        assertEquals("313889", result.extractedCode)
        assertEquals(OtpRule.RULE_2_HYPHENATED, result.matchedRule)
    }

    @Test
    fun rule3_prefersSixDigitOverFourOrFiveDigit() {
        val result = OtpExtractor.extract("Order 1234 verification code is 742918. Call 55512.")
        assertTrue(result.isMatch)
        assertEquals("742918", result.extractedCode)
        assertEquals(OtpRule.RULE_3_CONTIGUOUS, result.matchedRule)
    }

    @Test
    fun rule3_prefersNumberClosestToKeywordWhenSameLength() {
        val result = OtpExtractor.extract("Ref 112233. Your passcode is 998877 for login.")
        assertTrue(result.isMatch)
        assertEquals("998877", result.extractedCode)
        assertEquals(OtpRule.RULE_3_CONTIGUOUS, result.matchedRule)
    }

    @Test
    fun keywordGate_blocksMessagesWithoutOtpIntent() {
        val result = OtpExtractor.extract("Your package #482910 has shipped from Columbus OH.")
        assertFalse(result.isMatch)
        assertNull(result.extractedCode)
        assertNull(result.matchedRule)
    }

    @Test
    fun keywordGate_doesNotMatchOpinionAsPin() {
        val result = OtpExtractor.extract("Share your opinion on ticket 482910 today.")
        assertFalse(result.isMatch)
    }

    @Test
    fun senderShortCode_isStrippedFromBody() {
        val result = OtpExtractor.extract(
            rawBody = "89652: Your verification code is 89652",
            ignoreShortCodesInBody = true,
            senderShortCode = "89652",
        )
        assertFalse(result.isMatch)
        assertTrue(result.strippedSenderDigits)
    }

    @Test
    fun senderShortCode_keepsActualOtpCode() {
        val result = OtpExtractor.extract(
            rawBody = "899000: Your 2FA code is 482910",
            ignoreShortCodesInBody = true,
            senderShortCode = "899000",
        )
        assertTrue(result.isMatch)
        assertEquals("482910", result.extractedCode)
        assertTrue(result.strippedSenderDigits)
    }

    @Test
    fun maskPreview_masksAllDigits() {
        val masked = OtpExtractor.maskPreview("Your passcode is 8462 -- 144464")
        assertEquals("Your passcode is •••• -- ••••••", masked)
    }

    @Test
    fun emptyInput_returnsNoMatchSafely() {
        val result = OtpExtractor.extract("   ")
        assertFalse(result.isMatch)
        assertNull(result.extractedCode)
    }
}
