package de.igslandstuhl.diagrams;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

import de.igslandstuhl.diagrams.model.Topic;

public class State {
    private static final State instance = new State();
    private static final Logger logger = Logger.getLogger("App/ResizeTopicsAdapter");
    public static State get() {
        return instance;
    }
    private State() {}

    private final List<Topic> topics = new ArrayList<>();
    public List<Topic> getTopics() {
        return topics;
    }

    public void adjustRatios() {
        logger.info("Adjusting topic ratios...");
        if (topics.size() > 0){
            double everythingButLast = 0;
            for (int i = 0; i < topics.size() - 1; i++) {
                everythingButLast += topics.get(i).getRatio();
            }
            topics.getLast().setRatio(1 - everythingButLast);
        } else {
            logger.info("No topics found");
        }
    }
}
