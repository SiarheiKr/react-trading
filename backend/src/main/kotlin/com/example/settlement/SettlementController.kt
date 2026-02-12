package com.example.settlement

import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/settlements")
class SettlementController(
    private val settlementService: SettlementService
) {
    @PostMapping("/swift", consumes = [MediaType.TEXT_PLAIN_VALUE])
    fun processSwiftMessage(@RequestBody swiftMessage: String): BookingResponse {
        return settlementService.book(swiftMessage)
    }

    @GetMapping
    fun getBookings(): List<Booking> = settlementService.listBookings()
}
