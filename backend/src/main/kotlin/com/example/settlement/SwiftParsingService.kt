package com.example.settlement

import org.springframework.stereotype.Service

@Service
class SwiftParsingService {
    private val supportedMessageTypes = setOf("540", "541", "542", "543")

    fun parse(message: String): ParsedSwiftOrder {
        val normalized = message.trim()
        val type = Regex("\\{2:I(\\d{3})").find(normalized)?.groupValues?.get(1)
            ?: throw IllegalArgumentException("Unable to detect SWIFT message type from block 2")

        if (type !in supportedMessageTypes) {
            throw IllegalArgumentException("Unsupported SWIFT type MT$type. Supported: MT540-MT543")
        }

        val senderRef = tagValue(normalized, "20")
        val isin = tagValue(normalized, "35B").substringAfter("ISIN ").trim()
        val quantity = tagValue(normalized, "36B").substringAfter("UNIT/").trim()
        val settlementDate = tagValue(normalized, "98A").substringAfter("//").trim()
        val safekeeping = tagValue(normalized, "97A").substringAfter("//").trim()
        val place = tagValue(normalized, "95P").substringAfter("//").trim()

        val direction = when (type) {
            "540", "541" -> "RECEIVE"
            else -> "DELIVER"
        }

        return ParsedSwiftOrder(
            messageType = "MT$type",
            senderReference = senderRef,
            isin = isin,
            quantity = quantity,
            settlementDate = settlementDate,
            safekeepingAccount = safekeeping,
            placeOfSettlement = place,
            direction = direction,
            rawMessage = normalized
        )
    }

    private fun tagValue(message: String, tag: String): String {
        val pattern = Regex(":$tag:(.*?)(?=\\n:[0-9A-Z]{2,4}:|\\n-}|-})", setOf(RegexOption.DOT_MATCHES_ALL))
        val value = pattern.find(message)?.groupValues?.get(1)?.trim()
        return value ?: throw IllegalArgumentException("Missing required SWIFT tag :$tag:")
    }
}
