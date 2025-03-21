package de.morgeluk.diagrams.gui.list;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.swing.*;

import de.morgeluk.diagrams.model.Topic;

public class TopicListPanel extends JPanel {
    private final JFrame toplevelFrame;
    private final List<Topic> topics;
    private final List<TopicPanel> panels;
    private final JScrollPane scrollPane;
    private final JPanel contents;
    private final TopicListHeadPanel head;
    public String getSubject() {
        return head.getSubject();
    }
    public void setSubject(String subject) {
        head.setSubject(subject);
    }
    public int getGrade() {
        return head.getGrade();
    }
    public void setGrade(int grade) {
        head.setGrade(grade);
    }

    public TopicListPanel(JFrame toplevelFrame, List<Topic> topics) {
        setLayout(new BorderLayout());
        this.toplevelFrame = toplevelFrame;
        this.topics = topics;
        this.panels = new ArrayList<>();

        topics.forEach(t -> panels.add(new TopicPanel(toplevelFrame, t)));

        // Inhaltspanel mit vertikalem Layout
        contents = new JPanel();
        contents.setLayout(new BoxLayout(contents, BoxLayout.PAGE_AXIS));
        head = new TopicListHeadPanel(this::addTopic);
        contents.add(head);

        panels.forEach(p -> {
            p.setAlignmentX(CENTER_ALIGNMENT);
            contents.add(p);
        });

        // ScrollPane für die Inhalte
        scrollPane = new JScrollPane(contents);
        add(scrollPane, BorderLayout.CENTER);

        // Größenbeschränkung setzen
        setPreferredSize(new Dimension(400, 700));
        setMaximumSize(new Dimension(400, 700));
    }

    private Topic createTopicFromDialog() {
        String name = JOptionPane.showInputDialog("Name:");
        if (name == null || name.trim().isEmpty()) {
            return null; // Abbrechen oder leeren Namen ignorieren
        }
        return new Topic(name.trim(), topics.size() + 1, 1);
    }

    private void updateRatios() {
        if (!topics.isEmpty()) {
            double ratio = 1.0 / topics.size();
            topics.forEach(t -> t.setRatio(ratio));
        }
    }

    private void addTopic(ActionEvent e) {
        Topic newTopic = createTopicFromDialog();
        if (newTopic == null) return; // Falls abgebrochen wurde

        topics.add(newTopic);
        TopicPanel panel = new TopicPanel(toplevelFrame, newTopic);
        panel.setAlignmentX(CENTER_ALIGNMENT);
        panels.add(panel);
        contents.add(panel);

        updateRatios();
        revalidate();
        repaint();
    }

    public void removeTopicPanel(TopicPanel p) {
        if (p == null) return;

        panels.remove(p);
        topics.remove(p.getTopic());
        contents.remove(p);

        updateRatios();
        revalidate();
        repaint();
    }

    @Override
    public void paint(Graphics g) {
        if (topics.size() == 0) {
            panels.forEach((p) -> contents.remove(p));
            panels.clear();
            contents.invalidate();
            contents.repaint();
        } else if (!topics.isEmpty() && panels.isEmpty()) {
            topics.forEach((t) -> {
                TopicPanel panel = new TopicPanel(toplevelFrame, t);
                panel.setAlignmentX(CENTER_ALIGNMENT);
                panels.add(panel);
                contents.add(panel);
                revalidate();
                repaint();
            });
        }
        super.paint(g);
    }

    @Override
    public boolean isValidateRoot() {
        return true;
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