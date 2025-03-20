package de.morgeluk.diagrams;

import java.util.ArrayList;
import java.util.List;

import de.morgeluk.diagrams.model.Topic;

public class State {
    private static final State instance = new State();
    public static State get() {
        return instance;
    }
    private State() {}

    private final List<Topic> topics = new ArrayList<>();
    public List<Topic> getTopics() {
        return topics;
    }
}
