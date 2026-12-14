## Förklara syftet med MainController i applikationen. 
 *Beskriv hur controllern samverkar med:*
- *Modellen (Model).*
- *Vyn (Thymeleaf).*
- *TheaterService och BookingService.*

MainController är ingångspunkten till applikationen utifrån. Det är APIet som tillåter en webbläsare eller annat program att göra förfrågan liksom GET, POST, PUT, DELETE, och få ett respons från applikationen. I detta fallet är det en HTML sida.

MainController använder en **Model** för att skapa dynamisk data vid sin respons. Modellen innehåller nyckel-värde par där i vårt fall nyckeln **bean** har en instans av **CheckAvailabilityBackingBean** som värde.

I detta program så innehåller **CheckAvailabilityBackingBean** både information från klienten och servern. Klienten skickar en sådan böna genom POST, vilket då applikationen analyserar, och skickar ett svar genom att skicka tillbaka samma böna med en ändrad `result: String`.

Detta tillåter sökningen och resultatet att visas på samma sida.

### förkortad exempel:
```
@ModelAttribute data: CheckAvailabilityBackingBean
val seat = theaterService.find(data.row, data.number)

if (bookingService.isSeatFree(seat)){
    data.result = "$seat is available"
} else {
    data.result = "$seat is not available"
}

model["bean"] = data
```

Thymeleaf kan då använda denna model (`th:object="${bean}"`) för att bygga upp en dynamisk HTML sida som sedan skickas till klienten. Klienten behöver inte thymeleaf på sin maskin, utan all rendering händer hos servern. Klienten får en helt vanligt, färdigbyggd HTML sida.

Serviceklasserna används för att abstrahera bort implementationen av de olika funktionerna från mainController. TheaterService.find() i detta fallet hämtar säten från en databas, men det behöver inte MainController bry sig om. Den skulle lika gärna kunna hämta det från minnet och det skulle inte behöva ändras något i MainController. Det tillåter MainController att fokusera på vad klienten behöver, utan att syssla med implementation.

Det som händer när formuläret är skickat:

- `fun CheckAvailability` får en `CheckAvailabilityBackingBean` med rad och siffra på platsen klienten vill ha.
- Den frågar `TheaterService` efter platsen och får ett `Seat` objekt med pris och beskrivning.

- Den kollar om den är tillgänglig med `BookingService`

- Returnerar en model svaret.


## 2. Kotlin jämfört med Java

*Vilka fördelar kan Kotlin erbjuda jämfört med Java när man utvecklar en
Spring Boot-applikation? Beskriv minst tre fördelar och ge exempel på hur
de kan användas i projektet.*

### 1. Null-säkerhet

Den stora fördelen med Kotlin för en större applikation som Spring är null-säkerhet.

I Java kan vilket objekt som helst vara null, och kompilatorn tvingar dig inte att hantera det. Med Kotlin måste man alltid deklarera om en variabel kan vara null, och hantera det innan man gör något som kan producera *NullPointerException*. P.ga detta är det väldigt svårt att få Null-relaterade fel i Kotlin.


```
val name: String? = null
name.uppercase() <--- Kotlin-kompilatorn tillåter inte detta
```

Man kan se till att en plats aldrig får vara null, som tvingar en att hantera om man söker efter en plats som inte existerar.

### 2. Mindre boilerplate

I spring så har man stor användning av Entity-klasser, och dessa är alltid mycket tidskrävande att skriva, speciellt om man inte kan auto-generera dem. Kotlin gör hela processen mer kompakt genom primär-konstruktorn och automatiska getters & setters.

```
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

    override fun toString(): String = 
        "Seat $row-$num $$price ($description)"
}
```
Jag vågar inte skriva detta i Java, eftersom det skulle fylla hela denna dokument.

### 3. Villkorlig hantering av värden som kan vara null.

Om du har en DTO som ska mutera ett visst värde, men det värdet kan vara null, så måste man se till att det värdet inte är null *innan* man gör något.

Kotlin låter dig göra det här med `let`.

Ett exempel är från en annan Spring + Kotlin backend jag skrev, där en omslagsbild kan antingen vara null, eller vara en omslagsbild-DTO


```
return GalleryDto(
    ...
    cover = gallery.cover?.let { cover -> toCoverDto(gallery.id, cover) },
)
```

Om gallery.cover är null, så blir cover också null utan *NullPointerException*.

## 3. Förbättra find()-funktionen

### a. Vilket problem kan uppstå med den ursprungliga implementationen om den efterfrågade platsen inte finns?

I min ursprungliga metod så använde jag `find()` metoden för en lista som returnerar `null` om elementet inte hittas, och därför var returtypen `Seat?`

```
fun find(row: Char, num: Int): Seat?{
    return seats.find { it.row == row && it.number == num }
}
```

Problemet som kan uppstå här är att alla metoder som använder denna metod måste hantera null.

Då kan MainController hantera det på detta vis
```
val foundSeat = theaterService.find(row, number)

if (foundSeat == null) {
    data.result = "No seat found for $row - $number"
} else {
    if (bookingService.isSeatFree(seat)){
        data.result = "$seat is available"
    } else {
        data.result = "$seat is not available"
    }
}
model["bean"] = data
return "SeatBooking"
```



Hade denna metod endast returnerat `Seat` skulle den bli tvungen att kasta ett undantag om den inte hittar elementet, som skulle behöva fångas i MainController.

```
fun find(row: Char, num: Int): Seat {
    return seats.find { it.row == row && it.number == num }
        ?: throw NoSuchElementException("No seat found for row $row, number $num")
}
```

