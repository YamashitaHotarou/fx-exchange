package com.fx.api.service;

import com.fx.api.model.IncomingBatch;
import com.fx.api.model.IncomingRate;
import com.fx.api.repo.RateRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FeedService {

    private static final Logger log = LoggerFactory.getLogger(FeedService.class);

    private final RateRepository rates;
    private final OrchestratorClient orchestrator;
    private final AcceptingState acceptingState;

    public FeedService(RateRepository rates, OrchestratorClient orchestrator, AcceptingState acceptingState) {
        this.rates = rates;
        this.orchestrator = orchestrator;
        this.acceptingState = acceptingState;
    }

    @Transactional
    public void handle(IncomingBatch batch) {
        if (!acceptingState.isAccepting()) {
            log.info("Batch {} declined: accepting is OFF", batch.batchId());
            orchestrator.ack(batch.batchId(), "DECLINED");
            return;
        }

        int stored = 0;
        for (IncomingRate rate : batch.rates()) {
            rates.insert(rate.base().toUpperCase(), rate.quote().toUpperCase(), rate.rate());
            stored++;
        }

        log.info("Batch {} accepted: stored {} rates", batch.batchId(), stored);
        orchestrator.ack(batch.batchId(), "ACCEPTED");
    }
}
