package com.example.settlement

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class SettlementServiceTest {
    private val parser = SwiftParsingService()
    private val service = SettlementService(parser)

    @Test
    fun `books mt540 and returns mt544 confirmation`() {
        val swift = """
            {1:F01CLIENTBICXXXX0000000000}
            {2:I540SETTLBANKXXXXN}
            {4:
            :20:REF-1
            :35B:ISIN US0378331005
            :36B::SETT//UNIT/100
            :98A::SETT//20261231
            :97A::SAFE//ACC-01
            :95P::PSET//DTCYUS33
            -}
        """.trimIndent()

        val booking = service.book(swift)

        assertEquals("BOOKED", booking.status)
        assertEquals("MT544", booking.confirmationMessageType)
    }
}
