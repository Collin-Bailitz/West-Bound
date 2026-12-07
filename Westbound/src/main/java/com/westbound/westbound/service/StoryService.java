package com.westbound.westbound.service;

import com.westbound.westbound.model.Choice;
import com.westbound.westbound.model.Scene;
import com.westbound.westbound.model.Location;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;
import org.xml.sax.helpers.DefaultHandler;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import java.net.URL;

public class StoryService {
    private final Map<String, Scene> scenes = new LinkedHashMap<>();
    private String startSceneId;
    private final Map<String, Location> locations = new LinkedHashMap<>();

    public StoryService(String resourcePath) {
        load(resourcePath);
        loadLocations("/locations.xml");
        validate();
    }

    public String getStartSceneId() { return startSceneId; }
    public Scene getStartScene() { return scenes.get(startSceneId); }
    public Scene getScene(String id) { return scenes.get(id); }
    public int getSceneCount() { return scenes.size(); }
    public Location getLocation(String id) {
        return locations.get(id);
    }

    public Map<String, Location> getLocations() {
        return Map.copyOf(locations);
    }
    private void load(String resourcePath) {

            URL storyUrl = StoryService.class.getResource(resourcePath);

            if (storyUrl == null) {
                throw new IllegalStateException("Story file not found: " + resourcePath);
            }
            try (InputStream in = storyUrl.openStream()) {


                SchemaFactory schemaFactory =
                        SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);


                schemaFactory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);

                URL schemaUrl = StoryService.class.getResource("/story.xsd");

                if (schemaUrl == null) {
                    throw new IllegalStateException("Story schema not found");
                }

                Schema schema = schemaFactory.newSchema(schemaUrl);


                DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
                factory.setNamespaceAware(true);
                factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
                factory.setValidating(true);
                factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "file");
                factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "file");
                factory.setXIncludeAware(false);
                factory.setExpandEntityReferences(false);
                factory.setSchema(schema);

                InputSource inputSource = new InputSource(in);
                inputSource.setSystemId(storyUrl.toExternalForm());

                DocumentBuilder builder = factory.newDocumentBuilder();

                builder.setErrorHandler(new DefaultHandler() {
                    @Override
                    public void error(SAXParseException e) throws SAXException {
                        throw e;
                    }

                    @Override
                    public void fatalError(SAXParseException e) throws SAXException {
                        throw e;
                    }
                });

                Document doc = builder.parse(inputSource);
                startSceneId = doc.getDocumentElement().getAttribute("startScene");

                NodeList sceneNodes = doc.getElementsByTagNameNS(
                        "http://westbound.example/story",
                        "scene"
                );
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
    private void loadLocations(String resourcePath) {
        URL locationsUrl = StoryService.class.getResource(resourcePath);

        if (locationsUrl == null) {
            throw new IllegalStateException("Locations file not found: " + resourcePath);
        }

        try (InputStream in = locationsUrl.openStream()) {
            SchemaFactory schemaFactory =
                    SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);

            schemaFactory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);

            URL schemaUrl = StoryService.class.getResource("/locations.xsd");

            if (schemaUrl == null) {
                throw new IllegalStateException("Locations schema not found");
            }

            Schema schema = schemaFactory.newSchema(schemaUrl);



            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();

            factory.setNamespaceAware(true);
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setXIncludeAware(false);
            factory.setExpandEntityReferences(false);
            factory.setSchema(schema);
            InputSource inputSource = new InputSource(in);
            inputSource.setSystemId(locationsUrl.toExternalForm());

            DocumentBuilder builder = factory.newDocumentBuilder();
            builder.setErrorHandler(new DefaultHandler() {
                @Override
                public void error(SAXParseException e) throws SAXException {
                    throw e;
                }

                @Override
                public void fatalError(SAXParseException e) throws SAXException {
                    throw e;
                }
            });


            Document doc = builder.parse(inputSource);

            NodeList locationNodes = doc.getElementsByTagNameNS(
                    "http://westbound.example/locations",
                    "location"
            );

            for (int i = 0; i < locationNodes.getLength(); i++) {
                Element el = (Element) locationNodes.item(i);

                String id = el.getAttribute("id");
                String name = childLocationText(el, "name");
                String description = childLocationText(el, "description");

                if (id.isBlank()) {
                    throw new IllegalStateException("A location is missing its id.");
                }

                if (locations.containsKey(id)) {
                    throw new IllegalStateException("Duplicate location id: " + id);
                }

                locations.put(id, new Location(id, name, description));
            }

        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException(
                    "Could not load locations: " + e.getMessage(), e
            );
        }
    }

    private String childLocationText(Element parent, String tag) {
        NodeList nodes = parent.getElementsByTagNameNS(
                "http://westbound.example/locations",
                tag
        );

        if (nodes.getLength() == 0) return "";

        return nodes.item(0).getTextContent()
                .replaceAll("\\s+", " ")
                .trim();
    }

    private Scene parseScene(Element el) {
        String id = el.getAttribute("id");
        if (id.isBlank()) {
            throw new IllegalStateException("A scene is missing its id.");
        }
        String locationId = el.getAttribute("locationId");

        List<Choice> choices = new ArrayList<>();
        NodeList choiceNodes = el.getElementsByTagNameNS(
                "http://westbound.example/story",
                "choice"
        );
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
        NodeList nodes = parent.getElementsByTagNameNS(
                "http://westbound.example/story",
                tag
        );

        if (nodes.getLength() == 0) return "";

        return nodes.item(0).getTextContent()
                .replaceAll("\\s+", " ")
                .trim();
    }

    private void validate() {
        if (!scenes.containsKey(startSceneId)) {
            throw new IllegalStateException("Start scene does not exist: '" + startSceneId + "'");
        }
        for (Scene scene : scenes.values()) {

            String locationId = scene.getLocationId();

            if (locationId == null || !locations.containsKey(locationId)) {
                throw new IllegalStateException(
                        "Scene '" + scene.getId()
                                + "' references missing or invalid location '"
                                + locationId + "'."
                );
            }
        for (Scene scene1 : scenes.values()) {
            if (scene1.isEnding() && !scene1.getChoices().isEmpty()) {
                throw new IllegalStateException("Ending scene '" + scene1.getId() + "' must not have choices.");
            }
            if (!scene1.isEnding() && scene1.getChoices().isEmpty()) {
                throw new IllegalStateException("Scene '" + scene1.getId() + "' is not an ending but has no choices.");
            }
            List<String> seen = new ArrayList<>();
            for (Choice choice : scene1.getChoices()) {
                if (seen.contains(choice.getId())) {
                    throw new IllegalStateException("Scene '" + scene1.getId() + "' has duplicate choice id: " + choice.getId());
                }
                seen.add(choice.getId());
                if (!scenes.containsKey(choice.getNextSceneId())) {
                    throw new IllegalStateException("Choice '" + choice.getId() + "' in scene '"
                            + scene1.getId() + "' points to missing scene '" + choice.getNextSceneId() + "'.");
                }
            }
        }
    }
}
}

