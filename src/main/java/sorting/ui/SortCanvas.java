package sorting.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;
import javax.swing.JPanel;
import sorting.Product;
import sorting.Sorts.Algorithm;
import sorting.Sorts.Step;

/** Draws a snapshot; it never performs or approximates a sorting step. */
final class SortCanvas extends JPanel {
    private static final long serialVersionUID = 1L;
    private transient Step step;
    private Algorithm algorithm;

    SortCanvas() {
        setBackground(Color.WHITE);
        setBorder(javax.swing.BorderFactory.createLineBorder(SortLabPanel.LINE));
    }

    void show(Step step, Algorithm algorithm) {
        this.step = step;
        this.algorithm = algorithm;
        repaint();
    }

    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        if (step == null) return;
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            text(g, "VARER SORTERET EFTER PRIS", 22, 29, 12, SortLabPanel.MUTED, true);
            text(g, step.phase(), 22, 58, 21, SortLabPanel.INK, true);
            legend(g);
            int detailY = algorithm == Algorithm.HEAP
                    ? Math.max(330, getHeight() - 270) : Math.max(380, getHeight() - 174);
            // Leave room for product names, ids and indices before the next section.
            int chartHeight = detailY - 192;
            drawBars(g, chartHeight);
            if (algorithm == Algorithm.HEAP) drawHeap(g, detailY, getHeight() - detailY - 40);
            else if (algorithm == Algorithm.MERGE) drawMerge(g, detailY);
            else if (algorithm.quick()) drawQuick(g, detailY);
            else drawBubble(g, detailY);
        } finally {
            g.dispose();
        }
    }

    private void legend(Graphics2D g) {
        int x = 22;
        String[] labels = {"Aktiv", "Sammenlignes / flyttes", "Pivot", "Endelig plads"};
        Color[] colors = {SortLabPanel.BLUE, SortLabPanel.AMBER, SortLabPanel.PURPLE, SortLabPanel.GREEN};
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        for (int i = 0; i < labels.length; i++) {
            g.setColor(colors[i]);
            g.fillRoundRect(x, 80, 9, 9, 3, 3);
            text(g, labels[i], x + 15, 89, 11, SortLabPanel.MUTED, false);
            x += g.getFontMetrics().stringWidth(labels[i]) + 36;
        }
    }

    private void drawBars(Graphics2D g, int chartHeight) {
        List<Product> values = step.values();
        int n = values.size();
        if (n == 0) return;
        int maxPrice = values.stream().mapToInt(Product::price).max().orElse(1);
        double cell = (getWidth() - 44.0) / n;
        int base = 114 + chartHeight;
        int maxBar = chartHeight - 55;
        g.setColor(SortLabPanel.LINE);
        g.drawLine(22, base, getWidth() - 22, base);
        for (int i = 0; i < n; i++) {
            Product p = values.get(i);
            int x = 22 + (int) (i * cell) + 4;
            int width = Math.max(8, (int) cell - 8);
            int height = Math.max(6, (int) (maxBar * (p.price() / (double) Math.max(1, maxPrice))));
            g.setColor(color(i));
            g.fillRoundRect(x, base - height, width, height, 8, 8);
            centered(g, Integer.toString(p.price()), x + width / 2, base - height - 7, 12, SortLabPanel.INK, true);
            centered(g, fit(g, p.name(), width, 11), x + width / 2, base + 18, 11, SortLabPanel.INK, true);
            centered(g, "#" + p.id(), x + width / 2, base + 35, 11, SortLabPanel.MUTED, false);
            centered(g, "[" + i + "]", x + width / 2, base + 51, 10, SortLabPanel.MUTED, false);
        }
    }

    private Color color(int index) {
        if (index == step.pivot()) return SortLabPanel.PURPLE;
        // Comparisons during merge read the preserved source, not the overwritten output.
        if (!step.phase().equals("Sammenlign i kilde") && (index == step.first() || index == step.second())) {
            return SortLabPanel.AMBER;
        }
        if (step.fixed().contains(index)) return SortLabPanel.GREEN;
        if (index >= step.lo() && index <= step.hi()) return SortLabPanel.BLUE;
        return new Color(201, 215, 230);
    }

    private void drawBubble(Graphics2D g, int y) {
        text(g, "NABOPAR → STØRSTE VARE TIL HØJRE", 22, y, 12, SortLabPanel.MUTED, true);
        text(g, "Det grønne suffix er færdigt. Ens priser byttes aldrig direkte.", 22, y + 27, 13, SortLabPanel.INK, false);
        text(g, "Prøv sorteret input: ét gennemløb uden bytninger er nok.", 22, y + 50, 13, SortLabPanel.MUTED, false);
        duplicateKey(g, y + 93);
    }

    private void drawMerge(Graphics2D g, int y) {
        text(g, "DEL → VENSTRE KALD → HØJRE KALD → FLET", 22, y, 12, SortLabPanel.MUTED, true);
        text(g, "Aktivt interval: [" + step.lo() + ".." + step.hi() + "] · Rekursionsdybde " + step.depth(),
                22, y + 26, 13, SortLabPanel.INK, false);
        if (!step.source().isEmpty()) {
            text(g, "Kilde til fletningen (bevares mens output overskrives)", 22, y + 53, 12, SortLabPanel.MUTED, false);
            double cell = (getWidth() - 44.0) / step.source().size();
            for (int i = 0; i < step.source().size(); i++) {
                int index = step.lo() + i;
                int x = 22 + (int) (i * cell);
                int width = (int) cell - 5;
                boolean focused = step.phase().equals("Sammenlign i kilde")
                        && (index == step.first() || index == step.second());
                g.setColor(focused ? new Color(255, 236, 193) : SortLabPanel.PAPER);
                g.fillRoundRect(x, y + 66, width, 57, 8, 8);
                Product p = step.source().get(i);
                centered(g, p.price() + " kr.", x + width / 2, y + 87, 11, SortLabPanel.INK, true);
                centered(g, "#" + p.id() + " [" + index + "]", x + width / 2, y + 107, 10, SortLabPanel.MUTED, false);
            }
        } else {
            text(g, "Følg indrykningen i loggen: hele venstre del afsluttes før højre.", 22, y + 53, 12, SortLabPanel.MUTED, false);
            duplicateKey(g, y + 93);
        }
    }

    private void drawQuick(Graphics2D g, int y) {
        text(g, "LOMUTO-PARTITIONERING", 22, y, 12, SortLabPanel.MUTED, true);
        text(g, "Aktivt interval: [" + step.lo() + ".." + step.hi() + "] · Grænse i=" + step.boundary(),
                22, y + 26, 13, SortLabPanel.INK, false);
        if (step.pivot() >= 0 && !step.phase().equals("Pivot på plads")) {
            int scan = step.first();
            text(g, "≤ pivot: [" + step.lo() + ".." + (step.boundary() - 1) + "]   (tomt når slut < start)",
                    22, y + 51, 13, SortLabPanel.INK, false);
            if (step.phase().equals("Partitionér")) {
                text(g, "> pivot: [" + step.boundary() + ".." + scan + "]   ·   Ikke undersøgt: ["
                        + (scan + 1) + ".." + (step.hi() - 1) + "]", 22, y + 76, 13, SortLabPanel.MUTED, false);
            }
        } else {
            text(g, "Efter partitionering står pivot fast; de to dele sorteres rekursivt.", 22, y + 51, 13, SortLabPanel.MUTED, false);
            text(g, "Sorteret input + sidste pivot: én stor del og én tom del, igen og igen.", 22, y + 76, 13, SortLabPanel.MUTED, false);
        }
        duplicateKey(g, y + 116);
    }

    private void duplicateKey(Graphics2D g, int y) {
        text(g, "STABILITET", 22, y, 11, SortLabPanel.MUTED, true);
        text(g, "Kasket #2 · Krus #6 · Tote-bag #12 har alle pris 99 kr.", 22, y + 22, 12, SortLabPanel.INK, false);
        text(g, "Sammenlign deres rækkefølge ved Start og Færdig.", 22, y + 43, 12, SortLabPanel.MUTED, false);
    }

    private void drawHeap(Graphics2D g, int y, int availableHeight) {
        text(g, "SAMME ARRAY TEGNET SOM ET TRÆ · HEAP-STØRRELSE " + step.heapSize(),
                22, y, 12, SortLabPanel.MUTED, true);
        int size = Math.max(0, step.heapSize());
        if (size == 0) {
            text(g, "Hele arrayet er nu sorteret.", 22, y + 32, 13, SortLabPanel.INK, false);
            return;
        }
        int levels = 32 - Integer.numberOfLeadingZeros(size);
        int gap = Math.min(73, Math.max(43, availableHeight / Math.max(1, levels)));
        int[] xs = new int[size];
        int[] ys = new int[size];
        for (int i = 0; i < size; i++) {
            int level = 31 - Integer.numberOfLeadingZeros(i + 1);
            int firstOnLevel = (1 << level) - 1;
            int slots = 1 << level;
            xs[i] = 22 + (int) ((i - firstOnLevel + 0.5) * (getWidth() - 44) / slots);
            ys[i] = y + 37 + level * gap;
        }
        g.setColor(SortLabPanel.LINE);
        g.setStroke(new BasicStroke(2));
        for (int i = 1; i < size; i++) {
            int parent = (i - 1) / 2;
            g.drawLine(xs[parent], ys[parent], xs[i], ys[i]);
        }
        for (int i = 0; i < size; i++) {
            g.setColor(color(i));
            g.fillRoundRect(xs[i] - 29, ys[i] - 18, 58, 37, 12, 12);
            Product p = step.values().get(i);
            centered(g, p.price() + " kr.", xs[i], ys[i] - 2, 11, Color.WHITE, true);
            centered(g, "#" + p.id() + " [" + i + "]", xs[i], ys[i] + 12, 10, Color.WHITE, false);
        }
    }

    private static String fit(Graphics2D g, String text, int width, int size) {
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, size));
        FontMetrics metrics = g.getFontMetrics();
        if (metrics.stringWidth(text) <= width) return text;
        while (text.length() > 1 && metrics.stringWidth(text + "…") > width) text = text.substring(0, text.length() - 1);
        return text + "…";
    }

    private static void centered(Graphics2D g, String value, int x, int y, int size, Color color, boolean bold) {
        g.setFont(new Font(Font.SANS_SERIF, bold ? Font.BOLD : Font.PLAIN, size));
        text(g, value, x - g.getFontMetrics().stringWidth(value) / 2, y, size, color, bold);
    }

    private static void text(Graphics2D g, String value, int x, int y, int size, Color color, boolean bold) {
        g.setFont(new Font(Font.SANS_SERIF, bold ? Font.BOLD : Font.PLAIN, size));
        g.setColor(color);
        g.drawString(value, x, y);
    }
}
