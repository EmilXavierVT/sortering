package sorting;

import java.util.Objects;

/** Identity is independent of price: equal prices must remain distinguishable. */
public record Product(int id, String name, int price) {
    public Product {
        Objects.requireNonNull(name, "name");
        if (price < 0) throw new IllegalArgumentException("Prisen skal være mindst 0");
    }

    public String label() {
        return name + " · " + price + " kr. (#" + id + ")";
    }
}
