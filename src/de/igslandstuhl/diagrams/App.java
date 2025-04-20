package de.igslandstuhl.diagrams;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.text.DecimalFormat;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;

import de.igslandstuhl.diagrams.gui.BarChartPanel;
import de.igslandstuhl.diagrams.gui.list.TopicListPanel;
import de.igslandstuhl.diagrams.model.Topic;

public class App extends JFrame {
    public static final String TOPIC_DELIMITER = "\n";
    public static final String TITLE_DELIMITER = "¶";
    public static final String TASK_TITLE_DELIMITER = "\\|";
    public static final String TASK_DELIMITER = "¤";
    public static final DecimalFormat TOPIC_PERCENTAGE_FORMAT = new DecimalFormat("##");
    public static final DecimalFormat PERCENTAGE_FORMAT = new DecimalFormat("##.##");
    public static final FileNameExtensionFilter LPT_FILTER = new FileNameExtensionFilter("Lehrerplanungstool", "lpt");
    private static final Logger logger = Logger.getLogger("App");
    private final TopicListPanel topicListPanel = new TopicListPanel(this, State.get().getTopics());
    public App() {
        super("Grafiken");
        this.setDefaultCloseOperation(EXIT_ON_CLOSE);

        logger.info("Creating menu bar...");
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

        logger.info("Creating bar chart panel...");
        add(new BarChartPanel(this), BorderLayout.CENTER);
        logger.info("Creating sidebar...");
        add(topicListPanel, BorderLayout.EAST);
        pack();
        setSize(new Dimension(1500, getHeight()));
    }

    private boolean writeFile(File file) {
        logger.info("Writing file " + file.getName() + "...");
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
            JOptionPane.showMessageDialog(this, "Fehler beim Schreiben der Datei: " + e.getCause() + " (vermutlich hast du keinen Zugriff auf den Ordner, in den du die Datei schieben willst)", "Datei konnte nicht beschrieben werden", JOptionPane.ERROR_MESSAGE);
            logger.warning("Exception during File writing: " + e);
            e.printStackTrace();
            return false;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Unbekannter Fehler: " + e + " (Dies ist vermutlich ein Programmfehler, bitte melden)", "Datei konnte nicht beschrieben werden", JOptionPane.ERROR_MESSAGE);
            logger.severe("Exception during File writing: " + e);
            e.printStackTrace();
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
            State.get().adjustRatios();
            invalidate();
            repaint();
            return true;
        } catch (FileNotFoundException e) {
            JOptionPane.showMessageDialog(this, "Datei nicht gefunden: " + file, "Datei konnte nicht beschrieben werden", JOptionPane.ERROR_MESSAGE);
            logger.warning("Exception opening File " + file + ": " + e);
            e.printStackTrace();
            return false;
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Fehler beim Schreiben der Datei: " + e.getCause() + " (vermutlich hast du keinen Zugriff auf die Datei)", "Datei konnte nicht beschrieben werden", JOptionPane.ERROR_MESSAGE);
            logger.warning("Exception opening File " + file + ": " + e);
            e.printStackTrace();
            return false;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Fehler beim einlesen: " + e + " (Dies ist vermutlich ein Programmfehler, bitte melden)", "Datei konnte nicht beschrieben werden", JOptionPane.ERROR_MESSAGE);
            logger.severe("Exception opening File " + file + ": " + e);
            e.printStackTrace();
            return false;
        }
    }
    private boolean saveFile(ActionEvent e) {
        logger.info("Saving...");
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(LPT_FILTER);
        fileChooser.showSaveDialog(this);
        File selected = fileChooser.getSelectedFile();
        logger.fine("File selected: " + selected);
        if (selected == null) {
            return false;
        } else if (!selected.getName().contains(".")) {
            selected = new File(selected.getAbsolutePath() + ".lpt");
        }
        if (writeFile(selected)) {
            logger.info("Successfully saved file");
            return true;
        } else {
            logger.info("Saving process cancelled");
            return false;
        }
    }
    private boolean loadFile(ActionEvent e) {
        logger.info("Loading file...");
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(LPT_FILTER);
        fileChooser.showOpenDialog(this);
        File selected = fileChooser.getSelectedFile();
        logger.fine("File selected: " + selected);
        if (selected == null) {
            return false;
        }
        if (readFile(selected)) {
            logger.info("Successfully loaded file");
            return true;
        } else {
            logger.info("Loading process cancelled");
            return false;
        }
    }
    private void clear() {
        logger.info("Clearing topics...");
        State.get().getTopics().clear();
    }
    private void reset(ActionEvent e) {
        logger.info("Resetting");
        int option = JOptionPane.showConfirmDialog(this, "Jetziges Projekt vorher speichern?");
        switch (option) {
            case 0:
                if (!saveFile(e)) {
                    logger.info("Resetting cancelled");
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
                logger.info("Resetting cancelled");
                break;
        }
    }

    public static void main(String[] args) throws IOException {
        App app = null;
        try {
            logger.setLevel(Level.ALL);
            logger.info("Creating Window...");
            app = new App();
            logger.info("Window is being displayed...");
            app.setVisible(true);
        } catch (Exception e) {
            logger.severe("Uncaught exception: " + e);
            e.printStackTrace();
            try {
                app.setVisible(false);
            } catch (NullPointerException e1) {}
            System.out.println("Fatal Error");
            System.out.println("Enter drücken um Programm zu beenden...");
            System.in.read();
            System.exit(-1);
        }
    }
}
