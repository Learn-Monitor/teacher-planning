package de.igslandstuhl.diagrams.model;

import java.util.logging.Logger;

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

    @Override
    public String toString() {
        int tasksBefore = 0;
        for (int i = 1; i < level.getNumber(); i++) {
            tasksBefore += topic.numberOfTasks(Level.ofNumber(i));
        }
        return topic.getNumber() + "." + (tasksBefore + topic.getTasks(level).indexOf(this) + 1) + ": " + name;
    }

    public String serialize() {
        logger.finest("Serializing task " + name);
        return name + "|" + level.getNumber();
    }
    public static Task fromSerialized(Topic topic, String serialized) {
        logger.finest("Loading task from String " + serialized);
        String[] parts = serialized.split("\\|");
        String name = parts[0];
        Level level = Level.ofNumber(Integer.parseInt(parts[1]));
        return new Task(topic, name, level);
    }
}
