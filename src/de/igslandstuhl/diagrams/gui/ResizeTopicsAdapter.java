package de.igslandstuhl.diagrams.gui;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JFrame;

import de.igslandstuhl.diagrams.State;
import de.igslandstuhl.diagrams.model.Topic;

public class ResizeTopicsAdapter extends MouseAdapter {
    private final BarChartPanel barChartPanel;
    private final JFrame toplevelFrame;
    public ResizeTopicsAdapter(BarChartPanel barChartPanel, JFrame toplevelFrame) {
        this.barChartPanel = barChartPanel;
        this.toplevelFrame = toplevelFrame;
    }

    private Topic actualTopicLeft;
    private Topic actualTopicRight;
    private double percentageTotal;
    private double percentageBase;
    private boolean resizing = false;
    @Override
    public void mousePressed(MouseEvent e) {
        actualTopicLeft = barChartPanel.getTopicLeft(e.getX());
        actualTopicRight = barChartPanel.getTopicRight(e.getX());
        if (actualTopicLeft != null && actualTopicRight != null) {
            percentageTotal = actualTopicLeft.getRatio() + actualTopicRight.getRatio();
            percentageBase = 0;
            for (int i = 0; i < State.get().getTopics().indexOf(actualTopicLeft); i++) {
                percentageBase += State.get().getTopics().get(i).getRatio();
            }
            resizing = true;
        }
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        if (resizing) {
            double leftPercentage = barChartPanel.getPercent(e.getX()) - percentageBase;
            leftPercentage = ((int)(leftPercentage * 100)) / 100.;
            double rightPercentage = percentageTotal - leftPercentage;
            actualTopicLeft.setRatio(leftPercentage);
            actualTopicRight.setRatio(rightPercentage);
            toplevelFrame.repaint();
            barChartPanel.repaint();
            State.get().adjustRatios();
        }
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        resizing = false;
    }
    
}
