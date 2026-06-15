package com.dreamportal.bdd.ai;

public enum DreamCategory {
    GOOD,
    BAD,
    UNKNOWN;

    public static DreamCategory fromText(String text) {
        if (text == null) {
            return UNKNOWN;
        }
        String lower = text.toLowerCase();
        boolean bad = lower.contains("bad");
        boolean good = lower.contains("good");
        if (bad && !good) {
            return BAD;
        }
        if (good && !bad) {
            return GOOD;
        }
        return UNKNOWN;
    }
}
