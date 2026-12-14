package se.froggy.theater.service

import org.springframework.stereotype.Service
import se.froggy.theater.domain.Seat

@Service
class BookingService {

    fun isSeatFree(seat: Seat): Boolean = true
}