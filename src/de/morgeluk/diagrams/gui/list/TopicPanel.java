package de.morgeluk.diagrams.gui.list;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import de.morgeluk.diagrams.model.Topic;

public class TopicPanel extends JPanel {
    private final JFrame toplevelFrame;
    public JFrame getToplevelFrame() {
        return toplevelFrame;
    }
    private final Topic topic;
    public Topic getTopic() {
        return topic;
    }
    private final TopicLevelPanel level1Panel;
    private final TopicLevelPanel level2Panel;
    private final TopicLevelPanel level3Panel;
    public TopicPanel(JFrame toplevelFrame, Topic topic) {
        this.toplevelFrame = toplevelFrame;
        this.topic = topic;

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        JPanel bar = new JPanel();
        bar.setLayout(new BoxLayout(bar, BoxLayout.LINE_AXIS));

        JLabel label = new JLabel(topic.toString());
        Font titleFont = new Font("Calibri Light", Font.CENTER_BASELINE, 19);
        label.setFont(titleFont);
        bar.add(label);

        JButton editButton = new JButton("✎");
        editButton.addActionListener((a) -> {
            String name = JOptionPane.showInputDialog("Name:");
            if (name != null) {
                topic.setName(name);
            }
            label.setText(topic.getName());
        });
        JButton removeButton = new JButton("-");
        removeButton.addActionListener((a) -> ((TopicListPanel) getParent().getParent().getParent().getParent()).removeTopicPanel(this));
        bar.add(editButton);
        bar.add(removeButton);

        add(bar);

        level1Panel = new TopicLevelPanel(toplevelFrame, topic, Topic.Level.LEVEL1);
        level2Panel = new TopicLevelPanel(toplevelFrame, topic, Topic.Level.LEVEL2);
        level3Panel = new TopicLevelPanel(toplevelFrame, topic, Topic.Level.LEVEL3);

        level1Panel.setAlignmentX(LEFT_ALIGNMENT);
        level2Panel.setAlignmentX(LEFT_ALIGNMENT);
        level3Panel.setAlignmentX(LEFT_ALIGNMENT);

        add(level1Panel);
        add(level2Panel);
        add(level3Panel);

    }
    @Override
    protected void paintComponent(Graphics g) {
        setPreferredSize(new Dimension(300, level1Panel.getPreferredSize().height + level2Panel.getPreferredSize().height + level3Panel.getPreferredSize().height + 60));
        setMaximumSize(new Dimension(300, level1Panel.getMaximumSize().height + level2Panel.getMaximumSize().height + level3Panel.getMaximumSize().height + 60));
        super.paintComponent(g);
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Thema");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(new TopicPanel(frame, new Topic("Brüche", 0, 1)));
            frame.setSize(300, 400);
            frame.setVisible(true);
        });
    }
}
