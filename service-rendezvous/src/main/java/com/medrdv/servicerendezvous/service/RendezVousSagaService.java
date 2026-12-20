package com.medrdv.servicerendezvous.service;

import com.medrdv.contraevent.commun.EnvelopeEvenement;
import com.medrdv.contraevent.commun.RendezVousPayload;
import com.medrdv.servicerendezvous.outbox.ProcessedEvent;
import com.medrdv.servicerendezvous.outbox.ProcessedEventRepository;
import com.medrdv.servicerendezvous.publisher.RendezVousPublisher;
import com.medrdv.servicerendezvous.repository.AppointmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class RendezVousSagaService {

    private final AppointmentRepository repository;
    private final RendezVousPublisher publisher;
    private final ProcessedEventRepository processedRepo;

    public RendezVousSagaService(AppointmentRepository repository,
                                 RendezVousPublisher publisher,
                                 ProcessedEventRepository processedRepo) {
        this.repository = repository;
        this.publisher = publisher;
        this.processedRepo = processedRepo;
    }

    @Transactional
    public void traiterPatientValide(EnvelopeEvenement env, RendezVousPayload payload) {
        if (processedRepo.existsById(env.eventId())) {
            System.out.println("♻️ Rejeu ignoré — eventId=" + env.eventId());
            return;
        }
        processedRepo.save(new ProcessedEvent(env.eventId(), Instant.now()));

        int updated = repository.transitionStatut(payload.id(),
                "EN_ATTENTE_CRENEAU", List.of("EN_ATTENTE_PATIENT"));
        if (updated == 0) return;
        System.out.println("✅ Transition EN_ATTENTE_PATIENT → EN_ATTENTE_CRENEAU — id=" + payload.id());
    }

    @Transactional
    public void traiterPatientRefuse(EnvelopeEvenement env, RendezVousPayload payload, String motif) {
        if (processedRepo.existsById(env.eventId())) {
            System.out.println("♻️ Rejeu ignoré — eventId=" + env.eventId());
            return;
        }
        processedRepo.save(new ProcessedEvent(env.eventId(), Instant.now()));

        int updated = repository.transitionStatut(payload.id(),
                "ANNULE", List.of("EN_ATTENTE_PATIENT"));
        if (updated == 0) return;
        publisher.publierRendezVousAnnule(env, payload.avecStatut("ANNULE"), motif);
    }

    @Transactional
    public void traiterCreneauReserve(EnvelopeEvenement env, RendezVousPayload payload) {
        if (processedRepo.existsById(env.eventId())) {
            System.out.println("♻️ Rejeu ignoré — eventId=" + env.eventId());
            return;
        }
        processedRepo.save(new ProcessedEvent(env.eventId(), Instant.now()));

        int updated = repository.transitionStatut(payload.id(),
                "CONFIRME", List.of("EN_ATTENTE_PATIENT", "EN_ATTENTE_CRENEAU"));
        if (updated == 0) return;
        publisher.publierRendezVousConfirme(env, payload.avecStatut("CONFIRME"));
    }

    @Transactional
    public void traiterCreneauRefuse(EnvelopeEvenement env, RendezVousPayload payload, String motif) {
        if (processedRepo.existsById(env.eventId())) {
            System.out.println("♻️ Rejeu ignoré — eventId=" + env.eventId());
            return;
        }
        processedRepo.save(new ProcessedEvent(env.eventId(), Instant.now()));

        int updated = repository.transitionStatut(payload.id(),
                "ANNULE", List.of("EN_ATTENTE_PATIENT", "EN_ATTENTE_CRENEAU"));
        if (updated == 0) return;
        publisher.publierRendezVousAnnule(env, payload.avecStatut("ANNULE"), motif);
    }

    @Transactional
    public void traiterAnnulationExterne(RendezVousPayload payload) {
        repository.transitionStatut(payload.id(),
                "ANNULE", List.of("EN_ATTENTE_CRENEAU", "CONFIRME"));
    }
}