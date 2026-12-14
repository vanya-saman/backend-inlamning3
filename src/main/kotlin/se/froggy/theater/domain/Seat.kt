package se.froggy.theater.domain

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id

@Entity
class Seat(
    @Column(name = "seat_row")
    var row: Char,
    var num: Int,
    var price: Double,
    var description: String
) {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null

    override fun toString(): String = "Seat $row-$num $$price ($description)"
}