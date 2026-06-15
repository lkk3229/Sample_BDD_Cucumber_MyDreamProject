package com.dreamportal.bdd.core;

public final class ContextStore {

    private static final ThreadLocal<ScenarioContext> SCENARIO = ThreadLocal.withInitial(ScenarioContext::new);

    private ContextStore() {
    }

    public static ScenarioContext scenario() {
        return SCENARIO.get();
    }

    public static void clear() {
        SCENARIO.get().clear();
        SCENARIO.remove();
    }
}
