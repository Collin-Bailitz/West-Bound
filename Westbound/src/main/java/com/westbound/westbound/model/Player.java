
package com.westbound.westbound.model;

import java.util.HashSet;
import java.util.Set;

public class Player {

    private String username;
    private String password;
    private Set<String> discoveredEndings;
    private String rememberTokenHash;

    public Player(String username, String password) {
        this.username = username;
        this.password = password;
        this.discoveredEndings = new HashSet<>();
    }

    public Player(String username, String password,
                  Set<String> discoveredEndings) {
        this.username = username;
        this.password = password;
        this.discoveredEndings = new HashSet<>(discoveredEndings);
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public Set<String> getDiscoveredEndings() {
        return discoveredEndings;
    }

    public void addEnding(String endingId) {
        discoveredEndings.add(endingId);
    }

    public int getEndingCount() {
        return discoveredEndings.size();
    }

    public String getRememberTokenHash() {
        return rememberTokenHash;
    }

    public void setRememberTokenHash(String rememberTokenHash) {
        this.rememberTokenHash = rememberTokenHash;
    }
}

