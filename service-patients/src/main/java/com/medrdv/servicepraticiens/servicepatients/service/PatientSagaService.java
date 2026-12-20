package com.medrdv.servicepraticiens.servicepatients.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.medrdv.contraevent.commun.EnvelopeEvenement;
import com.medrdv.contraevent.patient.RendezVousPatientRefuseEvent;
import com.medrdv.contraevent.patient.RendezVousPatientValideEvent;
import com.medrdv.contraevent.rendezvous.RendezVousCreeEvent;
import com.medrdv.servicepraticiens.servicepatients.entity.Patient;
import com.medrdv.servicepraticiens.servicepatients.outbox.*;
import com.medrdv.servicepraticiens.servicepatients.repository.PatientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
public class PatientSagaService {

    private final PatientRepository patientRepository;
    private final ProcessedEventRepository processedRepo;
    private final OutboxEventRepository outboxRepo;
    private final OutboxPublisher outboxPublisher;
    private final ObjectMapper objectMapper;

    public PatientSagaService(PatientRepository patientRepository,
                              ProcessedEventRepository processedRepo,
                              OutboxEventRepository outboxRepo,
                              OutboxPublisher outboxPublisher,
                              ObjectMapper objectMapper) {
        this.patientRepository = patientRepository;
        this.processedRepo = processedRepo;
        this.outboxRepo = outboxRepo;
        this.outboxPublisher = outboxPublisher;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public void traiterRendezVousCree(RendezVousCreeEvent event) {
        if (processedRepo.existsById(event.eventId())) {
            System.out.println("♻️ Rejeu ignoré — eventId=" + event.eventId());
            return;
        }
        processedRepo.save(new ProcessedEvent(event.eventId(), Instant.now()));

        EnvelopeEvenement env = new EnvelopeEvenement(
                event.eventId(), event.eventVersion(), event.occurredAt(),
                event.correlationId(), event.causationId());

        Long patientId = event.rendezVous().patientId();
        Optional<Patient> patientOpt = patientId == null ? Optional.empty()
                : patientRepository.findById(patientId);

        if (patientOpt.isPresent() && patientOpt.get().getEmail() != null
                && !patientOpt.get().getEmail().isBlank()) {
            Patient p = patientOpt.get();
            var enrichi = event.rendezVous()
                    .avecPatient(p.getNom(), p.getEmail())
                    .avecStatut("EN_ATTENTE_CRENEAU");
            var evt = RendezVousPatientValideEvent.depuis(env, enrichi);
            ecrireOutbox(evt.eventId(), event.rendezVous().id().toString(),
                    "rendezvous.patient.valide", evt);
        } else {
            var evt = RendezVousPatientRefuseEvent.depuis(env, event.rendezVous(),
                    "Patient introuvable ou sans email valide");
            ecrireOutbox(evt.eventId(), event.rendezVous().id().toString(),
                    "rendezvous.patient.refuse", evt);
        }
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