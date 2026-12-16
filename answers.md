# Del 1: Kotlin och Spring Boot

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
    var id: String = "$row$num" // A nice deterministic primary key

    override fun toString(): String = "Seat $row-$num $$price ($description)"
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

# Del 2: Kotlin JPA övningar

## 1. Seat och SeatRepository
- Förklara rollen av Seat-entiteten och SeatRepository i applikationen. Hur interagerar de med Hibernate?
- Beskriv hur de samverkar med Hibernate och databasen.

`Seat` är ett `@Entity` objekt som sparas i databasen. Istället för att spara alla platser i minnet i en lista, så kan man spara den i en databas, och då behöver man mappa klassen till en databastabell.

`SeatRepository` är interfacet som tillåter en att skapa databasfrågor för att läsa och skriva till databasen.

Man kan använda de frågor som är inbyggda, som `findAll()` eller skriva egna, antingen genom metodnamn eller med `@Query`. Eftersom SeatRepository är ett interface betyder det av själva implementationen av databasfrågorna från Kotlin till databasen är skött av Spring.

Detta är allt jag behöver skriva för att få fungerande ORM i applikationen. Spring själv hanterar kommunikation med den egentliga databasen, så inga större ändringar i koden skulle behövas om jag bytte från H2 till t.ex Postgres eller SQLite.

## 2. Nullsäkerhet i Kotlin och JPA
Hur fungerar null-säkerhet i Kotlin? Förklara särskilt:
- Skillnaden mellan en nullable och en non-nullable variabel.
- Varför ett databasgenererat ID kan behöva vara nullable i en JPA-entitet.
- Hur man kan hantera ett värde som eventuellt är null.

Null-säkerhet hanteras mycket likt TypeScript, där null är ett värde som måste deklareras, och därmed måste hanteras.

Om jag skriver `var name:String = "Bob"` så har jag null-säkerhet eftersom `name` aldrig får bli null. Kompilatorn skulle inte tillåta det. Jag måste markera variabeln med typen `String?` för att tillåta null som värde.

Med `String?` så måste jag alltid hantera null innan jag gör några operationer på variabeln som inte stödjer null.

T.ex
```
fun stringContainsA(name: String?):Boolean {
    return name.contains("A") <--- kompilatorn kommer inte tillåta detta.
}

fun stringContainsA(name: String?):Boolean {
    return name?.contains("A") ?: false <--- Nu fungerar det
}
```
Skulle funktionen inte stödja null-värden kan man inte skicka en `String?` till den

```
fun stringContainsA(name: String):Boolean {
    return name.contains("A")
}

val name:String? = null
stringContainsA(name) <--- Kompilatorn tillåter inte detta
```

På så sätt tvingar kotlin-kompilatorn dig att göra rätt. Med Java så tvingas man inte skriva null-säker kod, vilket är varför *NullPointerException* är så vanligt.

### Varför ett databasgenererat ID kan behöva vara nullable i en JPA-entitet.

Detta behövs om ID:et genereras först när objektet sparas i databasen, inte när objektet instansieras.

`val seat = Seat(row='A' ...) <--- seat.id är just nu null`

`seatRepository.save(seat) <--- Nu har seat ett ID`

Dvs att ID måste vara mutable med null som startvärde.

Om ID:et skapas vid instansiering så behöver det inte vara null.

## 3. Skapa initial data

*Vad gör funktionen createInitialData() i MainController?*

### Varifrån kommer informationen om platserna?

Den kommer från `theaterService.createSeats()` där alla platser sparas i en lista och returneras.

### Vad gör seatRepository.saveAll()?

Den tar en `Collection` och sparar alla element i databasen. Om ett element redan finns, så uppdateras den raden istället.

### Hur sparas informationen i databasen?

Alla 540 platser sparas med `saveAll()`. Eftersom primärnyckeln är `"$row$num"` så slipper man få dubbletter.

### Vad händer när funktionen anropar homePage(model)?

I min funktion så kör jag en enkel `redirect` till `/` vilket anropar homePage och skickar användaren till **SeatBooking.html**

## 4. Hämta platser från databasen

### Skriv ett exempel på en metod i SeatRepository som hämtar alla platser i en viss rad, till exempel rad A

`fun findAllByRow(row: Char): Set<Seat>`

### Förklara hur Spring Data JPA vet vilken fråga som ska köras utifrån metodens namn

~~Magi~~ Genom att se på metodnamnen efter nyckelord, variabelnamn och returvärden, så kan Spring Data lista ut vad det är för databasfråga som görs.

`findAllByRowOrderByNum(row: Char): List<Seat>`

Här används nyckelorden `Find`, `All` `OrderBy`, tillsammans med värden `Row` och `Num` med returtypen `List<Seat>`

Då letar Spring Data JPA efter alla platser där row matchar indatan, sorterad efter platssiffra.

Den stora nackdelen är att dessa metodnamn kan bli långa, eller att man skriver fel utan att få varning.

Då är custom query bättre.

# 5. Vanlig klass eller data class?
*I JPA-övningen använder vi en vanlig Kotlin-klass för Seat i stället för en data class.*

*Förklara varför en vanlig klass ofta är ett bättre val för JPA-entiteter.*

*Nämn minst två egenskaper hos Kotlin data class som kan skapa problem när klassen används som en JPA-entitet.*

`data class` är en read-only class likt Javas `record`.

Dessa klasser är gjorda för att lagra data, inte representera föränderliga entiteter i en databas.

T.ex skulle databas-genererade ID:n inte fungera eftersom dessa måste vara föränderliga och satta till null som startvärde.

Alla andra värden skulle också vara oföränderliga, så om man har en `User` data class, med användarnamn, epost och lösenord, skulle det inte gå att ändra något av dessa egenskaper.

`data class` är lämpade för DTO som skapas, skickas, sedan slängs bort från minnet.

# 6. Databasgenererade ID:n
I Seat-entiteten används @Id och @GeneratedValue.

Förklara:
1. Vad dessa annoteringar gör.
2. När ID:t får sitt värde.
3. Varför ID-fältet kan deklareras som Long? och få startvärdet null.

Jag ändrade så att primär nycklen är en kombination av rad och nummer för att undvika dubbletter.
```
@Id
var id: String = "$row$num"
```

Med `@GeneratedValue` skulle varje besök till `/bootstrap` skapa 520 till sittplatser.

Annars förklaras det såhär:

- `@Id` berättar för databasen vad primärnyckeln ska vara.
- `@GeneratedValue` Säger åt databasen att generera en nyckel själv
- Det deklareras som Long? med startvärde null eftersom det är databasen som ska generera nyckeln, vilket först händer när vi kör `seatRepository.save(newSeat)`, innan dess ska det inte finnas något id.
