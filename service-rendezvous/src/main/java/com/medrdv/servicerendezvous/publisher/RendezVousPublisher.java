package com.medrdv.servicerendezvous.publisher;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.medrdv.contraevent.commun.EnvelopeEvenement;
import com.medrdv.contraevent.commun.RendezVousPayload;
import com.medrdv.contraevent.rendezvous.RendezVousAnnuleEvent;
import com.medrdv.contraevent.rendezvous.RendezVousConfirmeEvent;
import com.medrdv.contraevent.rendezvous.RendezVousCreeEvent;
import com.medrdv.servicerendezvous.outbox.OutboxEvent;
import com.medrdv.servicerendezvous.outbox.OutboxEventRepository;
import com.medrdv.servicerendezvous.outbox.OutboxPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Instant;
import java.util.UUID;

@Service
public class RendezVousPublisher {

    private final ObjectMapper objectMapper;
    private final OutboxEventRepository outboxRepo;
    private final OutboxPublisher outboxPublisher;

    public RendezVousPublisher(ObjectMapper objectMapper,
                               OutboxEventRepository outboxRepo,
                               OutboxPublisher outboxPublisher) {
        this.objectMapper = objectMapper;
        this.outboxRepo = outboxRepo;
        this.outboxPublisher = outboxPublisher;
    }

    public void publierRendezVousCree(String correlationId, RendezVousPayload payload) {
        RendezVousCreeEvent event = RendezVousCreeEvent.depuis(correlationId, payload);
        ecrireOutbox(event.eventId(), payload.id().toString(), "rendezvous.cree", event);
    }

    public void publierRendezVousConfirme(EnvelopeEvenement source, RendezVousPayload payload) {
        RendezVousConfirmeEvent event = RendezVousConfirmeEvent.depuis(source, payload);
        ecrireOutbox(event.eventId(), payload.id().toString(), "rendezvous.confirme", event);
    }

    public void publierRendezVousAnnule(EnvelopeEvenement source, RendezVousPayload payload, String motif) {
        RendezVousAnnuleEvent event = RendezVousAnnuleEvent.depuis(source, payload, motif);
        ecrireOutbox(event.eventId(), payload.id().toString(), "rendezvous.annule", event);
    }

    private void ecrireOutbox(UUID eventId, String cle, String topic, Object event) {
        try {
            OutboxEvent o = new OutboxEvent();
            o.setEventId(eventId);
            o.setClePartition(cle);
            o.setTopic(topic);
            o.setPayload(objectMapper.writeValueAsString(event));
            o.setStatut(0);
            o.setCreeLe(Instant.now());
            OutboxEvent saved = outboxRepo.save(o);

            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    outboxPublisher.envoyer(saved);
                }
            });
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}