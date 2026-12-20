package com.medrdv.servicepraticiens.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.medrdv.contraevent.commun.EnvelopeEvenement;
import com.medrdv.contraevent.commun.RendezVousPayload;
import com.medrdv.contraevent.creneau.RendezVousCreneauRefuseEvent;
import com.medrdv.contraevent.creneau.RendezVousCreneauReserveEvent;
import com.medrdv.contraevent.patient.RendezVousPatientValideEvent;
import com.medrdv.contraevent.rendezvous.RendezVousAnnuleEvent;
import com.medrdv.servicepraticiens.entity.Availability;
import com.medrdv.servicepraticiens.entity.Doctor;
import com.medrdv.servicepraticiens.outbox.*;
import com.medrdv.servicepraticiens.repository.AvailabilityRepository;
import com.medrdv.servicepraticiens.repository.DoctorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Instant;
import java.util.UUID;

@Service
public class CreneauSagaService {

    private final CreneauService creneauService;
    private final ProcessedEventRepository processedRepo;
    private final OutboxEventRepository outboxRepo;
    private final OutboxPublisher outboxPublisher;
    private final ObjectMapper objectMapper;
    private final DoctorRepository doctorRepository;
    private final AvailabilityRepository availabilityRepository;

    public CreneauSagaService(CreneauService creneauService,
                              ProcessedEventRepository processedRepo,
                              OutboxEventRepository outboxRepo,
                              OutboxPublisher outboxPublisher,
                              ObjectMapper objectMapper,
                              DoctorRepository doctorRepository,
                              AvailabilityRepository availabilityRepository) {
        this.creneauService = creneauService;
        this.processedRepo = processedRepo;
        this.outboxRepo = outboxRepo;
        this.outboxPublisher = outboxPublisher;
        this.objectMapper = objectMapper;
        this.doctorRepository = doctorRepository;
        this.availabilityRepository = availabilityRepository;
    }

    @Transactional
    public void traiterPatientValide(RendezVousPatientValideEvent event) {
        if (processedRepo.existsById(event.eventId())) {
            System.out.println("♻️ Rejeu ignoré — eventId=" + event.eventId());
            return;
        }
        processedRepo.save(new ProcessedEvent(event.eventId(), Instant.now()));

        EnvelopeEvenement env = new EnvelopeEvenement(
                event.eventId(), event.eventVersion(), event.occurredAt(),
                event.correlationId(), event.causationId());

        try {
            RendezVousPayload enrichi = creneauService.reserverCreneau(event.rendezVous());

            // V8.2 : enrichissement avec les infos du docteur et du créneau
            Doctor doctor = doctorRepository.findById(event.rendezVous().doctorId()).orElseThrow();
            Availability avail = availabilityRepository.findById(event.rendezVous().availabilityId()).orElseThrow();

            enrichi = enrichi
                    .avecDoctor(doctor.getNom(), doctor.getSpecialite())
                    .avecDateHeure(avail.getDateHeure().toString());

            RendezVousCreneauReserveEvent evt = RendezVousCreneauReserveEvent.depuis(env, enrichi);
            ecrireOutbox(evt.eventId(), event.rendezVous().id().toString(),
                    "rendezvous.creneau.reserve", evt);

            System.out.println("✅ [praticiens] creneau.reserve écrit en outbox — appointmentId="
                    + event.rendezVous().id());

        } catch (Exception e) {
            RendezVousCreneauRefuseEvent evt = RendezVousCreneauRefuseEvent.depuis(
                    env, event.rendezVous(), e.getMessage());
            ecrireOutbox(evt.eventId(), event.rendezVous().id().toString(),
                    "rendezvous.creneau.refuse", evt);

            System.out.println("❌ [praticiens] creneau.refuse écrit en outbox — appointmentId="
                    + event.rendezVous().id() + " motif=" + e.getMessage());
        }
    }

    @Transactional
    public void traiterAnnulation(RendezVousAnnuleEvent event) {
        if (processedRepo.existsById(event.eventId())) {
            System.out.println("♻️ Rejeu ignoré (annulation) — eventId=" + event.eventId());
            return;
        }
        processedRepo.save(new ProcessedEvent(event.eventId(), Instant.now()));

        creneauService.libererCreneau(event.rendezVous().id());
        System.out.println("♻️ [praticiens] créneau libéré — appointmentId=" + event.rendezVous().id());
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