package com.fx.api.service;

import com.fx.api.model.AckMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class OrchestratorClient {

    private static final Logger log = LoggerFactory.getLogger(OrchestratorClient.class);

    private final RestTemplate http;
    private final String orchestratorUrl;

    public OrchestratorClient(RestTemplate http,
                              @Value("${fx.orchestrator.url}") String orchestratorUrl) {
        this.http = http;
        this.orchestratorUrl = orchestratorUrl;
    }

    public void ack(long batchId, String status) {
        try {
            http.postForEntity(orchestratorUrl + "/api/feed/ack", new AckMessage(batchId, status), Void.class);
        } catch (Exception ex) {
            log.warn("ACK callback failed for batch {} with status {}: {}", batchId, status, ex.getMessage());
        }
    }
}
