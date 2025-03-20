package de.morgeluk.diagrams.model;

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
        return name;
    }
}
