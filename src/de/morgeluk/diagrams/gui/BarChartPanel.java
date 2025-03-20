package de.morgeluk.diagrams.gui;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.HashMap;
import java.util.Map;

import javax.swing.JPanel;

import de.morgeluk.diagrams.App;
import de.morgeluk.diagrams.State;
import de.morgeluk.diagrams.model.Topic;

public class BarChartPanel extends JPanel {
    private final Map<Integer, Topic> bars = new HashMap<>();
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
    
}
