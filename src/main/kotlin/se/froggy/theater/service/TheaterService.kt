package se.froggy.theater.service

import org.springframework.stereotype.Service
import se.froggy.theater.data.SeatRepository
import se.froggy.theater.domain.Seat

@Service
class TheaterService(
    private val seatRepository: SeatRepository
) {

    fun createSeats():List<Seat>{
        val seats = mutableListOf<Seat>()
        for (row in 'A'..'O') {
            for (num in 1..36) {
                seats.add(Seat(row, num, getPrice(row, num), getDescription(row, num)))

            }
        }
        return seats
    }


    fun find(row: Char, num: Int): Seat? {
        val foundSeat = seatRepository.findByRowAndNumber(row, num)
        return foundSeat
    }

    private fun getPrice(row: Char, num: Int): Double {
        return when {
            row >= 'N' -> 14.50
            num !in 4..<34 -> 16.50
            row == 'A' -> 21.0
            else -> 18.0
        }
    }

    private fun getDescription(row: Char, num: Int): String {
        return when {
            row == 'O' -> "Back Row"
            row == 'N' -> "Cheaper Seat"
            num !in 4..<34 -> "Restricted View"
            row <= 'B' -> "Best View"
            else -> "Standard Seat"
        }
    }


}