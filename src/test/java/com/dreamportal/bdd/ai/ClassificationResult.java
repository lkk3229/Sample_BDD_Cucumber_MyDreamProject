package com.dreamportal.bdd.ai;

public class ClassificationResult {

    private final DreamCategory category;
    private final String source;

    public ClassificationResult(DreamCategory category, String source) {
        this.category = category;
        this.source = source;
    }

    public DreamCategory getCategory() {
        return category;
    }

    public String getSource() {
        return source;
    }

    @Override
    public String toString() {
        return category + " (via " + source + ")";
    }
}
