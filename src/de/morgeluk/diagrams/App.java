package de.morgeluk.diagrams;
import java.awt.BorderLayout;
import java.text.DecimalFormat;

import javax.swing.JFrame;

import de.morgeluk.diagrams.gui.BarChartPanel;
import de.morgeluk.diagrams.gui.list.TopicListPanel;

public class App extends JFrame {
    public static final DecimalFormat PERCENTAGE_FORMAT = new DecimalFormat("##.##");
    public App() {
        super("Grafiken");
        this.setDefaultCloseOperation(EXIT_ON_CLOSE);
    }
    public static void main(String[] args) {
        App app = new App();
        app.add(new BarChartPanel(app), BorderLayout.CENTER);
        app.add(new TopicListPanel(app, State.get().getTopics()), BorderLayout.EAST);
        app.setVisible(true);
    }
}
