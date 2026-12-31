package com.example.core

/**
 * Rule tier that successfully extracted an OTP code.
 */
enum class OtpRule(val shortLabel: String, val displayLabel: String) {
    RULE_1_SPLIT_PREFIX("Rule 1", "Split Prefix + Dash"),
    RULE_2_HYPHENATED("Rule 2", "Hyphenated Code"),
    RULE_3_CONTIGUOUS("Rule 3", "Contiguous Digits"),
}

/**
 * Detailed outcome from evaluating an SMS body through the Smart OTP Extraction Engine.
 */
data class OtpExtractionResult(
    val extractedCode: String? = null,
    val matchedRule: OtpRule? = null,
    val matchedKeyword: String? = null,
    val rawMatch: String? = null,
    val discardedPrefix: String? = null,
    val strippedSenderDigits: Boolean = false,
    val blockedReason: String? = null,
    val maskedPreview: String = "",
) {
    val isMatch: Boolean get() = !extractedCode.isNullOrEmpty() && matchedRule != null
}

/**
 * Context-aware, pure-Kotlin SMS OTP extraction engine.
 *
 * Strictly evaluates message body text only and never parses sender addresses or titles.
 */
object OtpExtractor {

    private val KEYWORD_GATE_REGEX = Regex(
        pattern = """\b(code|passcode|otp|verification|verify|security|pin|one[- ]time|password|2fa)\b""",
        option = RegexOption.IGNORE_CASE,
    )

    private val PRIORITY_PHRASE_REGEX = Regex(
        pattern = """\b(passcode\s+is|code\s+is|otp\s+is|pin\s+is|code\s*:|otp\s*:|passcode\s*:)""",
        option = RegexOption.IGNORE_CASE,
    )

    // Rule 1: Split Prefix + Dash formats (e.g., OHID "Your passcode is 8462 -- 144464")
    private val RULE_1_SPLIT_PREFIX_REGEX = Regex(
        pattern = """\b(\d{4})\s*[-–—]{1,2}\s*(\d{4,8})\b""",
    )

    // Rule 2: Hyphenated codes (e.g., Cash App "Code: 313-889" or "Code: 4829-1034")
    private val RULE_2_HYPHEN_3_3_REGEX = Regex("""\b(\d{3})-(\d{3})\b""")
    private val RULE_2_HYPHEN_4_4_REGEX = Regex("""\b(\d{4})-(\d{4})\b""")

    // Rule 3: Standard contiguous numeric codes (4 to 8 digits)
    private val RULE_3_CONTIGUOUS_REGEX = Regex("""\b(\d{4,8})\b""")

    private val WHITESPACE_REGEX = Regex("""\s+""")

    fun extract(
        rawBody: String,
        ignoreShortCodesInBody: Boolean = true,
        senderShortCode: String? = null,
    ): OtpExtractionResult {
        val trimmed = rawBody.trim()
        if (trimmed.isEmpty()) {
            return OtpExtractionResult(
                blockedReason = "Empty message body",
                maskedPreview = "",
            )
        }

        val normalizedSender = senderShortCode
            ?.filter(Char::isDigit)
            ?.takeIf { it.length >= 3 }

        val maskedPreview = maskPreview(trimmed)

        // Step 1: Keyword gate check
        val keywordMatch = KEYWORD_GATE_REGEX.find(trimmed)
            ?: return OtpExtractionResult(
                blockedReason = "No OTP intent keyword found",
                maskedPreview = maskedPreview,
            )

        // Step 2: Optional sender short-code stripping inside body
        var workingBody = trimmed
        var strippedSender = false
        if (ignoreShortCodesInBody && normalizedSender != null) {
            val senderRegex = Regex("""\b${Regex.escape(normalizedSender)}\b""")
            if (senderRegex.containsMatchIn(workingBody)) {
                workingBody = senderRegex.replace(workingBody, " ")
                strippedSender = true
            }
        }

        fun isAllowedCandidate(code: String): Boolean {
            if (code.isEmpty()) return false
            if (ignoreShortCodesInBody && normalizedSender != null && code == normalizedSender) {
                return false
            }
            return true
        }

        // Compute anchor positions for proximity tie-breaking
        val priorityAnchors = PRIORITY_PHRASE_REGEX.findAll(workingBody)
            .map { it.range.last }
            .toList()
        val keywordAnchors = if (priorityAnchors.isNotEmpty()) {
            priorityAnchors
        } else {
            KEYWORD_GATE_REGEX.findAll(workingBody)
                .map { it.range.last }
                .toList()
        }

        fun minDistanceToAnchor(matchRange: IntRange): Int {
            if (keywordAnchors.isEmpty()) return 0
            return keywordAnchors.minOf { anchor ->
                when {
                    anchor < matchRange.first -> matchRange.first - anchor
                    anchor > matchRange.last -> anchor - matchRange.last
                    else -> 0
                }
            }
        }

        // Rule 1: Split Prefix + Dash formats -> keep capture group 2 (the OTP), discard prefix
        val rule1Match = RULE_1_SPLIT_PREFIX_REGEX.findAll(workingBody)
            .filter { isAllowedCandidate(it.groupValues[2]) }
            .minByOrNull { minDistanceToAnchor(it.range) }

        if (rule1Match != null) {
            val prefix = rule1Match.groupValues[1]
            val code = rule1Match.groupValues[2]
            return OtpExtractionResult(
                extractedCode = code,
                matchedRule = OtpRule.RULE_1_SPLIT_PREFIX,
                matchedKeyword = keywordMatch.value,
                rawMatch = rule1Match.value,
                discardedPrefix = prefix,
                strippedSenderDigits = strippedSender,
                maskedPreview = maskedPreview,
            )
        }

        // Rule 2: Hyphenated codes (3-3 or 4-4) -> strip hyphen by concatenating groups
        val rule2Candidates = buildList {
            RULE_2_HYPHEN_3_3_REGEX.findAll(workingBody).forEach { add(it) }
            RULE_2_HYPHEN_4_4_REGEX.findAll(workingBody).forEach { add(it) }
        }
            .map { match -> match to (match.groupValues[1] + match.groupValues[2]) }
            .filter { (_, code) -> isAllowedCandidate(code) }

        val bestRule2 = rule2Candidates.minWithOrNull(
            compareBy<Pair<MatchResult, String>>(
                { (_, code) -> if (code.length == 6) 0 else 1 },
                { (match, _) -> minDistanceToAnchor(match.range) },
                { (match, _) -> match.range.first },
            ),
        )

        if (bestRule2 != null) {
            return OtpExtractionResult(
                extractedCode = bestRule2.second,
                matchedRule = OtpRule.RULE_2_HYPHENATED,
                matchedKeyword = keywordMatch.value,
                rawMatch = bestRule2.first.value,
                strippedSenderDigits = strippedSender,
                maskedPreview = maskedPreview,
            )
        }

        // Rule 3: Standard contiguous 4-8 digit codes (prefer 6-digit, then closest to keyword)
        val bestRule3 = RULE_3_CONTIGUOUS_REGEX.findAll(workingBody)
            .filter { isAllowedCandidate(it.groupValues[1]) }
            .minWithOrNull(
                compareBy<MatchResult>(
                    { if (it.groupValues[1].length == 6) 0 else 1 },
                    { minDistanceToAnchor(it.range) },
                    { it.range.first },
                ),
            )

        if (bestRule3 != null) {
            return OtpExtractionResult(
                extractedCode = bestRule3.groupValues[1],
                matchedRule = OtpRule.RULE_3_CONTIGUOUS,
                matchedKeyword = keywordMatch.value,
                rawMatch = bestRule3.value,
                strippedSenderDigits = strippedSender,
                maskedPreview = maskedPreview,
            )
        }

        val blockedMessage = if (strippedSender) {
            "Only sender short-code digits remained"
        } else {
            "No 4–8 digit OTP found after keyword gate"
        }

        return OtpExtractionResult(
            matchedKeyword = keywordMatch.value,
            strippedSenderDigits = strippedSender,
            blockedReason = blockedMessage,
            maskedPreview = maskedPreview,
        )
    }

    /**
     * Masks all digits in the message preview so sensitive codes aren't exposed twice in history.
     */
    fun maskPreview(body: String, maxChars: Int = 76): String {
        val collapsed = body.trim().replace(WHITESPACE_REGEX, " ")
        val masked = buildString(collapsed.length) {
            for (ch in collapsed) {
                append(if (ch.isDigit()) '•' else ch)
            }
        }
        return if (masked.length > maxChars) {
            masked.take(maxChars - 1).trimEnd() + "…"
        } else {
            masked
        }
    }
}
