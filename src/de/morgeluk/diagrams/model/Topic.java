package de.morgeluk.diagrams.model;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.util.ArrayList;
import java.util.List;

import de.morgeluk.diagrams.App;

public class Topic {
    public enum Level {
        LEVEL1(1, 0.45, Color.YELLOW),
        LEVEL2(2, 0.35, Color.BLUE),
        LEVEL3(3, 0.20, Color.RED)
        ;
        private final int number;
        private final double ratio;
        private final Color color;
        private Level(int number, double ratio, Color color) {
            this.number = number;
            this.ratio = ratio;
            this.color = color;
        }
        public int getNumber() {
            return number;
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
            switch (this) {
                case LEVEL1:
                    return "Level 1";
                case LEVEL2:
                    return "Level 2";
                case LEVEL3:
                    return "Level 3";
                default:
                    throw new IllegalStateException();
            }
        }
    }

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
    private final int number;
    public int getNumber() {
        return number;
    }
    private String name;
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

    public Topic(String name, int number, double ratio) {
        this.name = name;
        this.ratio = ratio;
        this.number = number;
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
        Font defaultFont = g.getFont();
        Font percentageFont = new Font("Times New Roman", Font.BOLD, 15);
        int actualTask = 1;
        for (Level level : Level.values()) {
            int partLength = (int) (width * level.ratio);
            g.setColor(level.color);
            g.fillRect(startX, startY, partLength, height);

            int tasks = numberOfTasks(level);
            if (tasks != 0) {
                int taskLength = partLength / tasks;
                for (int i = 0; i <= tasks; i++) {
                    g.setColor(Color.BLACK);
                    g.drawLine(startX + i * taskLength, startY, startX + i * taskLength, startY + height);
                    if (i > 0) {
                        g.drawString(this.number + "." + actualTask, startX + i * taskLength - taskLength / 2, startY - 6);
                        
                        AffineTransform defaultTransform = g.getTransform();
                        g.setTransform(AffineTransform.getQuadrantRotateInstance(1));
                        double percentage = getRatio() * level.ratio / tasks * 100;
                        g.setFont(percentageFont);
                        g.drawString(App.PERCENTAGE_FORMAT.format(percentage) + "%", (startY + height / 2) * 1.5f, (-startX - i * taskLength + taskLength / 2) * 1.5f + 5);
                        g.setFont(defaultFont);
                        g.setTransform(defaultTransform);

                        actualTask++;
                    }
                }
            }

            startX += partLength;
        }
    }
    @Override
    public String toString() {
        return name;
    }
}