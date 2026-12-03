# Rush Hour NxM – egyszerű, magyar nyelvű Java játék

Programozási technológiák beadandó. Kétszemélyes változat: ember (A) és számítógép (B).

## Indítás IntelliJ IDEA-ban

1. Csomagold ki a ZIP-et, és nyisd meg a `RushHour_Egyszeru` mappát (Open).
2. A Project SDK legyen Java 21. A `pom.xml` fájlt Maven projektként töltsd be.
3. Nyisd meg a `src/main/java/rushhour/Main.java` fájlt, és kattints a main melletti zöld nyílra.
4. Add meg a neved, majd írd be a parancsokat a Run konzolba. Ha az ékezetek hibásan jelennek meg, állíts UTF-8 kódolást az IntelliJ-ben.

Terminálból, telepített Maven és Java 21 mellett:

```
mvn clean install
java -jar target/rushhour-egyszeru-1.0-jar-with-dependencies.jar
```

Az első Maven-futtatás internetkapcsolatot igényelhet.

## Játék

Az A autó jobbra, a B balra szeretne kijutni. Mindkét játékos bármelyik járművet mozgathatja. A pozitív szám jobbra vagy lefelé, a negatív balra vagy felfelé mozgat. Az ember után a gép automatikusan lép. Ha a céljármű a saját kijáratán túlra csúszik (az utolsó pályamező elhagyása felé még egy lépés), tulajdonosa nyer. Nem elég elérni a pálya szélét. A nyertes autót a konzol már nem rajzolja ki. Ha nincs szabályos lépés, döntetlen.

| Parancs | Jelentés |
|---|---|
| `lepes A 2` | A autó jobbra két mezőt |
| `lepes C -1` | C autó felfelé egy mezőt |
| `palya` | A tábla kiírása |
| `mentes sajat.txt` | Pálya mentése |
| `betoltes sajat.txt` | Pálya betöltése |
| `ranglista` | Győzelmek száma |
| `uj` | Új alapértelmezett játék |
| `segitseg` | Parancsok listája |
| `kilepes` | Kilépés |

A parancsnevek ékezettel is működnek. A járműveket A–Z betűk jelölik. Hibás lépés esetén nem változik a tábla, és a gép nem lép.

## Pályafájl

Az első sor a sorok és oszlopok száma. Minden további sor: jel, kezdősor, kezdőoszlop, hossz, irány (V = vízszintes, F = függőleges). A fájlban a koordináták 1-től, a Java kódban 0-tól indulnak. A/B vízszintes, kijáratuk a saját soruk két megfelelő szélén van. A többi jármű iránya tetszőleges. A program alapból a `palya.txt`-t tölti be. Ha hiányzik vagy érvénytelen, a beépített 6×12-es pálya indul. A kurzusleírásban szereplő ellentmondó üres pályás előírás helyett ezt a játszható megoldást választottuk. A mentés a tábla aktuális állását tárolja, az ember következő köre előtt; nem tárol teljes meccselőzményt.

## A kód röviden – védéshez

- `Main`: elindítja a játékot. Nem itt fut a játékmenet.
- `Jatek`: bekéri a nevet, kezeli a köröket, a gép lépését és a győzelmet.
- `Jarmu`, `Lepes`, `Palya`: az adatok. Java recordok, automatikus equals/hashCode/toString metódusokkal. A pálya járműlistája is módosíthatatlan.
- `Jatekszabaly`: ellenőrzi a mozgást, az ütközéseket és a kijáratot. Előbb szabad mezőket számol, csak érvényes lépésnél hoz létre új pályát. A gép először véletlenül választ egy mozgatható járművet (bármelyiket), majd egy szabályos lépést.
- `Konzol`: megjelenítés és súgó.
- `Parancs`, `Parancskezelo`: egyszerű Command minta. A parancs neve alapján keresi meg és futtatja a hozzá tartozó műveletet.
- `PalyaFajl`: szövegfájl olvasása/írása.
- `Ranglista`: JDBC és SQLite; a `ranglista.db` fájl futás közben keletkezik. A játékosok neve és győzelme tárolódik.

MVC-szerű szétválasztás: a modell az adatok és szabályok, a nézet a Konzol, a vezérlő a Jatek és a Parancskezelo. A Command minta a műveleteket önálló, futtatható objektumként kezeli.

## Tesztelés és leadás

`mvn clean install` – fordítás, JUnit 5/Mockito tesztek, futtatható JAR, Checkstyle és JaCoCo. A JaCoCo a `rushhour.logika` csomagra 80% sorlefedettséget ellenőriz, jelentése a `target/site/jacoco/index.html` fájlban található a sikeres futtatás után. A Java 21 fordítóval az üzleti logika, fájlkezelés és konzolos játékmenet kipróbálva. A teljes Maven-build, JUnit/Mockito futás, JaCoCo százalék és JDBC/Logback integráció nem lett helyben ellenőrizve, mert Maven és külső függőségek nem voltak elérhetők. Ezeket leadás előtt futtasd le. A pluszpontos XML/JSON mentés nincs benne. Publikus GitHub repositoryt a hallgatónak kell létrehoznia és feltöltenie; a `.gitignore` mellékelve.
