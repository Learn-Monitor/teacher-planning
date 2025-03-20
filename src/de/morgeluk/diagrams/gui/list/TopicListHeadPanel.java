package de.morgeluk.diagrams.gui.list;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.ActionListener;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class TopicListHeadPanel extends JPanel {
    private static final String[] SUBJECTS = new String[] {"Deutsch", "Englisch", "Mathematik", "Naturwissenschaften", "Gesellschaftslehre", "Bildende Kunst", "Musik", "Religion", "Ethik", "Sport"};
    private static final Integer[] GRADES = new Integer[] {5,6,7,8,9,10};
    public TopicListHeadPanel(ActionListener addTopicCallback) {
        setLayout(new BoxLayout(this, BoxLayout.PAGE_AXIS));
        
        // Gemeinsame Größe für beide Textfelder
        Dimension fieldSize = new Dimension(200, 30);

        // Erstes Panel für "Fach"
        JPanel subjectBar = new JPanel();
        subjectBar.setLayout(new BoxLayout(subjectBar, BoxLayout.LINE_AXIS));
        JLabel subjectLabel = new JLabel("Fach: ");
        JComboBox<String> subjectField = new JComboBox<>(SUBJECTS);
        subjectField.setPreferredSize(fieldSize);
        subjectField.setMaximumSize(fieldSize);
        subjectField.setMinimumSize(fieldSize);
        subjectBar.add(subjectLabel);
        subjectBar.add(Box.createHorizontalStrut(5)); // Abstand
        subjectBar.add(subjectField);
        add(subjectBar);

        // Zweites Panel für "Jahrgangsstufe"
        JPanel gradeBar = new JPanel();
        gradeBar.setLayout(new BoxLayout(gradeBar, BoxLayout.LINE_AXIS));
        JLabel gradeLabel = new JLabel("Jahrgangsstufe: ");
        JComboBox<Integer> gradeField = new JComboBox<>(GRADES);
        gradeField.setPreferredSize(fieldSize);
        gradeField.setMaximumSize(fieldSize);
        gradeField.setMinimumSize(fieldSize);
        gradeBar.add(gradeLabel);
        gradeBar.add(Box.createHorizontalStrut(5)); // Abstand
        gradeBar.add(gradeField);
        add(gradeBar);
        
        JPanel titlePanel = new JPanel(new BorderLayout());
        JLabel title = new JLabel("Themen");
        JButton addButton = new JButton("+");
        addButton.addActionListener(addTopicCallback);
        titlePanel.add(title, BorderLayout.WEST);
        titlePanel.add(addButton, BorderLayout.EAST);
        add(titlePanel);

        add(title, BorderLayout.WEST);
        add(addButton, BorderLayout.EAST);
    }
}
