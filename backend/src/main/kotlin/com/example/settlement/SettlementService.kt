package com.example.settlement

import org.springframework.stereotype.Service
import java.time.LocalDateTime
import java.util.UUID
import java.util.concurrent.CopyOnWriteArrayList

@Service
class SettlementService(
    private val swiftParsingService: SwiftParsingService
) {
    private val bookings = CopyOnWriteArrayList<Booking>()

    fun book(rawSwiftMessage: String): BookingResponse {
        val parsed = swiftParsingService.parse(rawSwiftMessage)
        val bookingId = UUID.randomUUID().toString()
        val confirmationType = confirmationType(parsed.messageType)
        val confirmation = buildConfirmationMessage(parsed, confirmationType, bookingId)

        val booking = Booking(
            bookingId = bookingId,
            bookedAt = LocalDateTime.now(),
            order = parsed,
            confirmationMessageType = confirmationType,
            confirmationMessage = confirmation
        )
        bookings += booking

        return BookingResponse(
            bookingId = booking.bookingId,
            status = "BOOKED",
            confirmationMessageType = booking.confirmationMessageType,
            confirmationMessage = booking.confirmationMessage,
            bookedAt = booking.bookedAt
        )
    }

    fun listBookings(): List<Booking> = bookings.sortedByDescending { it.bookedAt }

    private fun confirmationType(orderType: String): String = when (orderType) {
        "MT540" -> "MT544"
        "MT541" -> "MT545"
        "MT542" -> "MT546"
        else -> "MT547"
    }

    private fun buildConfirmationMessage(order: ParsedSwiftOrder, confirmationType: String, bookingId: String): String {
        val mt = confirmationType.removePrefix("MT")
        return """
            {1:F01SETTLBANKXXXX0000000000}
            {2:I${mt}CLIENTBICXXXXN}
            {4:
            :20:${order.senderReference}
            :21:$bookingId
            :22F::SETR//SETT
            :35B:ISIN ${order.isin}
            :36B::SETT//UNIT/${order.quantity}
            :98A::ESET//${order.settlementDate}
            :97A::SAFE//${order.safekeepingAccount}
            :95P::PSET//${order.placeOfSettlement}
            :25D::SETT//SETT
            -}
        """.trimIndent()
    }
}
