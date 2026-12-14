package se.froggy.theater.control

import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.ui.set
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.client.HttpClientErrorException
import se.froggy.theater.bean.CheckAvailabilityBackingBean
import se.froggy.theater.data.SeatRepository
import se.froggy.theater.domain.Seat
import se.froggy.theater.service.BookingService
import se.froggy.theater.service.TheaterService

@Controller
class MainController(
    private val theaterService: TheaterService,
    private val bookingService: BookingService,
    private val seatRepository: SeatRepository
) {

    @GetMapping("/bootstrap")
    fun createInitialData(): String {
        val savedSeats: Set<String> = seatRepository.findAll().map { "${it.row}${it.num}" }.toSet()
        val allSeats: List<Seat> = theaterService.createSeats()

        // Prevents the same seat from being persisted twice
        val seatsToSave = allSeats.filter { !savedSeats.contains("${it.row}${it.num}") }

        seatRepository.saveAll(seatsToSave)

        return "redirect:/"
    }

    @GetMapping
    fun homePage(m: Model): String {
        val bean = CheckAvailabilityBackingBean()
        m["bean"] = bean
        return "SeatBooking"
    }

    @PostMapping("/checkAvailability")
    fun checkAvailability(model: Model, @ModelAttribute data: CheckAvailabilityBackingBean): String {
        val row = data.selectedSeatRow;
        val number = data.selectedSeatNum

        val foundSeat = theaterService.find(row, number)

        if (foundSeat == null) {
            data.result = "No seat found for $row - $number"
        } else {
            val seatIsAvailable = bookingService.isSeatFree(foundSeat)
            data.result = if (seatIsAvailable) "$foundSeat is available" else "$foundSeat is not available"
        }

        model["bean"] = data
        return "SeatBooking"
    }


}