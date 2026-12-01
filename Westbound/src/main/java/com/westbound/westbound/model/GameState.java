package com.westbound.westbound.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** One player's progress. Stored in the HTTP session. */
public class GameState implements Serializable {
    private String currentSceneId;
    private boolean gameOver;
    private final List<String> choicesMade = new ArrayList<>();
    private final List<String> path = new ArrayList<>();   // scene ids visited, in order

    public GameState(String startSceneId, boolean startIsEnding) {
        this.currentSceneId = startSceneId;
        this.gameOver = startIsEnding;
        this.path.add(startSceneId);
    }

    public String getCurrentSceneId() { return currentSceneId; }
    public boolean isGameOver() { return gameOver; }
    public List<String> getChoicesMade() { return Collections.unmodifiableList(choicesMade); }
    public List<String> getPath() { return Collections.unmodifiableList(path); }
    public int getChoiceCount() { return choicesMade.size(); }

    public void recordMove(String choiceId, String nextSceneId, boolean nextIsEnding) {
        choicesMade.add(choiceId);
        path.add(nextSceneId);
        currentSceneId = nextSceneId;
        gameOver = nextIsEnding;
    }
}
