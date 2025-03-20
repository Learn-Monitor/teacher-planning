package de.morgeluk.diagrams.gui.list;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.ActionEvent;

import javax.swing.DefaultListModel;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;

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

        JLabel label = new JLabel(level.toString());

        scrollPane.setAlignmentX(LEFT_ALIGNMENT);

        JMenuBar menuBar = new JMenuBar();
        
        JMenuItem addTask = new JMenuItem("+");
        JMenuItem editTask = new JMenuItem("✎");
        JMenuItem removeTask = new JMenuItem("-");
        menuBar.add(addTask);
        menuBar.add(editTask);
        menuBar.add(removeTask);
        menuBar.setAlignmentX(LEFT_ALIGNMENT);

        addTask.addActionListener(this::addNewTask);
        editTask.addActionListener(this::editSelectedTask);
        removeTask.addActionListener(this::removeSelectedTasks);
        
        add(label, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(menuBar, BorderLayout.SOUTH);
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
            // System.out.println("cancelled creation of new task");
        }
    }

    public void editSelectedTask(ActionEvent e) {
        try {
            int selectedIndex = list.getSelectedIndex();
            Task newTask = showTaskDialog();

            topic.getTasks(level).remove(selectedIndex);
            topic.getTasks(level).add(selectedIndex, newTask);
            
            tasks.remove(selectedIndex);
            tasks.add(selectedIndex, newTask);
        } catch (IllegalStateException exc) {
            // System.out.println("cancelled editing of task");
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
