package sorting.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.Arrays;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JTextArea;
import javax.swing.Timer;
import sorting.Analysis;
import sorting.Datasets;
import sorting.Product;
import sorting.Sorts;
import sorting.Sorts.Algorithm;
import sorting.Sorts.Run;
import sorting.Sorts.Step;

/** Playback only: every displayed state comes from the real sorting implementation. */
public final class SortLabPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    static final Color INK = new Color(29, 44, 61);
    static final Color MUTED = new Color(91, 108, 124);
    static final Color LINE = new Color(221, 229, 237);
    static final Color BLUE = new Color(56, 116, 203);
    static final Color AMBER = new Color(238, 178, 70);
    static final Color GREEN = new Color(75, 157, 128);
    static final Color PURPLE = new Color(143, 103, 202);
    static final Color PAPER = new Color(243, 247, 251);

    private final JComboBox<Algorithm> algorithm = new JComboBox<>(Algorithm.values());
    private final JComboBox<Datasets.Order> order = new JComboBox<>(Datasets.Order.values());
    private final JCheckBox small = new JCheckBox("Lille eksempel · 5 varer");
    private final SortCanvas canvas = new SortCanvas();
    private final JTextArea explanation = textArea();
    private final JTextArea history = textArea();
    private final JLabel metrics = new JLabel();
    private final JLabel positionLabel = new JLabel();
    private final JLabel verdict = new JLabel();
    private final JSlider timeline = new JSlider();
    private final JButton previous = new JButton("← Tilbage");
    private final JButton next = new JButton("Step →");
    private final JButton play = new JButton("Play");
    private final JButton reset = new JButton("Reset");
    private final JButton end = new JButton("Til slut");
    private final Timer timer = new Timer(500, event -> advance());
    private transient Run run;
    private transient List<Product> input;
    private int position;
    private boolean updating;

    public SortLabPanel() {
        super(new BorderLayout(16, 14));
        setPreferredSize(new Dimension(1240, 900));
        setBackground(PAPER);
        setBorder(BorderFactory.createEmptyBorder(20, 22, 18, 22));
        add(header(), BorderLayout.NORTH);
        add(canvas, BorderLayout.CENTER);
        add(sidebar(), BorderLayout.EAST);
        add(playback(), BorderLayout.SOUTH);
        algorithm.addActionListener(event -> reload());
        order.addActionListener(event -> reload());
        small.addActionListener(event -> reload());
        previous.addActionListener(event -> { stop(); showStep(position - 1); });
        next.addActionListener(event -> { stop(); advance(); });
        reset.addActionListener(event -> { stop(); showStep(0); });
        end.addActionListener(event -> { stop(); showStep(run.steps().size() - 1); });
        play.addActionListener(event -> {
            if (timer.isRunning()) stop();
            else {
                if (position == run.steps().size() - 1) showStep(0);
                timer.start();
                play.setText("Pause");
            }
        });
        timeline.addChangeListener(event -> {
            if (!updating) { stop(); showStep(timeline.getValue()); }
        });
        reload();
    }

    public void stop() {
        timer.stop();
        play.setText("Play");
    }

    private JPanel header() {
        JPanel header = transparent(new BorderLayout(0, 12));
        JPanel title = transparent(new BorderLayout());
        title.add(heading("Sort Lab", 29), BorderLayout.NORTH);
        JLabel intro = new JLabel("Samme 12 varer. Fire algoritmer. Følg hvert valg, og se prisen for det.");
        intro.setForeground(MUTED);
        title.add(intro, BorderLayout.SOUTH);
        header.add(title, BorderLayout.NORTH);
        JPanel selectors = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 9));
        selectors.setBackground(Color.WHITE);
        selectors.setBorder(BorderFactory.createLineBorder(LINE));
        selectors.add(new JLabel("Algoritme"));
        selectors.add(algorithm);
        selectors.add(new JLabel("Input"));
        selectors.add(order);
        small.setOpaque(false);
        selectors.add(small);
        header.add(selectors, BorderLayout.CENTER);
        return header;
    }

    private JPanel sidebar() {
        JPanel sidebar = new JPanel(new BorderLayout(0, 12));
        sidebar.setPreferredSize(new Dimension(305, 0));
        sidebar.setBackground(Color.WHITE);
        sidebar.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));
        JPanel summary = transparent(new BorderLayout(0, 10));
        summary.add(heading("Undervejs", 19), BorderLayout.NORTH);
        metrics.setForeground(INK);
        summary.add(metrics, BorderLayout.CENTER);
        sidebar.add(summary, BorderLayout.NORTH);
        JPanel details = transparent(new BorderLayout(0, 14));
        explanation.setRows(10);
        JScrollPane explanationScroll = scroll(explanation);
        explanationScroll.setPreferredSize(new Dimension(270, 190));
        details.add(explanationScroll, BorderLayout.NORTH);
        JPanel logPanel = transparent(new BorderLayout(0, 7));
        logPanel.add(heading("Kald og hændelser", 13), BorderLayout.NORTH);
        history.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        logPanel.add(scroll(history), BorderLayout.CENTER);
        details.add(logPanel, BorderLayout.CENTER);
        sidebar.add(details, BorderLayout.CENTER);
        verdict.setForeground(MUTED);
        sidebar.add(verdict, BorderLayout.SOUTH);
        return sidebar;
    }

    private JPanel playback() {
        JPanel panel = transparent(new BorderLayout(0, 7));
        JPanel progress = transparent(new BorderLayout(12, 0));
        timeline.setOpaque(false);
        progress.add(timeline, BorderLayout.CENTER);
        positionLabel.setPreferredSize(new Dimension(130, 22));
        positionLabel.setForeground(MUTED);
        progress.add(positionLabel, BorderLayout.EAST);
        panel.add(progress, BorderLayout.NORTH);
        JPanel buttons = transparent(new FlowLayout(FlowLayout.LEFT, 8, 0));
        for (JButton button : new JButton[]{previous, next, play, reset, end}) buttons.add(button);
        buttons.add(new JLabel("   Hastighed"));
        JSlider speed = new JSlider(100, 1200, 800);
        speed.setOpaque(false);
        speed.setPreferredSize(new Dimension(145, 30));
        speed.addChangeListener(event -> timer.setDelay(1300 - speed.getValue()));
        buttons.add(speed);
        panel.add(buttons, BorderLayout.SOUTH);
        return panel;
    }

    private void reload() {
        stop();
        Product[] products = small.isSelected() ? Datasets.small(selectedOrder()) : Datasets.webshop(selectedOrder());
        input = List.copyOf(Arrays.asList(products));
        run = Sorts.sort(products, selectedAlgorithm(), true);
        updating = true;
        timeline.setMinimum(0);
        timeline.setMaximum(run.steps().size() - 1);
        updating = false;
        showStep(0);
    }

    private void advance() {
        if (position < run.steps().size() - 1) showStep(position + 1);
        else stop();
    }

    private void showStep(int requested) {
        position = Math.max(0, Math.min(run.steps().size() - 1, requested));
        Step step = run.steps().get(position);
        canvas.show(step, selectedAlgorithm());
        updating = true;
        timeline.setValue(position);
        updating = false;
        positionLabel.setText("Trin " + position + " / " + (run.steps().size() - 1));
        Sorts.Metrics m = step.metrics();
        metrics.setText("<html><b>" + m.comparisons() + "</b> sammenligninger<br><b>" + m.swaps()
                + "</b> faktiske bytninger<br><b>" + m.writes() + "</b> skrivninger i array<br><br>"
                + "Aktiv dybde: " + step.depth() + " · Maks.: " + m.maxDepth() + "</html>");
        explanation.setText(step.phase().toUpperCase(java.util.Locale.ROOT) + "\n\n" + step.message()
                + "\n\n" + hint(selectedAlgorithm()));
        explanation.setCaretPosition(0);
        StringBuilder log = new StringBuilder();
        for (int i = 0; i <= position; i++) {
            Step item = run.steps().get(i);
            log.append(i).append("  ").append("  ".repeat(item.depth())).append(item.phase());
            if (item.depth() > 0) log.append(" [").append(item.lo()).append("..").append(item.hi()).append(']');
            log.append('\n');
        }
        history.setText(log.toString());
        history.setCaretPosition(history.getDocument().getLength());
        boolean done = position == run.steps().size() - 1;
        verdict.setText(done ? "<html>Stabil på dette input: <b>"
                + (Analysis.stableForInput(input, run.sorted()) ? "Ja" : "Nej")
                + "</b><br>Et ja beviser ikke generel stabilitet.</html>"
                : "<html>Samme pris? Følg varernes #id.<br>Grøn = endelig plads.</html>");
        previous.setEnabled(position > 0);
        next.setEnabled(!done);
        end.setEnabled(!done);
        if (done) stop();
    }

    private Algorithm selectedAlgorithm() { return (Algorithm) algorithm.getSelectedItem(); }
    private Datasets.Order selectedOrder() { return (Datasets.Order) order.getSelectedItem(); }

    private static String hint(Algorithm algorithm) {
        return switch (algorithm) {
            case BUBBLE -> "Se naboparret, det færdige suffix og gennemløbet uden bytninger (early exit).";
            case MERGE -> "Loggens indrykning viser rekursionen. Venstre del bliver helt færdig før højre. Ved ens pris vælges venstre kilde først.";
            case QUICK_LAST -> "Pivot er lilla. Se størrelsen på delene efter partitionering. Prøv sorteret input og derefter tilfældig pivot.";
            case QUICK_RANDOM -> "En seedet tilfældig pivot flyttes til højre før samme Lomuto-partitionering. Det hjælper på sorteret input; det garanterer ikke balance.";
            case HEAP -> "Array og træ viser samme #id på samme indeks. Roden byttes ud; den aktive heap bliver én vare mindre.";
        };
    }

    private static JPanel transparent(java.awt.LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setOpaque(false);
        return panel;
    }

    private static JLabel heading(String text, int size) {
        JLabel label = new JLabel(text);
        label.setFont(new Font(Font.SANS_SERIF, Font.BOLD, size));
        label.setForeground(INK);
        return label;
    }

    private static JTextArea textArea() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        area.setForeground(INK);
        area.setBackground(Color.WHITE);
        return area;
    }

    private static JScrollPane scroll(JTextArea area) {
        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        return scroll;
    }
}
