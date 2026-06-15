package com.dreamportal.bdd.core;

public class TestContext {

    private final ScenarioContext scenarioContext = new ScenarioContext();

    public ScenarioContext scenario() {
        return scenarioContext;
    }
}
