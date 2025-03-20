package de.morgeluk.diagrams.gui.list;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;

import de.morgeluk.diagrams.model.Topic;

public class TopicListPanel extends JPanel {
    private final JFrame toplevelFrame;
    private final List<Topic> topics;
    private final List<TopicPanel> panels;
    private final JScrollPane scrollPane;
    private final JPanel contents;

    public TopicListPanel(JFrame toplevelFrame, List<Topic> topics) {
        this.toplevelFrame = toplevelFrame;
        this.topics = topics;
        this.panels = new ArrayList<>();
        topics.forEach((t) -> panels.add(new TopicPanel(toplevelFrame, t)));

        contents = new JPanel();
        contents.setLayout(new BoxLayout(contents, BoxLayout.PAGE_AXIS));
        contents.add(new TopicListHeadPanel(this::addTopic));
        panels.forEach((p) -> {
            p.setAlignmentX(CENTER_ALIGNMENT);
            contents.add(p);
        });

        scrollPane = new JScrollPane(contents);
        add(scrollPane, BorderLayout.CENTER);

        setPreferredSize(new Dimension(400, 700));
        setMaximumSize(new Dimension(400,700));
        scrollPane.setPreferredSize(getPreferredSize());
    }

    private Topic createTopicFromDialog() {
        String name = JOptionPane.showInputDialog("Name:");
        if (name != null) {
            return new Topic(name, topics.size() + 1, 1);
        } else {
            throw new IllegalStateException("user pressed cancel");
        }
    }

    private void updateRatios() {
        topics.forEach((t) -> t.setRatio(1. / topics.size()));
    }

    private void addTopic(ActionEvent e) {
        try {
            Topic newTopic = createTopicFromDialog();
            topics.add(newTopic);
            
            TopicPanel panel = new TopicPanel(toplevelFrame, newTopic);
            panel.setAlignmentX(CENTER_ALIGNMENT);
            panels.add(panel);
            contents.add(panel);
            updateRatios();
        } catch (IllegalStateException exc) {
            // System.out.println("cancelled creation of new topic");
        }
    }
    public void removeTopicPanel(TopicPanel p) {
        panels.remove(p);
        topics.remove(p.getTopic());
        contents.remove(p);

        updateRatios();
        toplevelFrame.repaint();
    }
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Themen");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(450, 1000);
            frame.setContentPane(new TopicListPanel(frame, Arrays.asList(
                new Topic("Brüche", 1, 0.5),
                new Topic("Lineare Gleichungssysteme", 2, 0.5)
            )));
            frame.setVisible(true);
        });
    }
}
