package de.igslandstuhl.diagrams.gui.list;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.ActionListener;
import java.util.logging.Logger;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class TopicListHeadPanel extends JPanel {
    private static final String[] SUBJECTS = {
        "Deutsch", "Englisch", "Mathematik", "Naturwissenschaften",
        "Gesellschaftslehre", "Bildende Kunst", "Musik", 
        "Religion", "Ethik", "Sport"
    };

    private static final Integer[] GRADES = {5, 6, 7, 8, 9, 10};
    private static final Dimension FIELD_SIZE = new Dimension(200, 30);

    private static final Logger logger = Logger.getLogger("App/TopicListHeadPanel");

    private final JComboBox<String> subjectBox = new JComboBox<>(SUBJECTS);
    public String getSubject() {
        return (String) subjectBox.getSelectedItem();
    }
    public void setSubject(String subject) {
        subjectBox.setSelectedItem(subject);
    }
    private final JComboBox<Integer> gradeBox = new JComboBox<>(GRADES);
    public int getGrade() {
        return (Integer) gradeBox.getSelectedItem();
    }
    public void setGrade(int grade) {
        gradeBox.setSelectedItem(grade);
    }

    public TopicListHeadPanel(ActionListener addTopicCallback) {
        logger.info("Creating topic list head...");
        setLayout(new BoxLayout(this, BoxLayout.PAGE_AXIS));

        add(createLabeledComboBox("Fach: ", subjectBox));
        add(createLabeledComboBox("Jahrgangsstufe: ", gradeBox));

        // Titel + Button in BorderLayout für saubere Anordnung
        logger.fine("Creating title panel...");
        JPanel titlePanel = new JPanel(new BorderLayout());
        JLabel title = new JLabel("Themen");
        JButton addButton = new JButton("+");

        addButton.addActionListener(addTopicCallback);
        titlePanel.setPreferredSize(FIELD_SIZE);
        titlePanel.setMaximumSize(FIELD_SIZE);
        titlePanel.setMinimumSize(FIELD_SIZE);

        titlePanel.add(title, BorderLayout.WEST);
        titlePanel.add(addButton, BorderLayout.EAST);
        add(titlePanel);
    }

    private JPanel createLabeledComboBox(String labelText, JComboBox<?> comboBox) {
        logger.fine("Creating combo box: " + labelText);
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.LINE_AXIS));

        JLabel label = new JLabel(labelText);
        comboBox.setPreferredSize(FIELD_SIZE);
        comboBox.setMaximumSize(FIELD_SIZE);
        comboBox.setMinimumSize(FIELD_SIZE);

        panel.add(label);
        panel.add(Box.createHorizontalStrut(5)); // Abstand
        panel.add(comboBox);

        return panel;
    }
}