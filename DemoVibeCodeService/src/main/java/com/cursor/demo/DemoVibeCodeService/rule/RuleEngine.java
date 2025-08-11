package com.cursor.demo.DemoVibeCodeService.rule;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RuleEngine {

    public <T> void validateAll(T payload, List<Rule<T>> rules) {
        if (rules == null) return;
        for (Rule<T> rule : rules) {
            rule.validate(payload);
        }
    }
}


