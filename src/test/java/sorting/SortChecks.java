package sorting;

import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JSlider;
import javax.swing.SwingUtilities;
import sorting.Datasets.Order;
import sorting.Sorts.Algorithm;
import sorting.Sorts.Run;
import sorting.Sorts.Step;
import sorting.ui.SortLabPanel;

public final class SortChecks {
    private static int checks;
    private SortChecks() {}

    public static void main(String[] args) throws Exception {
        edgeCasesAndOracle();
        knownCounts();
        tracesAndInvariants();
        rejectsInvalidInput();
        SwingUtilities.invokeAndWait(SortChecks::swingPlaybackAndPreviews);
        playbackTimer();
        System.out.println("Bestået: " + checks + " kontroller. Swing-forhåndsvisninger: target/previews/");
    }

    private static void edgeCasesAndOracle() {
        List<Product[]> cases = new ArrayList<>();
        cases.add(new Product[0]);
        cases.add(new Product[]{new Product(1, "En", 7)});
        cases.add(new Product[]{new Product(1, "Maks", Integer.MAX_VALUE), new Product(2, "Nul", 0),
                new Product(3, "Maks igen", Integer.MAX_VALUE)});
        for (Order order : Order.values()) cases.add(Datasets.webshop(order));
        // Exhaust every price permutation of length 0..6 using keys 0, 1 and 2.
        for (int length = 0; length <= 6; length++) {
            int permutations = (int) Math.pow(3, length);
            for (int code = 0; code < permutations; code++) {
                Product[] values = new Product[length];
                int remainder = code;
                for (int i = 0; i < length; i++) {
                    values[i] = new Product(i, "V" + i, remainder % 3);
                    remainder /= 3;
                }
                cases.add(values);
            }
        }
        Random random = new Random(2026);
        for (int size = 0; size < 150; size++) {
            Product[] values = new Product[size];
            for (int i = 0; i < size; i++) values[i] = new Product(i, "R" + i, random.nextInt(17));
            cases.add(values);
        }
        for (Product[] input : cases) {
            Product[] original = input.clone();
            Product[] oracle = input.clone();
            Arrays.sort(oracle, Datasets.BY_PRICE);
            for (Algorithm algorithm : Algorithm.values()) {
                Run run = Sorts.sort(input, algorithm, false);
                check(Analysis.sorted(run.sorted()), "Stigende prisorden");
                check(Analysis.sameProducts(Arrays.asList(input), run.sorted()), "Samme objekter og antal");
                check(Arrays.equals(input, original), "Input må ikke ændres");
                check(Arrays.equals(Arrays.stream(oracle).mapToInt(Product::price).toArray(),
                        run.sorted().stream().mapToInt(Product::price).toArray()), "Samme priser som Java-oracle");
                check(run.steps().isEmpty(), "Tælling uden trace må ikke gemme snapshots");
                if (algorithm == Algorithm.BUBBLE || algorithm == Algorithm.MERGE) {
                    check(run.sorted().equals(Arrays.asList(oracle)), "Stabile algoritmer skal matche stabil oracle");
                }
            }
        }
        for (Algorithm algorithm : new Algorithm[]{Algorithm.QUICK_LAST, Algorithm.HEAP}) {
            Product[] witness = {new Product(1, "A", 2), new Product(2, "B", 2), new Product(3, "C", 1)};
            Run run = Sorts.sort(witness, algorithm, false);
            check(!Analysis.stableForInput(Arrays.asList(witness), run.sorted()), algorithm + " har konkret modeksempel");
            Product[] demo = Datasets.webshop(Order.RANDOM);
            Run demoRun = Sorts.sort(demo, algorithm, false);
            check(!Analysis.equalPriceGroups(Arrays.asList(demo)).get(99)
                    .equals(Analysis.equalPriceGroups(demoRun.sorted()).get(99)), "99-kr.-gruppen skal vise ustabilitet");
        }
    }

    private static void knownCounts() {
        for (int n : new int[]{0, 1, 2, 12, 100, 1_000, 4_000}) {
            Product[] sorted = Datasets.larger(n, Order.SORTED);
            Run bubble = Sorts.sort(sorted, Algorithm.BUBBLE, false);
            check(bubble.metrics().comparisons() == Math.max(0, n - 1), "Bubble early exit: n-1 sammenligninger");
            check(bubble.metrics().swaps() == 0, "Bubble på sorteret input bytter ikke");
            long quadratic = (long) n * (n - 1) / 2;
            Run quick = Sorts.sort(sorted, Algorithm.QUICK_LAST, false);
            check(quick.metrics().comparisons() == quadratic, "Lomuto sidste pivot: n(n-1)/2");
            check(quick.metrics().swaps() == 0, "Quick selvbytninger tælles ikke");
            Run reverse = Sorts.sort(Datasets.larger(n, Order.REVERSED), Algorithm.BUBBLE, false);
            check(reverse.metrics().comparisons() == quadratic, "Omvendt Bubble: n(n-1)/2 sammenligninger");
            check(reverse.metrics().swaps() == quadratic, "Omvendt Bubble: n(n-1)/2 bytninger");
        }
        Product[] equal = new Product[1_000];
        for (int i = 0; i < equal.length; i++) equal[i] = new Product(i, "Ens " + i, 99);
        check(Sorts.sort(equal, Algorithm.QUICK_RANDOM, false).metrics().comparisons() == 499_500,
                "Tilfældig pivot løser ikke Lomutos problem med kun ens priser");
        check(Sorts.sort(equal, Algorithm.HEAP, false).metrics().comparisons() < 4L * equal.length,
                "Heap på kun ens priser må stoppe tidligt i siftDown");
    }

    private static void tracesAndInvariants() {
        for (Order order : Order.values()) {
            Product[] input = Datasets.webshop(order);
            for (Algorithm algorithm : Algorithm.values()) {
                Run trace = Sorts.sort(input, algorithm, true);
                Run plain = Sorts.sort(input, algorithm, false);
                check(trace.sorted().equals(plain.sorted()), "Trace må ikke ændre resultatet");
                check(trace.metrics().equals(plain.metrics()), "Trace må ikke ændre tællingerne");
                check(trace.steps().get(0).values().equals(Arrays.asList(input)), "Første snapshot er input");
                if (algorithm == Algorithm.HEAP) {
                    check(trace.steps().get(0).heapSize() == input.length, "Heap-start skal vise alle varer i træet");
                }
                check(trace.steps().get(trace.steps().size() - 1).values().equals(trace.sorted()), "Sidste snapshot er output");
                expect(UnsupportedOperationException.class, () -> trace.steps().get(0).values().clear());
                expect(UnsupportedOperationException.class, () -> trace.sorted().clear());
                long lastComparisons = 0;
                Product selectedPivot = null;
                for (Step step : trace.steps()) {
                    check(step.metrics().comparisons() >= lastComparisons, "Tælling skal vokse monotont");
                    lastComparisons = step.metrics().comparisons();
                    if (step.phase().equals("Pivot")) selectedPivot = step.values().get(step.pivot());
                    if (step.pivot() >= 0 && selectedPivot != null) {
                        check(step.values().get(step.pivot()).equals(selectedPivot), "Pivotfarven skal følge varen ved bytning");
                    }
                    for (int fixed : step.fixed()) check(step.values().get(fixed).equals(trace.sorted().get(fixed)),
                            "Grønt indeks må ikke ændres senere");
                    if (step.phase().equals("Max-heap klar")) {
                        for (int i = 1; i < step.heapSize(); i++) {
                            check(step.values().get((i - 1) / 2).price() >= step.values().get(i).price(), "Max-heap-invariant");
                        }
                    }
                    if (step.phase().equals("Pivot på plads")) {
                        int price = step.values().get(step.pivot()).price();
                        for (int i = step.lo(); i < step.pivot(); i++) {
                            check(step.values().get(i).price() <= price, "Venstre partition ≤ pivot");
                        }
                        for (int i = step.pivot() + 1; i <= step.hi(); i++) {
                            check(step.values().get(i).price() > price, "Højre partition > pivot");
                        }
                    }
                }
            }
        }
        Run merge = Sorts.sort(Datasets.webshop(Order.RANDOM), Algorithm.MERGE, true);
        List<String> phases = merge.steps().stream()
                .filter(s -> s.phase().equals("Del") || s.phase().equals("Flettet"))
                .map(s -> s.phase() + " " + s.lo() + " " + s.hi()).toList();
        int leftFinished = phases.indexOf("Flettet 0 5");
        int rightStarted = phases.indexOf("Del 6 11");
        check(leftFinished >= 0 && rightStarted > leftFinished, "Venstre skal være helt færdig før højre");
    }

    private static void rejectsInvalidInput() {
        expect(NullPointerException.class, () -> Sorts.sort(null, Algorithm.BUBBLE, false));
        expect(NullPointerException.class, () -> Sorts.sort(new Product[0], null, false));
        expect(NullPointerException.class, () -> Sorts.sort(new Product[]{null}, Algorithm.MERGE, false));
        expect(IllegalArgumentException.class, () -> new Product(1, "Negativ", -1));
    }

    private static void swingPlaybackAndPreviews() {
        SortLabPanel panel = new SortLabPanel();
        panel.setSize(1240, 900);
        layout(panel);
        List<Component> components = descendants(panel);
        JComboBox<?> algorithms = components.stream().filter(c -> c instanceof JComboBox<?> box
                && box.getItemAt(0) instanceof Algorithm).map(c -> (JComboBox<?>) c).findFirst().orElseThrow();
        JSlider timeline = components.stream().filter(c -> c instanceof JSlider slider && slider.getMaximum() != 1200)
                .map(c -> (JSlider) c).findFirst().orElseThrow();
        JButton next = button(components, "Step →");
        next.doClick();
        check(timeline.getValue() == 1, "Step går frem");
        button(components, "← Tilbage").doClick();
        check(timeline.getValue() == 0, "Tilbage går tilbage");
        for (Algorithm algorithm : Algorithm.values()) {
            algorithms.setSelectedItem(algorithm);
            Run run = Sorts.sort(Datasets.webshop(Order.RANDOM), algorithm, true);
            String phase = switch (algorithm) {
                case BUBBLE -> "Gennemløb";
                case MERGE -> "Sammenlign i kilde";
                case QUICK_LAST, QUICK_RANDOM -> "Pivot";
                case HEAP -> "Max-heap klar";
            };
            int index = 0;
            while (!run.steps().get(index).phase().equals(phase)) index++;
            timeline.setValue(index);
            layout(panel);
            render(panel, algorithm.name().toLowerCase(java.util.Locale.ROOT));
            button(components, "Til slut").doClick();
            check(timeline.getValue() == timeline.getMaximum(), "Til slut når sidste snapshot");
            check(!next.isEnabled(), "Step deaktiveres ved afslutning");
            button(components, "Reset").doClick();
            check(timeline.getValue() == 0 && next.isEnabled(), "Reset genskaber start");
        }
        JCheckBox small = components.stream().filter(JCheckBox.class::isInstance).map(JCheckBox.class::cast)
                .findFirst().orElseThrow();
        small.doClick();
        check(timeline.getValue() == 0, "Nyt datasæt nulstiller afspilningen");
        check(components.stream().filter(JLabel.class::isInstance).map(JLabel.class::cast)
                .anyMatch(label -> label.getText() != null && label.getText().contains("Trin 0 /")), "Aktuelt trin vises");
        panel.stop();
    }

    private static void playbackTimer() throws Exception {
        SortLabPanel[] panel = new SortLabPanel[1];
        JSlider[] timeline = new JSlider[1];
        JButton[] play = new JButton[1];
        CountDownLatch advanced = new CountDownLatch(1);
        SwingUtilities.invokeAndWait(() -> {
            panel[0] = new SortLabPanel();
            List<Component> controls = descendants(panel[0]);
            timeline[0] = controls.stream().filter(c -> c instanceof JSlider slider && slider.getMaximum() != 1200)
                    .map(JSlider.class::cast).findFirst().orElseThrow();
            JSlider speed = controls.stream().filter(c -> c instanceof JSlider slider && slider.getMaximum() == 1200)
                    .map(JSlider.class::cast).findFirst().orElseThrow();
            speed.setValue(1200);
            play[0] = button(controls, "Play");
            timeline[0].addChangeListener(event -> { if (timeline[0].getValue() > 0) advanced.countDown(); });
            play[0].doClick();
            check(play[0].getText().equals("Pause"), "Play starter afspilningen");
        });
        try {
            check(advanced.await(3, TimeUnit.SECONDS), "Swing Timer skal faktisk gå et trin frem");
            int[] pausedAt = new int[1];
            SwingUtilities.invokeAndWait(() -> {
                play[0].doClick();
                pausedAt[0] = timeline[0].getValue();
                check(play[0].getText().equals("Play"), "Pause stopper afspilningen");
            });
            Thread.sleep(250); // More than two timer intervals: paused playback must stay still.
            CountDownLatch finished = new CountDownLatch(1);
            SwingUtilities.invokeAndWait(() -> {
                check(timeline[0].getValue() == pausedAt[0], "Pause må ikke fortsætte i baggrunden");
                timeline[0].setValue(timeline[0].getMaximum() - 1);
                timeline[0].addChangeListener(event -> {
                    if (timeline[0].getValue() == timeline[0].getMaximum()) finished.countDown();
                });
                play[0].doClick();
            });
            check(finished.await(3, TimeUnit.SECONDS), "Afspilning skal nå sidste trin");
            SwingUtilities.invokeAndWait(() -> {
                check(play[0].getText().equals("Play"), "Afspilning stopper automatisk ved slutningen");
                panel[0].setSize(1120, 822);
                layout(panel[0]);
                render(panel[0], "minimum-size");
            });
        } finally {
            SwingUtilities.invokeAndWait(() -> panel[0].stop());
        }
    }

    private static JButton button(List<Component> components, String text) {
        return components.stream().filter(c -> c instanceof JButton button && button.getText().equals(text))
                .map(JButton.class::cast).findFirst().orElseThrow();
    }

    private static List<Component> descendants(Container container) {
        List<Component> result = new ArrayList<>();
        for (Component component : container.getComponents()) {
            result.add(component);
            if (component instanceof Container child) result.addAll(descendants(child));
        }
        return result;
    }

    private static void layout(Container container) {
        container.doLayout();
        for (Component child : container.getComponents()) if (child instanceof Container nested) layout(nested);
    }

    private static void render(SortLabPanel panel, String name) {
        BufferedImage image = new BufferedImage(panel.getWidth(), panel.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics();
        panel.printAll(graphics);
        graphics.dispose();
        try {
            Path directory = Path.of("target/previews");
            Files.createDirectories(directory);
            ImageIO.write(image, "png", directory.resolve(name + ".png").toFile());
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void expect(Class<? extends Throwable> expected, Runnable action) {
        try {
            action.run();
        } catch (Throwable failure) {
            check(expected.isInstance(failure), "Forventede " + expected.getSimpleName() + ", fik " + failure);
            return;
        }
        throw new AssertionError("Forventede " + expected.getSimpleName());
    }

    private static void check(boolean condition, String message) {
        checks++;
        if (!condition) throw new AssertionError(message);
    }
}
