# Rush Hour – parancssoros játék

Programozási technológiák beadandó (Nyíregyházi Egyetem, 2026). Kétszemélyes Rush Hour Javában:
az ember (A autó) a jobb szélre, a gép (B autó) a bal szélre próbál kijutni.

## Futtatás

```
mvn clean install
java -jar target/rush-hour-1.0.0-jar-with-dependencies.jar
```

Induláskor a program a `palya.txt` fájlt tölti be, ha az létezik. Ha nincs, a beégetett alap pálya indul.
A győzelmek a `rushhour.mv.db` H2 adatbázisba kerülnek.

## Parancsok

| Parancs | Jelentés |
| --- | --- |
| `A j 2` | az A járművet 2 mezővel jobbra csúsztatja (irány: j, b, f, l) |
| `ment <fájl>` | a pálya mentése szövegfájlba |
| `betolt <fájl>` | pálya betöltése szövegfájlból |
| `pontok` | high score táblázat |
| `sugo` | súgó |
| `kilep` | kilépés |

## Pályafájl

Minden sor a tábla egy sora: `.` az üres mező, az azonos betűk egy járművet alkotnak.
Kötelező az `A` és a `B` céljármű.

```
EEE......F..
.....C...FI.
..AA.CD...I.
.G...CD.BB..
.G....D.....
.G....HHH...
```
