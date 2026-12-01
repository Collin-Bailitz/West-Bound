package com.westbound.westbound.service;

import com.westbound.westbound.model.Choice;
import com.westbound.westbound.model.GameState;
import com.westbound.westbound.model.Scene;

public class GameService {
    private final StoryService story;

    public GameService(StoryService story) {
        this.story = story;
    }

    /** Starts (or restarts) a journey at the story's start scene. */
    public GameState newGame() {
        Scene start = story.getStartScene();
        return new GameState(start.getId(), start.isEnding());
    }

    public Scene getCurrentScene(GameState state) {
        return story.getScene(state.getCurrentSceneId());
    }

    /**
     * Applies a choice. Returns false, and changes nothing, if the choice is
     * invalid, doesn't belong to the current scene, or the game is already over.
     */
    public boolean makeChoice(GameState state, String choiceId) {
        if (state == null || state.isGameOver() || choiceId == null) {
            return false;
        }
        Choice choice = getCurrentScene(state).findChoice(choiceId);
        if (choice == null) {
            return false;
        }
        Scene next = story.getScene(choice.getNextSceneId());
        state.recordMove(choice.getId(), next.getId(), next.isEnding());
        return true;
    }
}
