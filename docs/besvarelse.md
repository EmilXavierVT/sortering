# Portfolio: Sortering

## Datasæt og metode

Datasættet består af 12 varer fra en webshop. Hver `Product` har et `id`, et navn
og en pris i hele kroner. Der sorteres kun efter pris; navn og id bruges til at
følge objekterne. Alle fire algoritmer får de samme varer i tre rækkefølger:
tilfældig, stigende og faldende.

| Id | Vare | Pris, kr. |
|---:|---|---:|
| 1 | Hoodie | 299 |
| 2 | Kasket | 99 |
| 3 | Jakke | 499 |
| 4 | T-shirt | 149 |
| 5 | Sokker | 49 |
| 6 | Krus | 99 |
| 7 | Rygsæk | 349 |
| 8 | Hue | 149 |
| 9 | Shorts | 199 |
| 10 | Bælte | 199 |
| 11 | Sneakers | 599 |
| 12 | Tote-bag | 99 |

Der er dubletter ved 99, 149 og 199 kr. Eksempelvis er Kasket og Krus forskellige
varer, selv om de har samme sorteringsværdi. Det gør stabilitet synlig.
`Integer.compare` bruges, så prissammenligningen ikke kan løbe over ved store tal.

Tilfældig rækkefølge bruger shuffle-seed 3. Denne faste permutation er valgt,
fordi både Quick og Heap ændrer rækkefølgen i 99-kr.-gruppen. Den alternative
Quick Sort bruger pivot-seed 2026. Frøene gør forsøget reproducerbart; én
permutation repræsenterer ikke alle tilfældige input.

En sammenligning tælles, når to priser sammenlignes. Indekstjek og løkkebetingelser
tælles ikke. En bytning tælles kun, når to forskellige indeks bytter indhold.
En instruktion som `swap(i, i)` tæller derfor ikke. Merge Sort flytter referencer
fra sit hjælpearray og har ingen bytninger, men udfører stadig arbejde.
Tælleren for skrivninger omfatter kun sorteringsarrayet, ikke hjælpearrayet.

[Alle resultater](../results/resultater.md) og [rå CSV](../results/counts.csv) er
genereret fra Java-koden den 26. november 2026. Der er ingen tidsmåling i forsøget.
Operationstællingerne afhænger af input og implementering, mens en animations
hastighed afhænger af brugerens valg. Tællinger er derfor bedre til denne
sammenligning end den tid, det tager at se animationen.

## 1. Bubble Sort med early exit

Bubble Sort sammenligner naboer og bytter dem, hvis venstre pris er større.
Efter et helt gennemløb står den største af de resterende varer til højre, og
det næste gennemløb kan stoppe én plads tidligere.

Variablen `swapped` starter som `false` ved hvert gennemløb. Hvis den stadig er
`false` bagefter, var alle nabopar i orden. Hele den resterende del er dermed
sorteret, og algoritmen stopper.

| Input, 12 varer | Sammenligninger | Bytninger |
|---|---:|---:|
| Tilfældig | 66 | 27 |
| Sorteret | 11 | 0 |
| Omvendt | 66 | 61 |

På sorteret input skal der kun udføres n−1 sammenligninger. Best case er derfor
Θ(n). I worst case gennemføres alle gennemløb:
`(n−1) + (n−2) + ... + 1 = n(n−1)/2`, altså Θ(n²).
Der er kun 61 bytninger på det faldende webshopinput, fordi lige priser ikke
byttes. Med 12 forskellige, faldende priser ville der være 66 bytninger.

Sorteringen er stabil. Betingelsen er `c.compare(j, j + 1) > 0`; varer med samme
pris bytter aldrig indbyrdes rækkefølge ved et nabobyt.

Visualiseringen viser naboparret i gult og de endelige pladser i grønt. Den gør
det muligt at følge, hvordan en stor vare bevæger sig mod højre. På sorteret
input vises hændelsen **Early exit** efter ét gennemløb.

## 2. Merge Sort

De tre trin er markeret i `mergeSort` i [Sorts.java](../src/main/java/sorting/Sorts.java):

1. **Del:** intervallet deles ved midten.
2. **Løs rekursivt:** venstre halvdel sorteres helt; derefter højre halvdel.
3. **Kombinér:** de to sorterede halvdele flettes via hjælpearrayet.

Ved fletningen sammenlignes den næste vare fra hver halvdel. Den billigste
skrives til output. Når en halvdel er opbrugt, kopieres resten af den anden
uden flere prissammenligninger.

Stabiliteten kommer fra linjen med kommentaren `STABILITET`:

```java
if (Integer.compare(aux[left].price(), aux[right].price()) <= 0) next = aux[left++];
```

Ved lighed vælges den venstre vare først. Varer fra venstre halvdel stod før
varer fra højre halvdel i det oprindelige interval. Når de rekursive kald også
er stabile, bevares rækkefølgen gennem hele sorteringen.

Der tælles **31**, **24** og **22** sammenligninger på henholdsvis tilfældigt,
sorteret og omvendt webshopinput. Forskellen skyldes, hvor hurtigt en halvdel
bliver opbrugt. Der udføres stadig kopiering på hvert rekursionsniveau.
Denne implementation har Θ(n log n) arbejde i både best og worst case:
Θ(log n) niveauer med Θ(n) flettearbejde pr. niveau. Hjælpearrayet bruger Θ(n)
plads, og rekursionsstakken bruger Θ(log n).

Visualiseringen viser det aktive interval og rekursionsdybden. Loggens kronologi
og indrykning viser, at venstre del bliver helt færdig før højre. Under fletning
vises den bevarede kilde separat under arrayet. Det er nødvendigt, fordi det
ufærdige output midlertidigt kan indeholde samme reference flere steder, mens
andre varer stadig findes i kilden.

## 3. Quick Sort med Lomuto-partitionering

I standardversionen vælges sidste vare i det aktive interval som pivot.
`j` gennemløber alle de andre varer, og `i` er første ledige plads i området
med priser mindre end eller lig med pivot. Når en vare opfylder betingelsen,
byttes den til indeks `i`, og `i` øges.

Til sidst byttes pivot ind på indeks `i`. Alle varer til venstre har pris
≤ pivot, og alle til højre har pris > pivot. Pivot står på sin endelige plads.
De to rekursive kald til venstre og højre er markeret i koden.

| Input, 12 varer | Sammenligninger | Faktiske bytninger |
|---|---:|---:|
| Tilfældig | 37 | 14 |
| Sorteret | 66 | 0 |
| Omvendt | 42 | 7 |

På stigende input er sidste pivot den største pris. Partitioneringen efterlader
en del på n−1 varer og en tom del. Det gentages med n−1, n−2 osv. Resultatet er
Θ(n²) sammenligninger og Θ(n) rekursionsplads. De nul bytninger i tabellen
betyder derfor ikke, at sorteringen er billig: den udfører stadig 66
sammenligninger, mens alle selvbytninger er udeladt fra bytningstælleren.
Det faldende webshopinput har dubletter, så det behøver ikke give samme
partitioner eller tællinger som faldende input med unikke priser.

For at gøre forskellen tydeligere er der også kørt større datasæt med unikke
priser. Alle algoritmer får samme input ved hver størrelse:

| n, stigende input | Sidste pivot | Tilfældig pivot |
|---:|---:|---:|
| 1.000 | 499.500 | 11.289 |
| 2.000 | 1.999.000 | 23.979 |
| 4.000 | 7.998.000 | 61.892 |

Ved fordobling af n bliver antallet med sidste pivot omtrent firedoblet.
Det passer med n². Den alternative version vælger et tilfældigt indeks i det
aktive interval og flytter den vare til sidste plads, før samme partitionering
udføres. Den undgår det systematiske valg af den største vare på sorteret input.
For forskellige priser giver randomisering forventet O(n log n), men worst
case er stadig O(n²). En seedet kørsel demonstrerer en forbedring på dette input;
den beviser ikke den forventede kompleksitet.

Med Lomutos `<=` giver **kun ens priser** stadig en del på n−1 og en tom del,
uanset hvilken pivot der vælges. Kontrollerne viser 499.500 sammenligninger på
1.000 ens priser også med tilfældig pivot. Trevejspartitionering ville være en
mulig forbedring til det problem.

Quick Sort er ustabil. I det tilfældige webshopinput står 99-kr.-varerne som
**Krus → Tote-bag → Kasket**, mens sidste-pivot-versionen giver
**Tote-bag → Kasket → Krus**. Bytninger på tværs af arrayet kan ændre deres
rækkefølge, selv om alle priser er korrekt sorteret.

Visualiseringen markerer pivot med lilla og viser grænsen `i`, det undersøgte
indeks `j` og partitionernes intervaller. Hændelsen **Pivot på plads** fortæller
størrelsen af venstre og højre del. Sammenlign sorteret input med sidste og
tilfældig pivot for at se forskellen på meget skæve og mere afbalancerede delinger.

## 4. Heap Sort med egen max-heap

Heap Sort bruger selve arrayet som et komplet binært træ. For indeks `i` findes
børnene på `2*i+1` og `2*i+2`, og forælderen findes på `(i-1)/2` for `i > 0`.
Der bruges ingen `PriorityQueue`.

De to faser er markeret i `heap`:

1. **Byg max-heap:** start ved sidste forælder `n/2-1` og genopret heap-egenskaben
   nedefra med `siftDown`. Hver forælder skal have mindst samme pris som sine børn.
2. **Sortér:** byt roden med sidste vare i den aktive heap, gør heapen én vare
   mindre, og genopret den med `siftDown`. Den fjernede største vare står nu
   i det sorterede suffix.

Heap-bygningen er O(n). De fleste noder er tæt på bladene og kan kun flyttes
få niveauer; man kan derfor ikke beregne en stram byggegrænse som n gange den
maksimale træhøjde. De gentagne udtagninger koster tilsammen O(n log n).
`siftDown` er iterativ, så selve algoritmen bruger O(1) ekstra arbejdsplads.

På de tre webshopinput tælles **52**, **53** og **45** sammenligninger.
Heap Sort har O(n log n) som sikker øvre tidsgrænse for alle input. Med denne
implementations stop ved lighed kan specialtilfældet med kun ens priser dog
klares i Θ(n); O(n log n) er ikke en stram best-case-beskrivelse for alle mulige
datasæt med dubletter.

Heap Sort er ustabil. Det tilfældige webshopinput har
**Krus → Tote-bag → Kasket** ved 99 kr.; output har
**Kasket → Tote-bag → Krus**. En rodbytning kan flytte en vare forbi andre varer
med samme pris uden at bevare deres indbyrdes rækkefølge.

Visualiseringen tegner arrayet og den aktive heap samtidig. Samme `#id` og
`[indeks]` findes begge steder. Når roden flyttes ud, vises varen i arrayets
grønne suffix og fjernes fra den aktive trævisning. Træet er en anden tegning
af arrayets indeks, ikke en ekstra datastruktur i sorteringskoden.

## Sammenligning og valg

| Algoritme | Best case | Worst case | Algoritmens ekstra plads | Stabil |
|---|---|---|---|---|
| Bubble med early exit | Θ(n) | Θ(n²) | O(1) | Ja |
| Merge, denne version | Θ(n log n) | Θ(n log n) | O(n) | Ja |
| Quick, Lomuto | Θ(n log n) | Θ(n²) | O(log n) ved balance, O(n) worst | Nej |
| Heap, denne version | Θ(n) ved kun ens priser | O(n log n) | O(1) | Nej |

Heap Sorts sædvanlige O(n log n)-beskrivelse er en sikker grænse og den relevante
sammenligning for de store forsøg med unikke priser. Bubble Sort er nyttig til
et lille datasæt, der allerede er sorteret, men bliver dyr ved mange ombytninger.
Merge Sort er et godt valg, når stabilitet og forudsigelig tid er vigtigere end
ekstra hukommelse. Randomiseret Quick Sort kan være et godt valg på varierede
priser, når stabilitet ikke kræves. Heap Sort er et valg, når en O(n log n)-grænse
og lidt arbejdsplads er vigtigere end stabilitet.

Pladstabellen beskriver **selve algoritmen**. Den fælles `sort`-indpakning
kopierer input og output, så hver kørsel kan sammenlignes og kalderen beholder
sit input. Det kræver O(n) plads ud over algoritmens arbejdsplads. Når animation
er slået til, gemmes der desuden et helt snapshot pr. trin, med markeringer og
forklaringer. Den samlede demonstrationsapp har derfor ikke O(1) hukommelsesbrug,
selv når den viser Heap Sort. De store tælleforsøg gemmer ingen snapshots eller
array af endelige pladser.

## Test og en fejl fundet undervejs

`./run.sh --check` undersøger, at output er stigende og indeholder præcis de
samme objekter med samme antal forekomster som input. Javas stabile objektsortering
bruges som uafhængigt sammenligningsgrundlag. Bubble og Merge skal også have
samme rækkefølge inden for hver prisgruppe som denne sortering.

Der afprøves tomt input, ét element, ens priser, dubletter, sorterede og faldende
data, priser ved 0 og `Integer.MAX_VALUE`, alle 1.093 små prisfølger af længde
0–6 og 150 større seedede input. Formelkontroller bekræfter blandt andet
`n(n−1)/2` for Quick Sort med sidste pivot på stigende, unikke priser.

Trace-kørsler skal have samme slutresultat og tællinger som kørsler uden trace.
Snapshots må ikke ændre sig bagefter, endelige pladser skal forblive korrekte,
og heap- og partitioneringsinvarianterne undersøges. Swing-kontrollerne
afprøver valg, Step, Tilbage, Reset, Til slut og skyderen. Timeren kontrolleres
også: Play går faktisk frem, Pause holder trinnet fast, og afspilningen stopper
automatisk ved sidste trin.

Pivotmarkeringen kunne desuden blive på det gamle indeks, når pivotvaren blev
byttet på plads. `swap` opdaterer nu pivotindekset sammen med bytningen.
En kontrol følger pivotvarens identitet i alle snapshots fra valg af pivot
til den endelige plads; korrekt sorteret output alene ville ikke opdage den fejl.

Under den visuelle kontrol blev en konkret fejl fundet: produktnavne og indeks
overlappede forklaringsfeltet, og heapens overskrift lå hen over arrayets labels.
Højden var fordelt med faste koordinater uden plads til alle labelrækker.
Tegningen beregner nu afstanden ud fra panelets højde og reserverer et mellemrum
efter navn, id og indeks. De nye renderinger er gennemgået efter rettelsen.

## Kort præsentationsguide

Start appen med `./run.sh`, og vælg **Lille eksempel** med tilfældigt input.
Inputtet er **Hue 149, Krus 99, Kasket 99, Sokker 49, Tote-bag 99**.
De fem varer kan tegnes på papir, og #id holder de tre ens priser adskilt.

| Algoritme | Et konkret trin at forklare |
|---|---|
| Bubble | Første gennemløb flytter Hue 149 helt til højre: Krus, Kasket, Sokker, Tote-bag, Hue. Følg derefter Sokker mod venstre. |
| Merge | Venstre del [0..2] bliver Krus, Kasket, Hue, før højre del [3..4] behandles. Ved sidste fletning vælges Krus og Kasket før Tote-bag ved pris 99. |
| Quick, sidste pivot | Første pivot er Tote-bag 99. Efter partitioneringen står Krus, Kasket, Sokker, Tote-bag, Hue; pivot er på indeks 3. Den næste partition ændrer Krus og Kaskets rækkefølge. |
| Heap | Inputtet er allerede en max-heap. Byt Hue ved roden med Tote-bag på indeks 4; Hue er færdig, og den aktive heap har nu fire varer. |

Skift bagefter til 12 varer og vis forskellen mellem Start og Færdig i
99-kr.-gruppen for alle fire algoritmer. Prøv så sorteret input til Bubble og
Quick, og brug resultattabellen til at forklare væksten ved større n.

Designforslaget er valgt til at forklare bestemte egenskaber: nabobytninger,
rekursionens rækkefølge, pivotens balance og heapens indeks. Animationerne viser
ikke JVM-hukommelse, faktisk køretid eller alle mulige input. Ved præsentationen
skal designvalgene kunne begrundes med egne ord, og et relevant trin skal kunne
gennemgås uden appen.

## Kilder

- [Underviserens opgave ved det hentede commit](https://codeberg.org/signekongsgaard/AvanceretProgrammeringE26/src/commit/8d64149e729ab7e94e3408ccc448bd39eab8bdd7/portfolio_exercises/searchandsort/sorting.md).
- [Lokal kopi af opgavebeskrivelsen](opgave.md).
- Egne tællinger fra [resultater.md](../results/resultater.md) og [counts.csv](../results/counts.csv).
- [Javas dokumentation for stabil sortering af objekter](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/Arrays.html#sort(T%5B%5D,java.util.Comparator)).
