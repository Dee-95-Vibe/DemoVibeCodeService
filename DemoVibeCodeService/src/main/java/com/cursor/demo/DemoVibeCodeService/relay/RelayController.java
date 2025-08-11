package com.cursor.demo.DemoVibeCodeService.relay;

import com.cursor.demo.DemoVibeCodeService.rule.Rule;
import com.cursor.demo.DemoVibeCodeService.rule.RuleEngine;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/relay")
@Validated
public class RelayController {

    public record RelayRequest(@NotBlank String fieldA, String fieldB) {}
    public record RelayResponse(String status, Map<String, Object> data) {}

    private final RuleEngine ruleEngine;
    private final RestTemplate restTemplate = new RestTemplate();
    private final String targetUrl;
    private final List<Rule<RelayRequest>> requestRules;
    private final List<Rule<RelayResponse>> responseRules;

    public RelayController(
            RuleEngine ruleEngine,
            @Value("${relay.target.url:https://httpbin.org/post}") String targetUrl,
            List<Rule<RelayRequest>> requestRules,
            List<Rule<RelayResponse>> responseRules
    ) {
        this.ruleEngine = ruleEngine;
        this.targetUrl = targetUrl;
        this.requestRules = requestRules;
        this.responseRules = responseRules;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<RelayResponse> relay(@Valid @RequestBody RelayRequest request) {
        // 1) validate inbound by rules
        ruleEngine.validateAll(request, requestRules);

        // 2) transform to outbound request (example: map fields)
        Map<String, Object> outbound = Map.of(
                "a", request.fieldA(),
                "b", request.fieldB()
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(outbound, headers);

        // 3) call external service
        @SuppressWarnings("unchecked")
        Class<Map<String, Object>> responseType = (Class<Map<String, Object>>)(Class<?>) Map.class;
        ResponseEntity<Map<String, Object>> externalResp = restTemplate.exchange(targetUrl, HttpMethod.POST, entity, responseType);

        RelayResponse relayResponse = new RelayResponse("OK", externalResp.getBody());

        // 4) validate outbound response by rules
        ruleEngine.validateAll(relayResponse, responseRules);

        return ResponseEntity.ok(relayResponse);
    }
}


