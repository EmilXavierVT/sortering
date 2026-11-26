package sorting;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class Analysis {
    private Analysis() {}

    public static boolean sorted(List<Product> products) {
        for (int i = 1; i < products.size(); i++) {
            if (products.get(i - 1).price() > products.get(i).price()) return false;
        }
        return true;
    }

    public static boolean sameProducts(List<Product> before, List<Product> after) {
        return frequencies(before).equals(frequencies(after));
    }

    public static boolean stableForInput(List<Product> before, List<Product> after) {
        return equalPriceGroups(before).equals(equalPriceGroups(after));
    }

    public static Map<Integer, List<String>> equalPriceGroups(List<Product> products) {
        Map<Integer, List<String>> groups = new LinkedHashMap<>();
        for (Product p : products) {
            groups.computeIfAbsent(p.price(), ignored -> new ArrayList<>()).add(p.name() + " (#" + p.id() + ")");
        }
        return groups;
    }

    private static Map<Product, Integer> frequencies(List<Product> products) {
        Map<Product, Integer> frequencies = new HashMap<>();
        for (Product product : products) frequencies.merge(product, 1, Integer::sum);
        return frequencies;
    }
}
