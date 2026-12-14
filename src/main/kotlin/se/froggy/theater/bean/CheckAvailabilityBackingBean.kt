package se.froggy.theater.bean

import org.springframework.context.annotation.Bean

class CheckAvailabilityBackingBean{

    val seatNums:IntRange = 1..36
    val seatRows:CharRange = 'A'..'O'
    var selectedSeatNum:Int = 1
    var selectedSeatRow:Char = 'A'
    var result: String = ""
}