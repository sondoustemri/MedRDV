package com.medrdv.servicepraticiens.servicepatients.outbox;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Component
public class OutboxPublisher {

    private final OutboxEventRepository repo;
    private final KafkaTemplate<String, String> kafkaTemplate;

    public OutboxPublisher(OutboxEventRepository repo,
                           KafkaTemplate<String, String> kafkaTemplate) {
        this.repo = repo;
        this.kafkaTemplate = kafkaTemplate;
    }

    public void envoyer(OutboxEvent outbox) {
        kafkaTemplate.send(outbox.getTopic(), outbox.getClePartition(), outbox.getPayload())
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        marquerEnvoye(outbox.getId());
                    }
                });
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void marquerEnvoye(Long id) {
        repo.findById(id).ifPresent(o -> {
            o.setStatut(1);
            o.setEnvoyeLe(Instant.now());
            repo.save(o);
        });
    }
}