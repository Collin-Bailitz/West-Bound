package com.westbound.westbound.service;

import com.westbound.westbound.model.Choice;
import com.westbound.westbound.model.Scene;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class StoryService {
    private final Map<String, Scene> scenes = new LinkedHashMap<>();
    private String startSceneId;

    public StoryService(String resourcePath) {
        load(resourcePath);
        validate();
    }

    public String getStartSceneId() { return startSceneId; }
    public Scene getStartScene() { return scenes.get(startSceneId); }
    public Scene getScene(String id) { return scenes.get(id); }
    public int getSceneCount() { return scenes.size(); }

    private void load(String resourcePath) {
        try (InputStream in = StoryService.class.getResourceAsStream(resourcePath)) {
            if (in == null) {
                throw new IllegalStateException("Story file not found: " + resourcePath);
            }

            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true); // blocks XXE
            factory.setXIncludeAware(false);
            factory.setExpandEntityReferences(false);

            Document doc = factory.newDocumentBuilder().parse(in);
            startSceneId = doc.getDocumentElement().getAttribute("startScene");

            NodeList sceneNodes = doc.getElementsByTagName("scene");
            for (int i = 0; i < sceneNodes.getLength(); i++) {
                Scene scene = parseScene((Element) sceneNodes.item(i));
                if (scenes.containsKey(scene.getId())) {
                    throw new IllegalStateException("Duplicate scene id: " + scene.getId());
                }
                scenes.put(scene.getId(), scene);
            }
        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("Could not load story: " + e.getMessage(), e);
        }
    }

    private Scene parseScene(Element el) {
        String id = el.getAttribute("id");
        if (id.isBlank()) {
            throw new IllegalStateException("A scene is missing its id.");
        }
        String locationId = el.getAttribute("locationId");

        List<Choice> choices = new ArrayList<>();
        NodeList choiceNodes = el.getElementsByTagName("choice");
        for (int i = 0; i < choiceNodes.getLength(); i++) {
            Element c = (Element) choiceNodes.item(i);
            String choiceId = c.getAttribute("id");
            if (choiceId.isBlank()) {
                throw new IllegalStateException("Scene '" + id + "' has a choice with no id.");
            }
            choices.add(new Choice(choiceId, childText(c, "text"), c.getAttribute("nextScene")));
        }

        return new Scene(
                id,
                childText(el, "title"),
                childText(el, "description"),
                locationId.isBlank() ? null : locationId,
                "true".equals(el.getAttribute("ending")),
                choices);
    }

    private String childText(Element parent, String tag) {
        NodeList nodes = parent.getElementsByTagName(tag);
        if (nodes.getLength() == 0) return "";
        return nodes.item(0).getTextContent().replaceAll("\\s+", " ").trim();
    }

    private void validate() {
        if (!scenes.containsKey(startSceneId)) {
            throw new IllegalStateException("Start scene does not exist: '" + startSceneId + "'");
        }
        for (Scene scene : scenes.values()) {
            if (scene.isEnding() && !scene.getChoices().isEmpty()) {
                throw new IllegalStateException("Ending scene '" + scene.getId() + "' must not have choices.");
            }
            if (!scene.isEnding() && scene.getChoices().isEmpty()) {
                throw new IllegalStateException("Scene '" + scene.getId() + "' is not an ending but has no choices.");
            }
            List<String> seen = new ArrayList<>();
            for (Choice choice : scene.getChoices()) {
                if (seen.contains(choice.getId())) {
                    throw new IllegalStateException("Scene '" + scene.getId() + "' has duplicate choice id: " + choice.getId());
                }
                seen.add(choice.getId());
                if (!scenes.containsKey(choice.getNextSceneId())) {
                    throw new IllegalStateException("Choice '" + choice.getId() + "' in scene '"
                            + scene.getId() + "' points to missing scene '" + choice.getNextSceneId() + "'.");
                }
            }
        }
    }
}
