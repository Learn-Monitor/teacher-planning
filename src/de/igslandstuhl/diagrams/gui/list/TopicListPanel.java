package de.igslandstuhl.diagrams.gui.list;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Logger;

import javax.swing.*;

import de.igslandstuhl.diagrams.model.Topic;

public class TopicListPanel extends JPanel {
    private static final Logger logger = Logger.getLogger("App/TopicListPanel");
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

        logger.fine("Adding topics...");
        topics.forEach(t -> panels.add(new TopicPanel(toplevelFrame, t, getMaximumSize().width - 5)));

        // Inhaltspanel mit vertikalem Layout
        contents = new JPanel();
        contents.setLayout(new BoxLayout(contents, BoxLayout.PAGE_AXIS));
        head = new TopicListHeadPanel(this::addTopic);
        contents.add(head);

        panels.forEach(p -> {
            p.setAlignmentX(CENTER_ALIGNMENT);
            p.setMinimumSize(new Dimension(getPreferredSize().width, 100));
            contents.add(p);
        });

        // ScrollPane für die Inhalte
        scrollPane = new JScrollPane(contents, JScrollPane.VERTICAL_SCROLLBAR_ALWAYS, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        add(scrollPane, BorderLayout.CENTER);

        logger.fine("Setting max size to (400,700)");
        // Größenbeschränkung setzen
        setPreferredSize(new Dimension(400, 700));
        setMaximumSize(new Dimension(400, 700));
    }

    private Topic createTopicFromDialog() {
        logger.info("Opening topic creation dialog...");
        String name = JOptionPane.showInputDialog("Name:");
        if (name == null || name.trim().isEmpty()) {
            logger.info("User pressed cancel");
            return null;
        }
        return new Topic(name.trim(), topics.size() + 1, 1);
    }

    private void updateRatios() {
        logger.info("updating ratios...");
        if (!topics.isEmpty()) {
            double ratio = 1.0 / topics.size();
            topics.forEach(t -> t.setRatio(ratio));
        }
    }

    private void addTopic(ActionEvent e) {
        logger.info("Adding new topic to the TopicListPanel...");
        Topic newTopic = createTopicFromDialog();
        if (newTopic == null) return; // Falls abgebrochen wurde

        topics.add(newTopic);
        TopicPanel panel = new TopicPanel(toplevelFrame, newTopic, getMaximumSize().width - 10);
        panel.setAlignmentX(CENTER_ALIGNMENT);
        panels.add(panel);
        contents.add(panel);

        updateRatios();
        revalidate();
        repaint();
    }

    @SuppressWarnings("unused")
    public void removeTopicPanel(TopicPanel p) {
        logger.info("Removing topic... (" + p == null ? "null" : p.getTopic() + ")");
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
            logger.info("Removing all topic panels because of reset");
            panels.forEach((p) -> contents.remove(p));
            panels.clear();
            contents.invalidate();
            contents.repaint();
        } else if (!topics.isEmpty() && panels.isEmpty()) {
            logger.info("Adding new topics to panel...");
            topics.forEach((t) -> {
                TopicPanel panel = new TopicPanel(toplevelFrame, t, getMaximumSize().width - 5);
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