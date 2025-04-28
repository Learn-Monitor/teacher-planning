package de.igslandstuhl.diagrams.gui.list;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.logging.Logger;

import javax.swing.*;

import de.igslandstuhl.diagrams.model.Task;
import de.igslandstuhl.diagrams.model.Topic;
import de.igslandstuhl.diagrams.model.Topic.Level;

public class TopicLevelPanel extends JPanel {
    private static final Logger logger = Logger.getLogger("App/TopicLevelPanel");
    private final Topic topic;
    private final Topic.Level level;
    private final DefaultListModel<Task> tasks = new DefaultListModel<>();
    private final JList<Task> list = new JList<>(tasks);
    private final JScrollPane scrollPane = new JScrollPane(list);
    private final JFrame toplevelFrame;

    public TopicLevelPanel(JFrame toplevelFrame, Topic topic, Level level) {
        logger.info("Creating new TopicLevelPanel (topic: " + topic + ", level: " + level + ")...");
        this.toplevelFrame = toplevelFrame;
        this.topic = topic;
        this.level = level;

        logger.finer("Adding all tasks");
        tasks.addAll(topic.getTasks(level));

        logger.finest("Setting layout...");
        setLayout(new BorderLayout());

        logger.fine("Adding Title Panel");
        // Titel + Buttons-Leiste
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.LINE_AXIS));

        JLabel label = new JLabel(level.toString());
        titlePanel.add(label);
        titlePanel.add(Box.createHorizontalGlue()); // Abstand zwischen Label und Buttons

        logger.fine("Adding action buttons...");
        JButton addTask = new JButton("+");
        JButton editTask = new JButton("✎");
        JButton removeTask = new JButton("-");
        JButton moveTaskUp = new JButton("↑");
        JButton moveTaskDown = new JButton("↓");
        addTask.addActionListener(this::addNewTask);
        editTask.addActionListener(this::editSelectedTask);
        removeTask.addActionListener(this::removeSelectedTasks);
        moveTaskUp.addActionListener(e -> moveSelectedTask(-1));
        moveTaskDown.addActionListener(e -> moveSelectedTask(1));

        titlePanel.add(addTask);
        titlePanel.add(editTask);
        titlePanel.add(removeTask);
        titlePanel.add(moveTaskUp);
        titlePanel.add(moveTaskDown);

        add(titlePanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        updateScrollPaneSize();
        logger.info("TopicLevelPanel created");
    }

    private void updateScrollPaneSize() {
        logger.info("Updating scroll panel size");
        list.setVisibleRowCount(tasks.size());
        scrollPane.setPreferredSize(new Dimension(getWidth(), list.getPreferredSize().height + 5));
        Dimension toplevelDimension = toplevelFrame.getSize();
        this.setPreferredSize(new Dimension(getWidth(), scrollPane.getPreferredSize().height + 40));
        toplevelFrame.pack();
        toplevelFrame.setSize(toplevelDimension);
    }

    private Task showTaskDialog(String init) {
        logger.fine("Showing task dialog...");
        String name = JOptionPane.showInputDialog("Name:", init);
        if (name != null) {
            return new Task(topic, name, level);
        } else {
            logger.fine("User pressed cancel...");
            throw new IllegalStateException("user pressed cancel");
        }
    }

    public void addNewTask(ActionEvent e) {
        logger.info("Adding new Task...");
        try {
            Task newTask = showTaskDialog("");
            int index = list.getSelectedIndex() == -1 ? tasks.size() : list.getSelectedIndex();
            topic.getTasks(level).add(index, newTask);
            tasks.add(index, newTask);
            updateScrollPaneSize();
            list.setSelectedValue(null, false);
        } catch (IllegalStateException exc) {
            // Cancel wurde gedrückt
        }
    }

    public void editSelectedTask(ActionEvent e) {
        logger.info("Editing selected task...");
        try {
            int selectedIndex = list.getSelectedIndex();
            if (selectedIndex < 0) return;

            Task newTask = showTaskDialog(list.getSelectedValue().getName());
            topic.getTasks(level).set(selectedIndex, newTask);
            tasks.set(selectedIndex, newTask);
        } catch (IllegalStateException exc) {
            logger.info("Illegal State exception: " + exc);
            exc.printStackTrace();
        }
    }

    public void removeSelectedTasks(ActionEvent e) {
        logger.info("Removing task...");
        for (Task t : list.getSelectedValuesList()) {
            tasks.removeElement(t);
            topic.getTasks(level).remove(t);
        }
        updateScrollPaneSize();
    }

    private void moveSelectedTask(int amount) {
        int selectedIndex = list.getSelectedIndex();
        if (tasks.size() > 1 && (selectedIndex != 0 || amount > 0) && (selectedIndex < tasks.size() - 1 || amount < 0)){
            Task selectedTask = tasks.remove(selectedIndex);
            tasks.insertElementAt(selectedTask, selectedIndex + amount);
            java.util.List<Task> internList = topic.getTasks(level);
            internList.remove(selectedTask);
            internList.add(selectedIndex + amount, selectedTask);
            list.setSelectedValue(selectedTask, true);
        }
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