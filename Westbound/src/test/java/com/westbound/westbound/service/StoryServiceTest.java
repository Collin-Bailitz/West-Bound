package com.westbound.westbound.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StoryServiceTest {

    @Test
    void loadsAndValidatesSampleStory() {
        StoryService story = new StoryService("/story.xml");

        assertEquals("start", story.getStartSceneId());
        assertEquals(11, story.getSceneCount());
        assertEquals(2, story.getScene("start").getChoices().size());
        assertTrue(story.getScene("head_west_into_the_plains").isEnding());
    }
}
