# Sort Lab · Portfolio: Sortering

Java-projekt med Bubble Sort, Merge Sort, Quick Sort og Heap Sort på samme
webshopdatasæt. Swing-appen viser algoritmernes faktiske trin, og den skriftlige
besvarelse forklarer resultater, kompleksitet og stabilitet.

Start med [besvarelsen](docs/besvarelse.md). [Opgaven](docs/opgave.md) er hentet
fra underviserens E26-repository den 26. november 2026, ved commit
[`8d64149`](https://codeberg.org/signekongsgaard/AvanceretProgrammeringE26/src/commit/8d64149e729ab7e94e3408ccc448bd39eab8bdd7/portfolio_exercises/searchandsort/sorting.md).
Alle fire obligatoriske dele er med, inklusive alternativ pivotstrategi.

## Kør projektet

Du skal have en JDK fra version 17. Der er ingen eksterne biblioteker.
Kør fra projektmappen:

```bash
./run.sh
```

Åbn alternativt `pom.xml` i IntelliJ og kør `sorting.Main`. På Windows bruges
IntelliJ eller Maven; `run.sh` er beregnet til macOS/Linux. Med Maven:

```bash
mvn compile
java -Xss16m -cp target/classes sorting.Main
```

## Brug appen

Vælg algoritme og input: **Tilfældig**, **Sorteret** eller **Omvendt**.
Valgene ændrer rækkefølgen, mens varer og priser er de samme. Begge Quick Sort-valg
bruger Lomuto; forskellen er valget af pivot.

- **Step** går ét registreret trin frem. **Tilbage** går tilbage.
- **Play/Pause** afspiller trinene med den valgte hastighed.
- **Reset** viser starten af den valgte kørsel. **Til slut** viser resultatet.
- Skyderen kan flyttes direkte til et bestemt trin.
- **Lille eksempel** vælger fem af varerne til en gennemgang i hånden.

Gul viser en sammenligning eller flytning, lilla viser pivot, og grøn viser en
endelig plads. Navn og `#id` skelner varer med samme pris. Merge Sort har desuden
en separat kilde til fletningen, så overskrivning af output ikke forveksles med
tabte varer. Heap Sort viser samme `#id` og indeks i arrayet og i træet.

Appen registrerer hele kørslen ved valg af input. Knapperne afspiller disse
snapshots; de målte tællinger kommer fra algoritmerne, ikke fra animationens tid.

## Kontroller og resultater

```bash
./run.sh --check
./run.sh --report
./run.sh --trace MERGE
```

`--check` sammenligner med Javas sortering, kontrollerer objekter og stabilitet,
afprøver kanttilfælde og gennemgår alle 1.093 prisfølger af længde 0–6 med priserne
0, 1 og 2. Desuden kontrolleres heap- og partitioneringsinvarianter, trace-data og
Swing-knapper. Kontrollerne kører uden en skærm og gemmer billeder under
`target/previews/` til visuel kontrol. **Maven compile/test alene kører ikke denne
kontrolklasse; brug `./run.sh --check` eller kør `sorting.SortChecks.main()`.**

`--report` genskaber [resultater.md](results/resultater.md) og
[counts.csv](results/counts.csv) med 60 kørsler. Der måles operationer, ikke tid.
Hver algoritme får et frisk array med identisk input. De store forsøg har
1.000, 2.000 og 4.000 varer med unikke priser. Animationen er slået fra her.

Gem eventuelt en ny kørsel separat:

```bash
./run.sh --report results/ny-koersel
```

`--trace` kan bruge `BUBBLE`, `MERGE`, `QUICK_LAST`, `QUICK_RANDOM` eller `HEAP`.
Den viser det samme tilfældige webshopdatasæt som appen.

Scriptet bruger `-Xss16m`, fordi Quick Sort med sidste pivot bevidst beholder de
to rekursive kald fra undervisningen. 4.000 sorterede varer giver næsten 4.000
aktive kald; en mindre JVM-stak kan løbe tør. Brug samme VM-indstilling i IntelliJ,
hvis du kører de store forsøg derfra.

## Filer

| Fil | Indhold |
|---|---|
| [docs/besvarelse.md](docs/besvarelse.md) | Forklaringer, resultater og præsentationsguide |
| [docs/opgave.md](docs/opgave.md) | Den hentede opgavebeskrivelse |
| [Product.java](src/main/java/sorting/Product.java) | Navn, identitet og pris i hele kroner |
| [Datasets.java](src/main/java/sorting/Datasets.java) | Fælles data og reproducerbare rækkefølger |
| [Sorts.java](src/main/java/sorting/Sorts.java) | Alle algoritmer, tællinger og immutable snapshots |
| [Analysis.java](src/main/java/sorting/Analysis.java) | Sorterings-, objekt- og stabilitetskontrol |
| [Report.java](src/main/java/sorting/Report.java) | Generering af tabeller og CSV |
| [SortLabPanel.java](src/main/java/sorting/ui/SortLabPanel.java) | Valg, afspilning, forklaringer og hændelseslog |
| [SortCanvas.java](src/main/java/sorting/ui/SortCanvas.java) | Søjler, flettekilde, partitioner og heap-træ |
| [SortChecks.java](src/test/java/sorting/SortChecks.java) | Algoritme- og Swing-kontroller |

Valideret den 26. november 2026 med OpenJDK 25 på macOS/aarch64.
Koden kompileres med `--release 17`.
