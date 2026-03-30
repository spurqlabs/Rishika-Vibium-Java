package com.automation.utils;

import io.cucumber.plugin.ConcurrentEventListener;
import io.cucumber.plugin.event.EventPublisher;
import io.cucumber.plugin.event.TestRunFinished;

/**
 * Cucumber plugin that uploads the execution report to SpurQuality
 * after the JSON formatter has fully written its output.
 * Registered AFTER the json plugin in TestRunner so it fires last.
 */
public class SpurQualityPlugin implements ConcurrentEventListener {

    @Override
    public void setEventPublisher(EventPublisher publisher) {
        publisher.registerHandlerFor(TestRunFinished.class, event -> ReportGenerator.generate());
    }
}
