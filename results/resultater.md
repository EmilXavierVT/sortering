# Optalte resultater

Genereret 2026-11-26 med Java 25 på Mac OS X/aarch64.

Shuffle-seed: 3. Pivot-seed: 2026. Ingen tidsmåling; alle tal er deterministiske operationstællinger.
Selvbytninger tælles ikke. Merge Sort tæller kun prissammenligninger i fletningen.
`array_writes` tæller skrivninger i sorteringsarrayet, ikke i Merge Sorts hjælpearray.
`max_depth` tæller kun rekursive kald med mindst to elementer (første kald = 1).

## Fælles webshopdatasæt, 12 varer

| Input | Algoritme | Sammenligninger | Bytninger | Maks. dybde | Stabil i denne kørsel |
|---|---|---:|---:|---:|---|
| Tilfældig | Bubble Sort | 66 | 27 | 0 | Ja |
| Tilfældig | Merge Sort | 31 | 0 | 4 | Ja |
| Tilfældig | Quick Sort · sidste pivot | 37 | 14 | 5 | Nej |
| Tilfældig | Quick Sort · tilfældig pivot | 32 | 18 | 5 | Nej |
| Tilfældig | Heap Sort | 52 | 31 | 0 | Nej |
| Sorteret | Bubble Sort | 11 | 0 | 0 | Ja |
| Sorteret | Merge Sort | 24 | 0 | 4 | Ja |
| Sorteret | Quick Sort · sidste pivot | 66 | 0 | 11 | Ja |
| Sorteret | Quick Sort · tilfældig pivot | 44 | 6 | 7 | Nej |
| Sorteret | Heap Sort | 53 | 36 | 0 | Nej |
| Omvendt | Bubble Sort | 66 | 61 | 0 | Ja |
| Omvendt | Merge Sort | 22 | 0 | 4 | Ja |
| Omvendt | Quick Sort · sidste pivot | 42 | 7 | 6 | Ja |
| Omvendt | Quick Sort · tilfældig pivot | 36 | 14 | 5 | Nej |
| Omvendt | Heap Sort | 45 | 26 | 0 | Nej |

Et ja i sidste kolonne beviser ikke, at en algoritme er stabil for alle input.

## Konkret stabilitetseksempel: de tre varer til 99 kr.

| Kørsel på tilfældigt input | Indbyrdes rækkefølge ved 99 kr. |
|---|---|
| Før sortering | Krus (#6) → Tote-bag (#12) → Kasket (#2) |
| Bubble Sort | Krus (#6) → Tote-bag (#12) → Kasket (#2) |
| Merge Sort | Krus (#6) → Tote-bag (#12) → Kasket (#2) |
| Quick Sort · sidste pivot | Tote-bag (#12) → Kasket (#2) → Krus (#6) |
| Quick Sort · tilfældig pivot | Kasket (#2) → Tote-bag (#12) → Krus (#6) |
| Heap Sort | Kasket (#2) → Tote-bag (#12) → Krus (#6) |

## Vækst med 1.000, 2.000 og 4.000 varer

Her bruges unikke priser 1..n. Alle algoritmer får identiske input for hver størrelse og rækkefølge.
Det isolerer pivotvalget; tilfældig pivot garanterer ikke O(n log n) ved mange ens priser.

| n | Input | Bubble | Merge | Quick, sidste | Quick, tilfældig | Heap |
|---:|---|---:|---:|---:|---:|---:|
| 1000 | Tilfældig | 499494 | 8695 | 11783 | 11133 | 16882 |
| 1000 | Sorteret | 999 | 5044 | 499500 | 11289 | 17583 |
| 1000 | Omvendt | 499500 | 4932 | 499500 | 10746 | 15965 |
| 2000 | Tilfældig | 1996722 | 19435 | 24650 | 23993 | 37672 |
| 2000 | Sorteret | 1999 | 11088 | 1999000 | 23979 | 39159 |
| 2000 | Omvendt | 1999000 | 10864 | 1999000 | 24651 | 35964 |
| 4000 | Tilfældig | 7985439 | 42848 | 54900 | 54064 | 83324 |
| 4000 | Sorteret | 3999 | 24176 | 7998000 | 61892 | 86576 |
| 4000 | Omvendt | 7998000 | 23728 | 7998000 | 56426 | 80151 |
