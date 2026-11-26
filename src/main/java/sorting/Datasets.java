package sorting;

import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Random;

public final class Datasets {
    // This fixed permutation exposes the instability of both Quick and Heap.
    public static final long SEED = 3;
    public static final Comparator<Product> BY_PRICE = Comparator.comparingInt(Product::price);

    public enum Order {
        RANDOM("Tilfældig"), SORTED("Sorteret"), REVERSED("Omvendt");
        private final String label;
        Order(String label) { this.label = label; }
        @Override public String toString() { return label; }
    }

    private Datasets() {}

    public static Product[] webshop(Order order) {
        Product[] products = {
                new Product(1, "Hoodie", 299), new Product(2, "Kasket", 99),
                new Product(3, "Jakke", 499), new Product(4, "T-shirt", 149),
                new Product(5, "Sokker", 49), new Product(6, "Krus", 99),
                new Product(7, "Rygsæk", 349), new Product(8, "Hue", 149),
                new Product(9, "Shorts", 199), new Product(10, "Bælte", 199),
                new Product(11, "Sneakers", 599), new Product(12, "Tote-bag", 99)
        };
        arrange(products, order);
        return products;
    }

    public static Product[] small(Order order) {
        Product[] products = {
                new Product(2, "Kasket", 99), new Product(6, "Krus", 99),
                new Product(5, "Sokker", 49), new Product(8, "Hue", 149),
                new Product(12, "Tote-bag", 99)
        };
        arrange(products, order);
        return products;
    }

    /** Unique prices isolate the pivot problem from the separate duplicate-key problem. */
    public static Product[] larger(int size, Order order) {
        if (size < 0) throw new IllegalArgumentException("Negativ størrelse");
        Product[] products = new Product[size];
        for (int i = 0; i < size; i++) products[i] = new Product(i, "Vare " + i, i + 1);
        arrange(products, order);
        return products;
    }

    private static void arrange(Product[] products, Order order) {
        switch (order) {
            case RANDOM -> Collections.shuffle(Arrays.asList(products), new Random(SEED));
            case SORTED -> Arrays.sort(products, BY_PRICE);
            case REVERSED -> Arrays.sort(products, BY_PRICE.reversed());
        }
    }
}
