package com.example.settlement

import java.time.LocalDateTime

data class ParsedSwiftOrder(
    val messageType: String,
    val senderReference: String,
    val isin: String,
    val quantity: String,
    val settlementDate: String,
    val safekeepingAccount: String,
    val placeOfSettlement: String,
    val direction: String,
    val rawMessage: String
)

data class Booking(
    val bookingId: String,
    val bookedAt: LocalDateTime,
    val order: ParsedSwiftOrder,
    val confirmationMessageType: String,
    val confirmationMessage: String
)

data class BookingResponse(
    val bookingId: String,
    val status: String,
    val confirmationMessageType: String,
    val confirmationMessage: String,
    val bookedAt: LocalDateTime
)
