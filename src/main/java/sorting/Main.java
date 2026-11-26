package sorting;

import java.awt.GraphicsEnvironment;
import java.nio.file.Path;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import sorting.ui.SortLabPanel;

public final class Main {
    private Main() {}

    public static void main(String[] args) throws Exception {
        if (args.length > 0) {
            switch (args[0]) {
                case "--report" -> Report.write(Path.of(args.length > 1 ? args[1] : "results"));
                case "--trace" -> Report.trace(args.length > 1 ? Sorts.Algorithm.valueOf(args[1]) : Sorts.Algorithm.BUBBLE);
                default -> throw new IllegalArgumentException("Brug: ./run.sh [--report [mappe] | --trace [BUBBLE|MERGE|QUICK_LAST|QUICK_RANDOM|HEAP]]");
            }
            return;
        }
        if (GraphicsEnvironment.isHeadless()) {
            System.err.println("Swing kræver en skærm. Brug --report eller --trace i en terminal uden grafik.");
            return;
        }
        UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Sort Lab · Portfolio: Sortering");
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            SortLabPanel panel = new SortLabPanel();
            frame.setContentPane(panel);
            frame.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override public void windowClosed(java.awt.event.WindowEvent event) { panel.stop(); }
            });
            frame.pack();
            frame.setMinimumSize(new java.awt.Dimension(1120, 850));
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
