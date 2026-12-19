package com.medrdv.servicerendezvous.consumer;

import com.medrdv.contraevent.creneau.RendezVousCreneauRefuseEvent;
import com.medrdv.contraevent.creneau.RendezVousCreneauReserveEvent;
import com.medrdv.contraevent.patient.RendezVousPatientRefuseEvent;
import com.medrdv.contraevent.patient.RendezVousPatientValideEvent;
import com.medrdv.contraevent.rendezvous.RendezVousAnnuleEvent;
import com.medrdv.contraevent.commun.EnvelopeEvenement;
import com.medrdv.servicerendezvous.service.RendezVousSagaService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class RendezVousConsumer {

    private final RendezVousSagaService sagaService;

    public RendezVousConsumer(RendezVousSagaService sagaService) {
        this.sagaService = sagaService;
    }

    private EnvelopeEvenement env(UUID eventId, int version, String occurredAt,
                                  String correlationId, UUID causationId) {
        return new EnvelopeEvenement(eventId, version, occurredAt, correlationId, causationId);
    }

    @KafkaListener(
            topics = "rendezvous.patient.valide",
            groupId = "rendezvous-service-group",
            properties = "spring.json.value.default.type=com.medrdv.contraevent.patient.RendezVousPatientValideEvent"
    )
    public void onPatientValide(RendezVousPatientValideEvent event) {
        sagaService.traiterPatientValide(
                env(event.eventId(), event.eventVersion(), event.occurredAt(),
                        event.correlationId(), event.causationId()),
                event.rendezVous());
    }

    @KafkaListener(
            topics = "rendezvous.patient.refuse",
            groupId = "rendezvous-service-group",
            properties = "spring.json.value.default.type=com.medrdv.contraevent.patient.RendezVousPatientRefuseEvent"
    )
    public void onPatientRefuse(RendezVousPatientRefuseEvent event) {
        sagaService.traiterPatientRefuse(
                env(event.eventId(), event.eventVersion(), event.occurredAt(),
                        event.correlationId(), event.causationId()),
                event.rendezVous(), event.motif());
    }

    @KafkaListener(
            topics = "rendezvous.creneau.reserve",
            groupId = "rendezvous-service-group",
            properties = "spring.json.value.default.type=com.medrdv.contraevent.creneau.RendezVousCreneauReserveEvent"
    )
    public void onCreneauReserve(RendezVousCreneauReserveEvent event) {
        sagaService.traiterCreneauReserve(
                env(event.eventId(), event.eventVersion(), event.occurredAt(),
                        event.correlationId(), event.causationId()),
                event.rendezVous());
    }

    @KafkaListener(
            topics = "rendezvous.creneau.refuse",
            groupId = "rendezvous-service-group",
            properties = "spring.json.value.default.type=com.medrdv.contraevent.creneau.RendezVousCreneauRefuseEvent"
    )
    public void onCreneauRefuse(RendezVousCreneauRefuseEvent event) {
        sagaService.traiterCreneauRefuse(
                env(event.eventId(), event.eventVersion(), event.occurredAt(),
                        event.correlationId(), event.causationId()),
                event.rendezVous(), event.motif());
    }

    @KafkaListener(
            topics = "rendezvous.annule",
            groupId = "rendezvous-service-group",
            properties = "spring.json.value.default.type=com.medrdv.contraevent.rendezvous.RendezVousAnnuleEvent"
    )
    public void onRendezVousAnnule(RendezVousAnnuleEvent event) {
        sagaService.traiterAnnulationExterne(event.rendezVous());
    }
}