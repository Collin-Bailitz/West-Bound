package com.westbound.westbound.model;

import java.util.List;

public class Scene {
    private final String id;
    private final String title;
    private final String description;
    private final String locationId;   // may be null until locations.xml is added
    private final boolean ending;
    private final List<Choice> choices;

    public Scene(String id, String title, String description,
                 String locationId, boolean ending, List<Choice> choices) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.locationId = locationId;
        this.ending = ending;
        this.choices = List.copyOf(choices);   // read-only, safe to share across sessions
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getLocationId() { return locationId; }
    public boolean isEnding() { return ending; }
    public List<Choice> getChoices() { return choices; }

    /** Finds a choice in this scene by id, or null if it doesn't belong here. */
    public Choice findChoice(String choiceId) {
        for (Choice c : choices) {
            if (c.getId().equals(choiceId)) {
                return c;
            }
        }
        return null;
    }
}
