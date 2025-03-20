package de.morgeluk.diagrams.model;

import de.morgeluk.diagrams.model.Topic.Level;

public class Task {
    private final Topic topic;
    private final String name;
    private final Topic.Level level;

    public Task(Topic topic, String name, Topic.Level level) {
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
}
