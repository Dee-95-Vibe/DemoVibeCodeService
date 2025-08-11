package com.cursor.demo.DemoVibeCodeService.relay.rules;

import com.cursor.demo.DemoVibeCodeService.relay.RelayController.RelayRequest;
import com.cursor.demo.DemoVibeCodeService.rule.Rule;
import com.cursor.demo.DemoVibeCodeService.rule.RuleViolationException;
import org.springframework.stereotype.Component;

@Component
public class InboundFieldANotEmptyRule implements Rule<RelayRequest> {
    @Override
    public void validate(RelayRequest payload) throws RuleViolationException {
        if (payload == null || payload.fieldA() == null || payload.fieldA().isBlank()) {
            throw new RuleViolationException("fieldA ต้องไม่ว่าง");
        }
    }
}


