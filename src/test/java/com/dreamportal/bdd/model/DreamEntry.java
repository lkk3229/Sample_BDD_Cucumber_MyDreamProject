package com.dreamportal.bdd.model;

public class DreamEntry {

    private final String name;
    private final String daysAgo;
    private final String type;

    public DreamEntry(String name, String daysAgo, String type) {
        this.name = name == null ? "" : name.trim();
        this.daysAgo = daysAgo == null ? "" : daysAgo.trim();
        this.type = type == null ? "" : type.trim();
    }

    public String getName() {
        return name;
    }

    public String getDaysAgo() {
        return daysAgo;
    }

    public String getType() {
        return type;
    }

    public boolean hasValidType() {
        return "Good".equalsIgnoreCase(type) || "Bad".equalsIgnoreCase(type);
    }

    public boolean isComplete() {
        return !name.isBlank() && !daysAgo.isBlank() && !type.isBlank();
    }

    @Override
    public String toString() {
        return "DreamEntry{name='" + name + "', daysAgo='" + daysAgo + "', type='" + type + "'}";
    }
}
