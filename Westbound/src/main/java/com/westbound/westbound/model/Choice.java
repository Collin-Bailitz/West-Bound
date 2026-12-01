package com.westbound.westbound.model;

public class Choice {
    private final String id;
    private final String text;
    private final String nextSceneId;

    public Choice(String id, String text, String nextSceneId) {
        this.id = id;
        this.text = text;
        this.nextSceneId = nextSceneId;
    }

    public String getId() { return id; }
    public String getText() { return text; }
    public String getNextSceneId() { return nextSceneId; }
}
