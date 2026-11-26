package sorting;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/** The algorithms know nothing about Swing. Recording steps is optional. */
public final class Sorts {
    public enum Algorithm {
        BUBBLE("Bubble Sort"), MERGE("Merge Sort"),
        QUICK_LAST("Quick Sort · sidste pivot"), QUICK_RANDOM("Quick Sort · tilfældig pivot"),
        HEAP("Heap Sort");
        private final String label;
        Algorithm(String label) { this.label = label; }
        @Override public String toString() { return label; }
        public boolean quick() { return this == QUICK_LAST || this == QUICK_RANDOM; }
    }

    public record Metrics(long comparisons, long swaps, long writes, int maxDepth) {}

    /** All ranges use inclusive indices. heapSize excludes the sorted suffix. */
    public record Step(List<Product> values, List<Product> source, List<Integer> fixed,
                       String phase, String message, int lo, int hi, int first, int second,
                       int pivot, int boundary, int heapSize, int depth, Metrics metrics) {
        public Step {
            values = List.copyOf(values);
            source = List.copyOf(source);
            fixed = List.copyOf(fixed);
        }
    }

    public record Run(List<Product> sorted, List<Step> steps, Metrics metrics) {
        public Run {
            sorted = List.copyOf(sorted);
            steps = List.copyOf(steps);
        }
    }

    private Sorts() {}

    public static Run sort(Product[] input, Algorithm algorithm, boolean recordSteps) {
        Objects.requireNonNull(input, "input");
        Objects.requireNonNull(algorithm, "algorithm");
        for (Product product : input) Objects.requireNonNull(product, "product");
        Context c = new Context(input.clone(), recordSteps);
        if (algorithm == Algorithm.HEAP) c.heapSize = input.length;
        c.event("Start", "Samme input kopieres til hver algoritme. Der sorteres kun efter pris.");
        switch (algorithm) {
            case BUBBLE -> bubble(c);
            case MERGE -> mergeSort(c, new Product[c.a.length], 0, c.a.length - 1, 1);
            case QUICK_LAST, QUICK_RANDOM -> quickSort(c, 0, c.a.length - 1, 1,
                    algorithm == Algorithm.QUICK_RANDOM);
            case HEAP -> heap(c);
        }
        c.markAllFixed();
        c.range(0, c.a.length - 1, 0);
        c.first = c.second = c.pivot = c.boundary = -1;
        c.heapSize = 0;
        c.source = List.of();
        c.event("Færdig", "Alle varer står i stigende prisorden. Sammenlign id'er ved samme pris.");
        return new Run(Arrays.asList(c.a), c.steps, c.metrics());
    }

    private static void bubble(Context c) {
        for (int end = c.a.length - 1; end > 0; end--) {
            c.range(0, end, 0);
            boolean swapped = false;
            for (int j = 0; j < end; j++) {
                // Strict > preserves the order of equal prices.
                if (c.compare(j, j + 1) > 0) {
                    c.swap(j, j + 1);
                    swapped = true;
                }
            }
            c.markFixed(end);
            c.first = c.second = -1;
            if (c.record) c.event("Gennemløb", "Indeks " + end + " står nu på sin endelige plads.");
            if (!swapped) {
                c.markAllFixed();
                c.event("Early exit", "Ingen ombytninger i gennemløbet: resten er allerede sorteret.");
                return;
            }
        }
    }

    private static void mergeSort(Context c, Product[] aux, int lo, int hi, int depth) {
        if (lo >= hi) return;
        c.range(lo, hi, depth);
        int mid = lo + (hi - lo) / 2;
        // 1. DEL: split this range at mid.
        if (c.record) c.event("Del", "Del [" + lo + ".." + hi + "] i [" + lo + ".." + mid
                + "] og [" + (mid + 1) + ".." + hi + "]. Venstre del behandles først.");
        // 2. LØS REKURSIVT: the entire left call finishes before the right call starts.
        mergeSort(c, aux, lo, mid, depth + 1);
        mergeSort(c, aux, mid + 1, hi, depth + 1);
        // 3. KOMBINÉR (FLET): both halves are now sorted.
        c.range(lo, hi, depth);
        System.arraycopy(c.a, lo, aux, lo, hi - lo + 1);
        if (c.record) {
            c.source = List.copyOf(Arrays.asList(Arrays.copyOfRange(aux, lo, hi + 1)));
            c.event("Flet", "Begge halvdele er færdige. Kilden nedenfor bevares under fletningen.");
        }
        int left = lo;
        int right = mid + 1;
        for (int out = lo; out <= hi; out++) {
            Product next;
            if (left > mid) next = aux[right++];
            else if (right > hi) next = aux[left++];
            else {
                c.comparisons++;
                c.first = left;
                c.second = right;
                if (c.record) c.event("Sammenlign i kilde", aux[left].label() + " mod " + aux[right].label());
                // STABILITET: <= chooses the LEFT element when prices are equal.
                if (Integer.compare(aux[left].price(), aux[right].price()) <= 0) next = aux[left++];
                else next = aux[right++];
            }
            c.a[out] = next;
            c.writes++;
            c.first = out;
            c.second = -1;
            if (c.record) c.event("Skriv fra kilde", next.label() + " skrives på indeks " + out
                    + ". Arrayets aktive del er et ufærdigt output, indtil fletningen er slut.");
        }
        c.source = List.of();
        c.first = c.second = -1;
        if (c.record) c.event("Flettet", "Delarray [" + lo + ".." + hi + "] er færdigt; kaldet returnerer.");
    }

    private static void quickSort(Context c, int lo, int hi, int depth, boolean randomPivot) {
        if (lo > hi) return;
        if (lo == hi) {
            c.markFixed(lo);
            return;
        }
        c.range(lo, hi, depth);
        if (randomPivot) c.swap(lo + c.random.nextInt(hi - lo + 1), hi);
        // PARTITIONERING: Lomuto with the pivot placed at the final index.
        c.pivot = hi;
        c.boundary = lo;
        if (c.record) c.event("Pivot", c.a[hi].label() + " vælges som pivot i [" + lo + ".." + hi + "].");
        int i = lo;
        for (int j = lo; j < hi; j++) {
            if (c.compare(j, hi) <= 0) {
                c.swap(i, j);
                i++;
            }
            c.boundary = i;
            c.first = j;
            c.second = -1;
            if (c.record) c.event("Partitionér", "i=" + i + ", j=" + j
                    + ". [lo..i-1] ≤ pivot; [i..j] > pivot; [j+1..hi-1] er ikke undersøgt.");
        }
        c.swap(i, hi);
        c.pivot = i;
        c.markFixed(i);
        c.first = c.second = -1;
        if (c.record) c.event("Pivot på plads", "Pivot lander på indeks " + i
                + "; venstre del har " + (i - lo) + " og højre del " + (hi - i) + " varer.");
        c.pivot = c.boundary = -1;
        // REKURSIVT KALD 1: sort the left partition.
        quickSort(c, lo, i - 1, depth + 1, randomPivot);
        // REKURSIVT KALD 2: sort the right partition.
        quickSort(c, i + 1, hi, depth + 1, randomPivot);
    }

    private static void heap(Context c) {
        c.heapSize = c.a.length;
        // FASE 1: build a max-heap bottom-up in the array, in O(n).
        c.event("Byg max-heap", "Start ved sidste forælder n/2 - 1. Børn: 2i+1 og 2i+2.");
        for (int root = c.a.length / 2 - 1; root >= 0; root--) {
            c.range(0, c.heapSize - 1, 0);
            siftDown(c, root, c.heapSize);
        }
        c.first = c.second = -1;
        c.event("Max-heap klar", "Hver forælder er mindst lige så dyr som sine børn. Roden er størst.");
        // FASE 2: move the maximum to the sorted suffix, then restore the heap.
        for (int end = c.a.length - 1; end > 0; end--) {
            c.swap(0, end);
            c.markFixed(end);
            c.heapSize = end;
            c.range(0, end - 1, 0);
            if (c.record) c.event("Tag største ud", "Indeks " + end + " er færdigt. Heap-størrelsen er nu " + end + ".");
            siftDown(c, 0, end);
        }
    }

    private static void siftDown(Context c, int root, int size) {
        // Iteration rather than recursion keeps the sorting workspace at O(1).
        while (root < size / 2) {
            int left = 2 * root + 1;
            int right = 2 * root + 2;
            int largest = root;
            if (c.compare(left, largest) > 0) largest = left;
            if (right < size && c.compare(right, largest) > 0) largest = right;
            if (largest == root) return;
            c.swap(root, largest);
            root = largest;
        }
    }

    private static final class Context {
        final Product[] a;
        final boolean record;
        final List<Step> steps = new ArrayList<>();
        final boolean[] fixed;
        final Random random = new Random(2026);
        List<Product> source = List.of();
        long comparisons, swaps, writes;
        int lo, hi, depth, maxDepth;
        int first = -1, second = -1, pivot = -1, boundary = -1, heapSize = -1;

        Context(Product[] a, boolean record) {
            this.a = a;
            this.record = record;
            this.fixed = new boolean[record ? a.length : 0];
            hi = a.length - 1;
        }

        void range(int lo, int hi, int depth) {
            this.lo = lo;
            this.hi = hi;
            this.depth = depth;
            maxDepth = Math.max(maxDepth, depth);
            first = second = -1;
        }

        int compare(int first, int second) {
            comparisons++;
            this.first = first;
            this.second = second;
            if (record) event("Sammenlign", a[first].label() + " mod " + a[second].label());
            return Integer.compare(a[first].price(), a[second].price());
        }

        void swap(int first, int second) {
            if (first == second) return; // A self-swap is not an actual exchange.
            Product temp = a[first];
            a[first] = a[second];
            a[second] = temp;
            if (pivot == first) pivot = second;
            else if (pivot == second) pivot = first;
            swaps++;
            writes += 2;
            this.first = first;
            this.second = second;
            if (record) event("Byt", "Byt indeks " + first + " og " + second + ".");
        }

        void markFixed(int index) { if (record) fixed[index] = true; }
        void markAllFixed() { if (record) Arrays.fill(fixed, true); }

        Metrics metrics() { return new Metrics(comparisons, swaps, writes, maxDepth); }

        void event(String phase, String message) {
            if (!record) return;
            List<Integer> finalIndices = new ArrayList<>();
            for (int i = 0; i < fixed.length; i++) if (fixed[i]) finalIndices.add(i);
            steps.add(new Step(Arrays.asList(a), source, finalIndices, phase, message,
                    lo, hi, first, second, pivot, boundary, heapSize, depth, metrics()));
        }
    }
}
