package com.medrdv.servicepraticiens.servicepatients.outbox;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Component
public class OutboxRelay {

    private final OutboxEventRepository repo;
    private final OutboxPublisher publisher;

    public OutboxRelay(OutboxEventRepository repo, OutboxPublisher publisher) {
        this.repo = repo;
        this.publisher = publisher;
    }

    @Scheduled(fixedDelay = 10000)
    public void relayer() {
        Instant limite = Instant.now().minusSeconds(10);
        List<OutboxEvent> enAttente = repo.findPendingOlderThan(limite);
        for (OutboxEvent o : enAttente) {
            publisher.envoyer(o);
        }
    }
}