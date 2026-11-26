package sorting;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import sorting.Datasets.Order;
import sorting.Sorts.Algorithm;
import sorting.Sorts.Run;

/** Generates evidence from the Java algorithms, with trace recording disabled. */
public final class Report {
    private Report() {}

    public static void write(Path directory) throws IOException {
        Files.createDirectories(directory);
        StringBuilder csv = new StringBuilder("n,input,algorithm,comparisons,swaps,array_writes,max_depth,stable_for_input\n");
        StringBuilder markdown = new StringBuilder("# Optalte resultater\n\n");
        markdown.append("Genereret ").append(LocalDate.now(ZoneId.of("Europe/Copenhagen")))
                .append(" med Java ").append(System.getProperty("java.version"))
                .append(" på ").append(System.getProperty("os.name")).append("/")
                .append(System.getProperty("os.arch")).append(".\n\n")
                .append("Shuffle-seed: ").append(Datasets.SEED)
                .append(". Pivot-seed: 2026. Ingen tidsmåling; alle tal er deterministiske operationstællinger.\n")
                .append("Selvbytninger tælles ikke. Merge Sort tæller kun prissammenligninger i fletningen.\n")
                .append("`array_writes` tæller skrivninger i sorteringsarrayet, ikke i Merge Sorts hjælpearray.\n")
                .append("`max_depth` tæller kun rekursive kald med mindst to elementer (første kald = 1).\n\n")
                .append("## Fælles webshopdatasæt, 12 varer\n\n")
                .append("| Input | Algoritme | Sammenligninger | Bytninger | Maks. dybde | Stabil i denne kørsel |\n")
                .append("|---|---|---:|---:|---:|---|\n");
        for (Order order : Order.values()) {
            Product[] input = Datasets.webshop(order);
            for (Algorithm algorithm : Algorithm.values()) {
                Run run = checkedRun(input, algorithm);
                appendCsv(csv, input.length, order, algorithm, input, run);
                markdown.append(String.format(Locale.ROOT, "| %s | %s | %d | %d | %d | %s |%n",
                        order, algorithm, run.metrics().comparisons(), run.metrics().swaps(), run.metrics().maxDepth(),
                        Analysis.stableForInput(Arrays.asList(input), run.sorted()) ? "Ja" : "Nej"));
            }
        }
        markdown.append("\nEt ja i sidste kolonne beviser ikke, at en algoritme er stabil for alle input.\n\n")
                .append("## Konkret stabilitetseksempel: de tre varer til 99 kr.\n\n")
                .append("| Kørsel på tilfældigt input | Indbyrdes rækkefølge ved 99 kr. |\n|---|---|\n");
        Product[] randomInput = Datasets.webshop(Order.RANDOM);
        markdown.append("| Før sortering | ").append(group(Arrays.asList(randomInput), 99)).append(" |\n");
        for (Algorithm algorithm : Algorithm.values()) {
            Run run = checkedRun(randomInput, algorithm);
            markdown.append("| ").append(algorithm).append(" | ").append(group(run.sorted(), 99)).append(" |\n");
        }
        markdown.append("\n## Vækst med 1.000, 2.000 og 4.000 varer\n\n")
                .append("Her bruges unikke priser 1..n. Alle algoritmer får identiske input for hver størrelse og rækkefølge.\n")
                .append("Det isolerer pivotvalget; tilfældig pivot garanterer ikke O(n log n) ved mange ens priser.\n\n")
                .append("| n | Input | Bubble | Merge | Quick, sidste | Quick, tilfældig | Heap |\n")
                .append("|---:|---|---:|---:|---:|---:|---:|\n");
        for (int size : new int[]{1_000, 2_000, 4_000}) {
            for (Order order : Order.values()) {
                Product[] input = Datasets.larger(size, order);
                markdown.append("| ").append(size).append(" | ").append(order).append(" |");
                for (Algorithm algorithm : Algorithm.values()) {
                    Run run = checkedRun(input, algorithm);
                    appendCsv(csv, size, order, algorithm, input, run);
                    markdown.append(' ').append(run.metrics().comparisons()).append(" |");
                }
                markdown.append('\n');
            }
        }
        Files.writeString(directory.resolve("counts.csv"), csv, StandardCharsets.UTF_8);
        Files.writeString(directory.resolve("resultater.md"), markdown, StandardCharsets.UTF_8);
        System.out.println(markdown);
        System.out.println("Gemt i " + directory.toAbsolutePath());
    }

    private static Run checkedRun(Product[] input, Algorithm algorithm) {
        Run run = Sorts.sort(input, algorithm, false);
        if (!Analysis.sorted(run.sorted()) || !Analysis.sameProducts(Arrays.asList(input), run.sorted())) {
            throw new IllegalStateException("Ugyldig sortering: " + algorithm);
        }
        return run;
    }

    private static void appendCsv(StringBuilder out, int size, Order order, Algorithm algorithm, Product[] input, Run run) {
        Sorts.Metrics m = run.metrics();
        out.append(String.format(Locale.ROOT, "%d,%s,%s,%d,%d,%d,%d,%s%n", size, order.name(), algorithm.name(),
                m.comparisons(), m.swaps(), m.writes(), m.maxDepth(),
                Analysis.stableForInput(Arrays.asList(input), run.sorted())));
    }

    private static String group(List<Product> products, int price) {
        return String.join(" → ", Analysis.equalPriceGroups(products).getOrDefault(price, List.of()));
    }

    public static void trace(Algorithm algorithm) {
        Run run = Sorts.sort(Datasets.webshop(Order.RANDOM), algorithm, true);
        for (Sorts.Step step : run.steps()) {
            System.out.println("  ".repeat(step.depth()) + step.phase() + ": " + step.message());
            if (step.phase().equals("Færdig")) {
                for (Product p : step.values()) System.out.println("  " + p.label());
            }
        }
    }
}
