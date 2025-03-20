package de.morgeluk.diagrams.gui.list;

import java.awt.BorderLayout;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class TopicListHeadPanel extends JPanel {
    public TopicListHeadPanel(ActionListener addTopicCallback) {
        JLabel title = new JLabel("Themen");
        JButton addButton = new JButton("+");
        addButton.addActionListener(addTopicCallback);

        add(title, BorderLayout.WEST);
        add(addButton, BorderLayout.EAST);
    }
}
