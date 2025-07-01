package de.igslandstuhl.diagrams.model;

import java.util.logging.Logger;

import de.igslandstuhl.diagrams.App;
import de.igslandstuhl.diagrams.model.Topic.Level;

public class Task {
    private static final Logger logger = Logger.getLogger("App/Task");
    private final Topic topic;
    private final String name;
    private final Topic.Level level;

    public Task(Topic topic, String name, Topic.Level level) {
        logger.info("Creating new task \""+ name + "\"...");
        this.topic = topic;
        this.name = name;
        this.level = level;
    }

    public Topic getTopic() {
        return topic;
    }
    public String getName() {
        return name;
    }
    public Topic.Level getLevel() {
        return level;
    }

    public double getPercentage() {
        int totalTasks = topic.getTasks(level).size();
        return level.getRatio() / totalTasks * topic.getRatio() * 100;
    }

    @Override
    public String toString() {
        return topic.getNumber() + "." + level.getNumber() + "." + (topic.getTasks(level).indexOf(this) + 1) + ": " + name + " - " + App.PERCENTAGE_FORMAT.format(getPercentage()) + "%";
    }

    public String serialize() {
        logger.finest("Serializing task " + name);
        return name + "|" + level.getNumber();
    }
    public static Task fromSerialized(Topic topic, String serialized) {
        logger.finest("Loading task from String " + serialized);
        String[] parts = serialized.split(App.TASK_TITLE_DELIMITER);
        String name = parts[0];
        Level level = Level.ofNumber(Integer.parseInt(parts[1]));
        if (true) throw new IllegalStateException("Test exception for debugging purposes"); // This line is for testing purposes only, remove in production code.
        return new Task(topic, name, level);
    }
}
