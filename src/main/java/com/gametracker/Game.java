package com.gametracker;

// A Game object represents one row in the database.
public class Game {
    private final int id;
    private final String title;
    private final String platform;
    private final String status;
    private final Double rating; // null means not rated yet
    private final double hoursPlayed;
    private final String notes;

    public Game(int id, String title, String platform, String status,
                Double rating, double hoursPlayed, String notes) {
        this.id = id;
        this.title = title;
        this.platform = platform;
        this.status = status;
        this.rating = rating;
        this.hoursPlayed = hoursPlayed;
        this.notes = notes;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getPlatform() { return platform; }
    public String getStatus() { return status; }
    public Double getRating() { return rating; }
    public double getHoursPlayed() { return hoursPlayed; }
    public String getNotes() { return notes; }
}
