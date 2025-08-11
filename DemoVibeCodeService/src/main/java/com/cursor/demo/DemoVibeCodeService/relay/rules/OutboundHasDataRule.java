package com.cursor.demo.DemoVibeCodeService.relay.rules;

import com.cursor.demo.DemoVibeCodeService.relay.RelayController.RelayResponse;
import com.cursor.demo.DemoVibeCodeService.rule.Rule;
import com.cursor.demo.DemoVibeCodeService.rule.RuleViolationException;
import org.springframework.stereotype.Component;

@Component
public class OutboundHasDataRule implements Rule<RelayResponse> {
    @Override
    public void validate(RelayResponse payload) throws RuleViolationException {
        if (payload == null || payload.data() == null) {
            throw new RuleViolationException("response data ต้องไม่เป็น null");
        }
    }
}


