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
import java.io.PrintWriter;
import java.io.StringWriter;
import java.text.DecimalFormat;
import java.util.Locale;
import java.util.logging.ConsoleHandler;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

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
    private static final String LOG_DIR_NAME = "_lpt_logs";
    private static String logFilePath;

    // Logger setup
    static {
        try {
            // Create logs directory in user home
            String userHome = System.getProperty("user.home");
            Path logDir = Paths.get(userHome, LOG_DIR_NAME);
            if (!Files.exists(logDir)) {
                Files.createDirectories(logDir);
            }
            // Create a new log file for each session with timestamp
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            logFilePath = logDir.resolve("app_" + timestamp + ".log").toString();

            // Remove default handlers
            Logger rootLogger = Logger.getLogger("");
            for (java.util.logging.Handler h : rootLogger.getHandlers()) {
                rootLogger.removeHandler(h);
            }
            // File handler for all log levels
            FileHandler fh = new FileHandler(logFilePath, false); // false = overwrite each session
            fh.setFormatter(new SimpleFormatter());
            fh.setLevel(Level.ALL);
            rootLogger.addHandler(fh);
            // Console handler for all log levels
            ConsoleHandler ch = new ConsoleHandler();
            ch.setFormatter(new SimpleFormatter());
            ch.setLevel(Level.ALL);
            rootLogger.addHandler(ch);
            rootLogger.setLevel(Level.ALL);
            rootLogger.setUseParentHandlers(false);
        } catch (IOException e) {
            System.err.println("Could not set up file logging: " + e);
        }
        // Restrict Swing loggers to INFO and higher because they are too verbose
        Logger.getLogger("javax.swing").setLevel(Level.INFO);
        Logger.getLogger("javax.swing.plaf").setLevel(Level.INFO);
        Logger.getLogger("javax.swing.event").setLevel(Level.INFO);
        Logger.getLogger("sun.awt").setLevel(Level.INFO);
        Logger.getLogger("java.awt").setLevel(Level.INFO);
    }
    private final TopicListPanel topicListPanel = new TopicListPanel(this, State.get().getTopics());
    public App() {
        super("Grafiken");
        this.setDefaultCloseOperation(DO_NOTHING_ON_CLOSE); // Change from EXIT_ON_CLOSE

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

        // Add window listener to prompt for save on close
        this.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                int option = JOptionPane.showConfirmDialog(
                    App.this,
                    "Möchten Sie das aktuelle Projekt vor dem Beenden speichern?",
                    "Beenden bestätigen",
                    JOptionPane.YES_NO_CANCEL_OPTION
                );
                if (option == JOptionPane.YES_OPTION) {
                    if (saveFile(null)) {
                        System.exit(0);
                    } else {
                        logger.warning("Save cancelled, not exiting.");
                        // Open a dialog to show the log file
                        JOptionPane.showMessageDialog(App.this, "Fehler beim Speichern. Bitte überprüfen Sie die Logdatei für Details. Melden Sie sich an Ihren Administrator.", "Fehler", JOptionPane.ERROR_MESSAGE);
                        showLogFileDialog("Fehlerprotokoll");
                    }
                } else if (option == JOptionPane.NO_OPTION) {
                    System.exit(0);
                }
                // CANCEL or close dialog: do nothing
            }
        });
    }

    private void showLogFileDialog(String message) {
        try {
            StringBuilder logContent = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new FileReader(logFilePath))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    logContent.append(line).append("\n");
                }
            }
            JTextArea textArea = new JTextArea(logContent.toString(), 30, 80);
            textArea.setEditable(false);
            JScrollPane scrollPane = new JScrollPane(textArea);
            JOptionPane.showMessageDialog(this, scrollPane, message + "(" + logFilePath + ")", JOptionPane.ERROR_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Fehler beim Lesen der Logdatei: " + ex, "Logdatei konnte nicht angezeigt werden", JOptionPane.ERROR_MESSAGE);
        }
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
            logger.warning("Exception during File writing: " + e);
            logException(e);
            JOptionPane.showMessageDialog(this, "Fehler beim Schreiben der Datei: " + e.getCause() + " (vermutlich hast du keinen Zugriff auf den Ordner, in den du die Datei schieben willst)", "Datei konnte nicht beschrieben werden", JOptionPane.ERROR_MESSAGE);
            showLogFileDialog("Fehlerprotokoll");
            return false;
        } catch (Exception e) {
            logger.severe("Exception during File writing: " + e);
            logException(e);
            JOptionPane.showMessageDialog(this, "Unbekannter Fehler: " + e + " (Dies ist vermutlich ein Programmfehler, bitte melden)", "Datei konnte nicht beschrieben werden", JOptionPane.ERROR_MESSAGE);
            showLogFileDialog("Fehlerprotokoll");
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
            logger.warning("Exception opening File " + file + ": " + e);
            logException(e);
            JOptionPane.showMessageDialog(this, "Datei nicht gefunden: " + file, "Datei konnte nicht beschrieben werden", JOptionPane.ERROR_MESSAGE);
            showLogFileDialog("Fehlerprotokoll");
            return false;
        } catch (IOException e) {
            logger.warning("Exception opening File " + file + ": " + e);
            logException(e);
            JOptionPane.showMessageDialog(this, "Fehler beim Schreiben der Datei: " + e.getCause() + " (vermutlich hast du keinen Zugriff auf die Datei)", "Datei konnte nicht beschrieben werden", JOptionPane.ERROR_MESSAGE);
            showLogFileDialog("Fehlerprotokoll");
            return false;
        } catch (Exception e) {
            logger.severe("Exception opening File " + file + ": " + e);
            logException(e);
            JOptionPane.showMessageDialog(this, "Fehler beim einlesen: " + e + " (Dies ist vermutlich ein Programmfehler, bitte melden)", "Datei konnte nicht beschrieben werden", JOptionPane.ERROR_MESSAGE);
            showLogFileDialog("Fehlerprotokoll");
            return false;
        }
    }

    private void logException(Exception e) {
        StringWriter sw = new StringWriter();
        e.printStackTrace(new PrintWriter(sw));
        logger.severe(sw.toString());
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
        Locale.setDefault(Locale.ENGLISH); // Force English locale for logging and formatting
        App app = null;
        try {
            logger.setLevel(Level.ALL);
            logger.info("Creating Window...");
            app = new App();
            logger.info("Window is being displayed...");
            app.setVisible(true);
        } catch (Exception e) {
            logger.severe("Uncaught exception: " + e);
            StringWriter sw = new StringWriter();
            e.printStackTrace(new PrintWriter(sw));
            logger.severe(sw.toString());
            try {
                if (app != null) {
                    app.showLogFileDialog("Fehlerprotokoll");
                    app.setVisible(false);
                }
            } catch (NullPointerException e1) {}
            System.out.println("Fatal Error");
            System.out.println("Enter drücken um Programm zu beenden...");
            System.in.read();
            System.exit(-1);
        }
    }
}
