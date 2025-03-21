package de.morgeluk.diagrams.gui.list;

import java.awt.*;
import java.awt.event.ActionEvent;
import javax.swing.*;

import de.morgeluk.diagrams.model.Task;
import de.morgeluk.diagrams.model.Topic;
import de.morgeluk.diagrams.model.Topic.Level;

public class TopicLevelPanel extends JPanel {
    private final Topic topic;
    private final Topic.Level level;
    private final DefaultListModel<Task> tasks = new DefaultListModel<>();
    private final JList<Task> list = new JList<>(tasks);
    private final JScrollPane scrollPane = new JScrollPane(list);
    private final JFrame toplevelFrame;

    public TopicLevelPanel(JFrame toplevelFrame, Topic topic, Level level) {
        this.toplevelFrame = toplevelFrame;
        this.topic = topic;
        this.level = level;

        tasks.addAll(topic.getTasks(level));

        setLayout(new BorderLayout());

        // Titel + Buttons-Leiste
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.LINE_AXIS));

        JLabel label = new JLabel(level.toString());
        titlePanel.add(label);
        titlePanel.add(Box.createHorizontalGlue()); // Abstand zwischen Label und Buttons

        JButton addTask = new JButton("+");
        JButton editTask = new JButton("✎");
        JButton removeTask = new JButton("-");
        addTask.addActionListener(this::addNewTask);
        editTask.addActionListener(this::editSelectedTask);
        removeTask.addActionListener(this::removeSelectedTasks);

        titlePanel.add(addTask);
        titlePanel.add(editTask);
        titlePanel.add(removeTask);

        add(titlePanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        updateScrollPaneSize();
    }

    private void updateScrollPaneSize() {
        list.setVisibleRowCount(tasks.size());
        scrollPane.setPreferredSize(new Dimension(getWidth(), list.getPreferredSize().height + 5));
        Dimension toplevelDimension = toplevelFrame.getSize();
        this.setPreferredSize(new Dimension(getWidth(), scrollPane.getPreferredSize().height + 40));
        toplevelFrame.pack();
        toplevelFrame.setSize(toplevelDimension);
    }

    private Task showTaskDialog() {
        String name = JOptionPane.showInputDialog("Name:");
        if (name != null) {
            return new Task(topic, name, level);
        } else {
            throw new IllegalStateException("user pressed cancel");
        }
    }

    public void addNewTask(ActionEvent e) {
        try {
            Task newTask = showTaskDialog();
            int index = list.getSelectedIndex() == -1 ? tasks.size() : list.getSelectedIndex();
            topic.getTasks(level).add(index, newTask);
            tasks.add(index, newTask);
            updateScrollPaneSize();
        } catch (IllegalStateException exc) {
            // Cancel wurde gedrückt
        }
    }

    public void editSelectedTask(ActionEvent e) {
        try {
            int selectedIndex = list.getSelectedIndex();
            if (selectedIndex < 0) return;

            Task newTask = showTaskDialog();
            topic.getTasks(level).set(selectedIndex, newTask);
            tasks.set(selectedIndex, newTask);
        } catch (IllegalStateException exc) {
            // Cancel wurde gedrückt
        }
    }

    public void removeSelectedTasks(ActionEvent e) {
        for (Task t : list.getSelectedValuesList()) {
            tasks.removeElement(t);
            topic.getTasks(level).remove(t);
        }
        updateScrollPaneSize();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Gegenstandsliste");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(300, 300);
            frame.setContentPane(new TopicLevelPanel(frame, new Topic("Test", 0, 1), Topic.Level.LEVEL1));
            frame.setVisible(true);
        });
    }
}