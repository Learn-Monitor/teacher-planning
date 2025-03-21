package de.morgeluk.diagrams;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.text.DecimalFormat;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;

import de.morgeluk.diagrams.gui.BarChartPanel;
import de.morgeluk.diagrams.gui.list.TopicListPanel;
import de.morgeluk.diagrams.model.Topic;

public class App extends JFrame {
    public static final DecimalFormat TOPIC_PERCENTAGE_FORMAT = new DecimalFormat("##");
    public static final DecimalFormat PERCENTAGE_FORMAT = new DecimalFormat("##.##");
    public static final FileNameExtensionFilter LPT_FILTER = new FileNameExtensionFilter("Lehrerplanungstool", "lpt");
    private final TopicListPanel topicListPanel = new TopicListPanel(this, State.get().getTopics());
    public App() {
        super("Grafiken");
        this.setDefaultCloseOperation(EXIT_ON_CLOSE);

        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("Datei");
        JMenuItem saveFile = new JMenuItem("Speichern");
        JMenuItem loadFile = new JMenuItem("Importieren");
        JMenuItem newFile = new JMenuItem("Neu");

        saveFile.addActionListener(this::saveFile);
        loadFile.addActionListener(this::loadFile);
        newFile.addActionListener(this::reset);

        fileMenu.add(saveFile);
        fileMenu.add(loadFile);
        fileMenu.add(newFile);
        menuBar.add(fileMenu);
        add(menuBar, BorderLayout.NORTH);

        add(new BarChartPanel(this), BorderLayout.CENTER);
        add(topicListPanel, BorderLayout.EAST);
        pack();
        setSize(new Dimension(1500, getHeight()));
    }

    private boolean writeFile(File file) {
        System.out.println("Writing file...");
        try (BufferedWriter out = new BufferedWriter(new FileWriter(file))) {
            out.write(topicListPanel.getSubject());
            out.write("\n");
            out.write(String.valueOf(topicListPanel.getGrade()));
            out.write("\n");
            for (Topic topic : State.get().getTopics()) {
                out.write(topic.serialize());
                out.write("\n");
            }
            return true;
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Fehler: " + e, "Datei konnte nicht beschrieben werden", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
    private boolean readFile(File file) {
        System.out.println("Reading file...");
        try (BufferedReader in = new BufferedReader(new FileReader(file))) {
            clear();
            int i = 0;
            for (String line : in.lines().toList()) {
                line = line.replace("\n", "");
                if (i == 0) {
                    topicListPanel.setSubject(line);
                } else if (i == 1) {
                    topicListPanel.setGrade(Integer.parseInt(line));
                } else {
                    State.get().getTopics().add(Topic.fromSerialized(line));
                }
                i++;
            }
            invalidate();
            repaint();
            return true;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Fehler: " + e, "Datei konnte nicht beschrieben werden", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
            return false;
        }
    }
    private boolean saveFile(ActionEvent e) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(LPT_FILTER);
        fileChooser.showSaveDialog(this);
        File selected = fileChooser.getSelectedFile();
        if (selected == null) {
            return false;
        } else if (!selected.getName().contains(".")) {
            selected = new File(selected.getAbsolutePath() + ".lpt");
        }
        return writeFile(selected);
    }
    private boolean loadFile(ActionEvent e) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(LPT_FILTER);
        fileChooser.showOpenDialog(this);
        File selected = fileChooser.getSelectedFile();
        if (selected == null) {
            return false;
        }
        readFile(selected);
        return true;
    }
    private void clear() {
        State.get().getTopics().clear();
    }
    private void reset(ActionEvent e) {
        int option = JOptionPane.showConfirmDialog(this, "Jetziges Projekt vorher speichern?");
        switch (option) {
            case 0:
                if (!saveFile(e)) {
                    break;
                }
            case 1:
                clear();
                revalidate();
                repaint();
                break;
            case 2:
            case -1:
            default:
                // cancelled
                break;
        }
    }

    public static void main(String[] args) {
        App app = new App();
        app.setVisible(true);
    }
}
