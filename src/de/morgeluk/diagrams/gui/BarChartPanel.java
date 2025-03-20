package de.morgeluk.diagrams.gui;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import javax.swing.JFrame;
import javax.swing.JPanel;

import de.morgeluk.diagrams.App;
import de.morgeluk.diagrams.State;
import de.morgeluk.diagrams.model.Topic;

public class BarChartPanel extends JPanel {
    private final Map<Integer, Topic> bars = new HashMap<>();
    public BarChartPanel(JFrame toplevelFrame) {
        ResizeTopicsAdapter resizing = new ResizeTopicsAdapter(this, toplevelFrame);
        addMouseListener(resizing);
        addMouseMotionListener(resizing);
    }
    @Override
    public void paintComponent(Graphics g) {
        bars.clear();

        final int width = getWidth();
        final int height = getHeight();

        int startX = 0;
        int startY = 0;
        int counter = 1;
        for (Topic topic : State.get().getTopics()) {
            bars.put(startX, topic);

            int partLength = (int) (width * topic.getRatio());

            int partHeight = 50;
            g.setColor(Color.BLACK);
            g.drawRect(startX, startY, partLength, partHeight);
            g.drawString("Thema " + counter + " - " + App.PERCENTAGE_FORMAT.format(topic.getRatio() * 100) + "%", startX + partLength / 2 - 47, startY + partHeight / 2);

            startY = partHeight;
            partHeight = height - partHeight;
            topic.paintBar((Graphics2D) g, startX, startY, partLength, partHeight);

            startX += partLength;
            startY = 0;
            counter++;
        }
    }
    public Topic getTopicRight(int x) {
        Optional<Integer> nearest = bars.keySet().parallelStream().sorted((x1, x2) -> Math.abs(x - x1) - Math.abs(x - x2)).findFirst();
        if (nearest.isPresent()) {
            if (Math.abs(nearest.get() - x) < 10 && nearest.get() != 0) {
                return bars.get(nearest.get());
            }
        }
        return null;
    }
    public Topic getTopicLeft(int x) {
        Topic right = getTopicRight(x);
        if (right != null) {
            return State.get().getTopics().get(State.get().getTopics().indexOf(right) - 1);
        } else {
            return null;
        }
    }
    public double getPercent(int x) {
        return x / ((double) getWidth());
    }
}
