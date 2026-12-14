package se.froggy.theater.data

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import se.froggy.theater.domain.Seat

interface SeatRepository : JpaRepository<Seat, Long> {

    @Query("select s from Seat s WHERE s.row = :row AND s.num = :num")
    fun findByRowAndNumber(row: Char, num: Int): Seat?
}