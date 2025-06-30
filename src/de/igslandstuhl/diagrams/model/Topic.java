package de.igslandstuhl.diagrams.model;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.logging.Logger;

import de.igslandstuhl.diagrams.App;
import de.igslandstuhl.diagrams.State;

public class Topic {
    private static Color colorFromHex(String hexCode) {
        return new Color(Integer.valueOf(hexCode.substring(1,3), 16), Integer.valueOf(hexCode.substring(3,5), 16), Integer.valueOf(hexCode.substring(5, 7), 16));
    }
    public enum Level {
        LEVEL1(1, 0.45, colorFromHex("#D2B48C"), "Wanderer"),
        LEVEL2(2, 0.35, colorFromHex("#1E90FF"), "Bergsteiger"),
        LEVEL3(3, 0.20, colorFromHex("#FFD700"), "Gipfelstürmer")
        ;
        private final int number;
        private final double ratio;
        private final Color color;
        private final String name;

        Level(int number, double ratio, Color color, String name) {
            this.number = number;
            this.ratio = ratio;
            this.color = color;
            this.name = name;
        }

        public int getNumber() {
            return number;
        }

        public double getRatio() {
            return ratio;
        }

        public static Level ofNumber(int number) {
            switch (number) {
                case 1:
                    return LEVEL1;
                case 2:
                    return LEVEL2;
                case 3:
                    return LEVEL3;
                default:
                    throw new IllegalArgumentException("Topic.Level: " + number + "not in range [1,3]");
            }
        }

        @Override
        public String toString() {
            return name;
        }
    }
    private static final Logger logger = Logger.getLogger("App/Topic");

    private final List<Task> tasksLevel1 = new ArrayList<>();
    private final List<Task> tasksLevel2 = new ArrayList<>();
    private final List<Task> tasksLevel3 = new ArrayList<>();

    private double ratio;
    public void setRatio(double ratio) {
        if (ratio > 1 || ratio <= 0) {
            throw new IllegalArgumentException("Ratio must be greater than 0 and lower or equal to 1");
        }
        this.ratio = ratio;
    }

    public int getNumber() {
        return State.get().getTopics().indexOf(this) + 1;
    }

    private String name;
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

    public Topic(String name, int number, double ratio) {
        logger.info("Creating new topic " + name + "...");
        this.name = name;
        this.ratio = ratio;
    }

    public double getRatio() {
        return ratio;
    }

    public int getTasksLevel1() {
        return tasksLevel1.size();
    }

    public int getTasksLevel2() {
        return tasksLevel2.size();
    }

    public int getTasksLevel3() {
        return tasksLevel3.size();
    }

    public int numberOfTasks(Level level) {
        switch (level) {
            case LEVEL1:
                return getTasksLevel1();
            case LEVEL2:
                return getTasksLevel2();
            case LEVEL3:
            default:
                return getTasksLevel3();
        }
    }

    public List<Task> getTasks(Level level) {
        switch (level) {
            case LEVEL1:
                return tasksLevel1;
            case LEVEL2:
                return tasksLevel2;
            case LEVEL3:
            default:
                return tasksLevel3;
        }
    }

    public void paintBar(Graphics2D g, int startX, int startY, int width, int height) {
        logger.fine("Drawing topic " + name + "...");
        Font defaultFont = g.getFont();
        Font percentageFont = new Font("Times New Roman", Font.BOLD, 15);
        Font taskFont = new Font("Arial", Font.BOLD, 12); // Font für die Aufgaben-Nummer
    
        for (Level level : Level.values()) {
            int partLength = (int) (width * level.ratio);
            g.setColor(level.color);
            g.fillRect(startX, startY, partLength, height);

            int tasks = numberOfTasks(level);
            int actualTask = 1;
            if (tasks != 0) {
                int taskLength = partLength / tasks;
                for (int i = 0; i <= tasks; i++) {
                    g.setColor(Color.BLACK);
                    g.drawLine(startX + i * taskLength, startY, startX + i * taskLength, startY + height);
    
                    if (i > 0) {
                        String taskText = this.getNumber() + "." + level.getNumber() + "." + actualTask;
                        String percentageText = App.PERCENTAGE_FORMAT.format(getTasks(level).get(actualTask - 1).getPercentage()) + "%";

                        // Position für taskText (oben auf dem Balken)
                        int textX = startX + i * taskLength - taskLength / 2;
                        int textY = startY - 5;

                        // taskText oben auf den Balken zeichnen
                        g.setFont(taskFont);
                        FontMetrics fm = g.getFontMetrics();
                        int textWidth = fm.stringWidth(taskText);
                        g.drawString(taskText, textX - textWidth / 2, textY);

                        
                        // Position für percentageText (gedreht in der Mitte des Balkens)
                        int centerX = startX + i * taskLength - taskLength / 2;
                        int centerY = startY + height / 2;
    
                        // Drehtransformation setzen
                        int percentageWidth = fm.stringWidth(percentageText);
                        int percentageHeight = fm.getHeight();
                        int percentageDescent = fm.getDescent();
                        AffineTransform originalTransform = g.getTransform();
                        AffineTransform rotateTransform = new AffineTransform(originalTransform);
                        rotateTransform.translate(centerX, centerY);
                        rotateTransform.rotate(-Math.PI / 2);
                        g.setTransform(rotateTransform);

                        double[] dist = new double[2];
                        rotateTransform.transform(new double[]{(double)centerX, (double)centerY}, 0, dist, 0, 1);

                        // Prozentzahl im Balken platzieren
                        g.setFont(percentageFont);
                        g.drawString(percentageText, -percentageWidth / 2, percentageHeight / 2 - percentageDescent);

                        // Rückkehr zur ursprünglichen Transformation
                        g.setTransform(originalTransform);
                        g.setFont(defaultFont);

                        actualTask++;
                    }
                }
            }
            startX += partLength;
        }
    }

    public String serialize() {
        logger.fine("Serializing Topic " + name);
        StringBuilder builder = new StringBuilder();
        builder.append(name);
        builder.append(App.TASK_DELIMITER);
        builder.append(App.PERCENTAGE_FORMAT.format(ratio).replace(",", "."));
        builder.append(App.TITLE_DELIMITER);
        Consumer<Task> appendTask = (t) -> {builder.append(t.serialize());builder.append(App.TASK_DELIMITER);};
        tasksLevel1.forEach(appendTask);
        tasksLevel2.forEach(appendTask);
        tasksLevel3.forEach(appendTask);
        return builder.toString();
    }

    public static Topic fromSerialized(String serialized) {
        logger.fine("Loading topic from String: " + serialized);
        String[] parts = serialized.split(App.TITLE_DELIMITER);

        logger.finer("Splitting topic string into parts: " + parts.length);
        logger.finer("Reading general info from part 0: " + parts[0]);
        String[] generalInfo = parts[0].split(App.TASK_DELIMITER);
        if (generalInfo.length != 2) {
            throw new SerializationException("Topic is not serialized correctly: '" + serialized + "'. Expected format: 'name" + App.TASK_DELIMITER + "ratio'");
        }
        String name = generalInfo[0];
        logger.finest("Topic name: " + name);
        if (name.isEmpty()) {
            throw new SerializationException("Topic name is empty in serialized string: '" + serialized + "'");
        }
        double ratio = Double.parseDouble(generalInfo[1]);
        logger.finest("Topic ratio: " + ratio);
        if (ratio <= 0 || ratio > 1) {
            throw new SerializationException("Topic ratio must be greater than 0 and lower or equal to 1, but was: " + ratio + " in serialized string: '" + serialized + "'");
        }

        logger.finer("Creating new Topic object with name: " + name + ", ratio: " + ratio);
        Topic topic = new Topic(name, State.get().getTopics().size() + 1, ratio);

        if (parts.length > 1) {
            logger.finer("Reading tasks from part 1: " + parts[1]);
            String[] tasks = parts[1].split(App.TASK_DELIMITER);

            logger.finer("Found " + tasks.length + " tasks in topic " + name);

            List<Task> taskList = new ArrayList<>();
            for (String s : tasks) {
                if (s != "") {
                    taskList.add(Task.fromSerialized(topic, s));
                }
            }

            logger.finer("Adding " + taskList.size() + " tasks to topic " + name);
            if (taskList.isEmpty()) {
                logger.warning("No tasks found for topic " + name + ". If the topic is intended to have no tasks, you can ignore this warning.");
            }

            for (Task task : taskList) {
                switch (task.getLevel()) {
                    case LEVEL1:
                        topic.tasksLevel1.add(task);
                        break;
                    case LEVEL2:
                        topic.tasksLevel2.add(task);
                        break;
                    case LEVEL3:
                        topic.tasksLevel3.add(task);
                        break;
                    default:
                        throw new IllegalStateException("Unknown task level: " + task.getLevel());
                }
            }
        } else {
            logger.warning("No task list found for topic " + name + ". This is probably an error in the serialization.");
        }

        return topic;
    }

    @Override
    public String toString() {
        return getNumber() + ": " + name;
    }
}