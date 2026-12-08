package com.westbound.westbound.service;

import com.westbound.westbound.model.Player;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import java.io.InputStream;
import java.io.File;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;

public class PlayerService {

    private final Map<String, Player> players = new LinkedHashMap<>();
    private final File playerFile;

    public PlayerService() {
        String dataDirectory = System.getProperty(
                "westbound.data",
                System.getProperty("user.home") + File.separator + "westbound-data"
        );

        Path directory = Path.of(dataDirectory);

        try {
            // Create the data directory if it doesn't exist
            Files.createDirectories(directory);

            playerFile = directory.resolve("players.xml").toFile();
            //System.out.println("PLAYER FILE: " + playerFile.getAbsolutePath());

            // Initialize player data from the bundled XML file
            if (!playerFile.exists()) {

                try (InputStream input =
                             PlayerService.class.getResourceAsStream("/players.xml")) {

                    if (input == null) {
                        throw new IllegalStateException(
                                "Initial players.xml resource not found."
                        );
                    }

                    Files.copy(input, playerFile.toPath());
                }
            }

            loadPlayers();

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Could not initialize player data: " + e.getMessage(), e
            );
        }
    }

    private void loadPlayers() {
        try {
            DocumentBuilderFactory factory =
                    DocumentBuilderFactory.newInstance();

            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(playerFile);

            NodeList playerNodes =
                    doc.getDocumentElement().getElementsByTagName("player");

            for (int i = 0; i < playerNodes.getLength(); i++) {

                Element playerElement = (Element) playerNodes.item(i);

                String username =
                        playerElement.getAttribute("username");

                String password =
                        playerElement.getElementsByTagName("password")
                                .item(0).getTextContent();

                String tokenHash = "";

                NodeList tokenNodes =
                        playerElement.getElementsByTagName("rememberTokenHash");

                if (tokenNodes.getLength() > 0) {
                    tokenHash = tokenNodes.item(0).getTextContent();
                }
                NodeList endingNodes =
                        playerElement.getElementsByTagName("ending");

                HashSet<String> endings = new HashSet<>();

                for (int j = 0; j < endingNodes.getLength(); j++) {
                    Element ending = (Element) endingNodes.item(j);
                    String endingId = ending.getAttribute("id");

                    if ("new_beginning".equals(endingId) ||
                            "journeys_end".equals(endingId)) {
                        endings.add(endingId);
                    }
                }

                Player player =
                        new Player(username, password, endings);
                player.setRememberTokenHash(tokenHash);

                players.put(username, player);
            }
            savePlayers();

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Could not load players: " + e.getMessage(), e
            );
        }
    }

    public Player getPlayer(String username) {
        return players.get(username);
    }

    public boolean authenticate(String username, String password) {
        Player player = players.get(username);

        return player != null &&
                player.getPassword().equals(password);
    }

    public void addEnding(String username, String endingId) {
        Player player = players.get(username);

        if (player != null) {
            player.addEnding(endingId);
            savePlayers();
        }
    }

    private void savePlayers() {
        try {
            DocumentBuilderFactory factory =
                    DocumentBuilderFactory.newInstance();

            DocumentBuilder builder = factory.newDocumentBuilder();

            Document doc = builder.newDocument();

            Element root = doc.createElement("players");
            doc.appendChild(root);

            for (Player player : players.values()) {

                Element playerElement =
                        doc.createElement("player");

                playerElement.setAttribute(
                        "username", player.getUsername()
                );

                Element password =
                        doc.createElement("password");

                password.setTextContent(player.getPassword());

                Element tokenElement =
                        doc.createElement("rememberTokenHash");

                tokenElement.setTextContent(
                        player.getRememberTokenHash() == null
                                ? ""
                                : player.getRememberTokenHash()
                );

                Element endings =
                        doc.createElement("endings");

                for (String endingId :
                        player.getDiscoveredEndings()) {

                    Element ending =
                            doc.createElement("ending");

                    ending.setAttribute("id", endingId);
                    endings.appendChild(ending);
                }

                playerElement.appendChild(password);
                playerElement.appendChild(tokenElement);
                playerElement.appendChild(endings);
                root.appendChild(playerElement);
            }

            TransformerFactory transformerFactory =
                    TransformerFactory.newInstance();

            Transformer transformer =
                    transformerFactory.newTransformer();

            transformer.setOutputProperty(
                    javax.xml.transform.OutputKeys.INDENT, "yes"
            );

            transformer.transform(
                    new DOMSource(doc),
                    new StreamResult(playerFile)
            );

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Could not save players: " + e.getMessage(), e
            );
        }
    }
    public String createRememberToken(String username) {
        Player player = players.get(username);

        if (player == null) {
            return null;
        }

        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);

        String token = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);

        player.setRememberTokenHash(hashToken(token));
        savePlayers();

        return token;
    }

    // Find a player using their remember-me token
    public String findUsernameByRememberToken(String token) {
        if (token == null || token.isBlank()) {
            return null;
        }

        String hash = hashToken(token);

        for (Player player : players.values()) {
            if (hash.equals(player.getRememberTokenHash())) {
                return player.getUsername();
            }
        }

        return null;
    }

    // Revoke a player's remember-me token
    public void clearRememberToken(String username) {
        Player player = players.get(username);

        if (player != null) {
            player.setRememberTokenHash("");
            savePlayers();
        }
    }

    // Hash the token before storing it
    private String hashToken(String token) {
        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(java.nio.charset.StandardCharsets.UTF_8)
            );

            return Base64.getEncoder().encodeToString(hash);

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Could not hash remember-me token.", e
            );
        }
    }
}
