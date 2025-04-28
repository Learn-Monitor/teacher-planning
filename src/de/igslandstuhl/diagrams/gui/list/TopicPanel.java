package de.igslandstuhl.diagrams.gui.list;

import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.util.logging.Logger;

import javax.swing.*;

import de.igslandstuhl.diagrams.State;
import de.igslandstuhl.diagrams.model.Topic;

public class TopicPanel extends JPanel {
    private static final Logger logger = Logger.getLogger("App/TopicPanel");
    private final JFrame toplevelFrame;
    private final Topic topic;
    public Topic getTopic() {
        return topic;
    }
    private final JLabel label;
    private final TopicLevelPanel level1Panel;
    private final TopicLevelPanel level2Panel;
    private final TopicLevelPanel level3Panel;
    private final int maxSize;

    public TopicPanel(JFrame toplevelFrame, Topic topic, int maxSize) {
        logger.info("Creating new TopicPanel...");
        this.toplevelFrame = toplevelFrame;
        this.topic = topic;
        this.maxSize = maxSize;

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        // Überschriften-Leiste mit Buttons rechtsbündig
        JPanel bar = new JPanel();
        bar.setLayout(new BoxLayout(bar, BoxLayout.LINE_AXIS));

        label = new JLabel("Platzhalter");
        label.setFont(new Font("Calibri Light", Font.PLAIN, 19));
        label.setMaximumSize(new Dimension(getMaximumSize().width / 2, Math.max(topic.getName().length() * 10, 20)));

        JButton editButton = new JButton("✎");
        editButton.addActionListener(e -> renameTopic(label));

        JButton removeButton = new JButton("-");
        removeButton.addActionListener(e -> removeThisPanel());

        JButton moveUpButton = new JButton("↑");
        moveUpButton.addActionListener(e -> moveTopic(-1));

        JButton moveDownButton = new JButton("↓");
        moveDownButton.addActionListener(e -> moveTopic(1));

        // Füller sorgt für Abstand zwischen Titel & Buttons
        bar.add(label);
        bar.add(Box.createHorizontalGlue());
        bar.add(editButton);
        bar.add(removeButton);
        bar.add(moveUpButton);
        bar.add(moveDownButton);

        add(bar);

        // Topic-Level-Panels hinzufügen
        level1Panel = new TopicLevelPanel(toplevelFrame, topic, Topic.Level.LEVEL1);
        level2Panel = new TopicLevelPanel(toplevelFrame, topic, Topic.Level.LEVEL2);
        level3Panel = new TopicLevelPanel(toplevelFrame, topic, Topic.Level.LEVEL3);

        add(level1Panel);
        add(level2Panel);
        add(level3Panel);
    }

    private String splitWordIfNeeded(String word, int maxWidth) {
        if (getGraphics().getFontMetrics().stringWidth(word) > maxWidth) {
            String start = word.substring(0, 10);
            String rest = splitWordIfNeeded(word.substring(10), maxWidth);
            return start + " " + rest;
        } else {
            return word;
        }
    }
    private String splitWordsIfNeeded(String text, int maxWidth) {
        StringBuilder result = new StringBuilder();
        for (String word : text.split("\\s")) {
            result.append(splitWordIfNeeded(word, maxWidth));
            result.append(" ");
        }
        return result.toString();
    }

    private String wrapLabelText(String text, int width) {
        return "<html><div style='width:" + width + "px'>" + splitWordsIfNeeded(text, width) + "</div></html>";
    }

    private void renameTopic(JLabel label) {
        logger.info("Renaming...");
        String newName = JOptionPane.showInputDialog("Name:", topic.getName());
        if (newName != null && !newName.trim().isEmpty()) {
            topic.setName(newName.trim());
            label.setText(wrapLabelText(topic.toString(), getMinimumSize().width * 2 / 3));
        }
    }

    private void removeThisPanel() {
        logger.info("Removing topic panel");
        Container parent = getParent();
        if (parent != null) {
            ((TopicListPanel) parent.getParent().getParent().getParent()).removeTopicPanel(this);
        }
    }

    private void moveTopic(int direction) {
        logger.info("Moving topic...");
        int indexBefore = State.get().getTopics().indexOf(topic);
        int newIndex = indexBefore + direction;
        if (newIndex >= 0 && newIndex < State.get().getTopics().size()) {
            State.get().getTopics().remove(topic);
            State.get().getTopics().add(newIndex, topic);
            label.setText(topic.toString());

            Container parent = getParent();
            parent.remove(this);
            parent.add(this, newIndex + 1);
            this.revalidate();
            this.repaint();
            toplevelFrame.revalidate();
            toplevelFrame.repaint();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        logger.info("Updating topic panel size...");
        int panelHeight = level1Panel.getPreferredSize().height 
                        + level2Panel.getPreferredSize().height 
                        + level3Panel.getPreferredSize().height + 60;

        setPreferredSize(new Dimension(getPreferredSize().width, panelHeight));
        setMaximumSize(new Dimension(maxSize, panelHeight));
        setMinimumSize(new Dimension(maxSize, panelHeight));

        label.setMaximumSize(getMaximumSize());
        label.setText(wrapLabelText(topic.toString(), maxSize * 2 / 5));

        super.paintComponent(g);
    }
    
    @Override
    public boolean isValidateRoot() {
        return true;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Thema");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(new TopicPanel(frame, new Topic("Brüche", 0, 1), 200));
            frame.setSize(300, 400);
            frame.setVisible(true);
        });
    }
}