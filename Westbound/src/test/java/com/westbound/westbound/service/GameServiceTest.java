package com.westbound.westbound.service;

import com.westbound.westbound.model.GameState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GameServiceTest {
    private GameService game;

    @BeforeEach
    void setUp() {
        game = new GameService(new StoryService("/story.xml"));
    }

    @Test
    void newGameStartsAtStartScene() {
        GameState state = game.newGame();
        assertEquals("start", state.getCurrentSceneId());
        assertFalse(state.isGameOver());
    }

    @Test
    void validChoiceAdvancesScene() {
        GameState state = game.newGame();
        assertTrue(game.makeChoice(state, "use_the_strangers_map"));
        assertEquals("n_pjy8iwj", state.getCurrentSceneId());
        assertEquals(List.of("use_the_strangers_map"), state.getChoicesMade());
    }

    @Test
    void invalidChoiceChangesNothing() {
        GameState state = game.newGame();
        // belongs to the next scene, not the start scene
        assertFalse(game.makeChoice(state, "head_south_towards_the_river"));
        assertFalse(game.makeChoice(state, "nonsense"));
        assertFalse(game.makeChoice(state, null));
        assertEquals("start", state.getCurrentSceneId());
        assertEquals(0, state.getChoiceCount());
    }

    @Test
    void reachingEndingEndsGameAndBlocksFurtherChoices() {
        GameState state = game.newGame();
        game.makeChoice(state, "use_your_own_map");
        game.makeChoice(state, "head_west_into_the_plains");
        assertEquals("head_west_into_the_plains", state.getCurrentSceneId());
        assertTrue(state.isGameOver());
        assertFalse(game.makeChoice(state, "use_your_own_map"));
        assertEquals(List.of("start", "n_vjzpuhl", "head_west_into_the_plains"), state.getPath());
    }

    @Test
    void restartResetsProgress() {
        GameState state = game.newGame();
        game.makeChoice(state, "use_the_strangers_map");
        state = game.newGame();
        assertEquals("start", state.getCurrentSceneId());
        assertEquals(0, state.getChoiceCount());
    }
}
