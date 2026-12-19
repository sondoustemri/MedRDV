package com.medrdv.servicepraticiens.consumer;

import com.medrdv.contraevent.commun.EnvelopeEvenement;
import com.medrdv.contraevent.creneau.RendezVousCreneauRefuseEvent;
import com.medrdv.contraevent.creneau.RendezVousCreneauReserveEvent;
import com.medrdv.contraevent.patient.RendezVousPatientValideEvent;
import com.medrdv.contraevent.rendezvous.RendezVousAnnuleEvent;
import com.medrdv.contraevent.commun.RendezVousPayload;
import com.medrdv.servicepraticiens.service.CreneauService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class CreneauEventConsumer {

    private final CreneauService creneauService;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public CreneauEventConsumer(CreneauService creneauService,
                                KafkaTemplate<String, Object> kafkaTemplate) {
        this.creneauService = creneauService;
        this.kafkaTemplate = kafkaTemplate;
    }

    @KafkaListener(topics = "rendezvous.patient.valide", groupId = "praticiens-service-group")
    public void onPatientValide(RendezVousPatientValideEvent event) {
        EnvelopeEvenement env = new EnvelopeEvenement(
                event.eventId(), event.eventVersion(), event.occurredAt(),
                event.correlationId(), event.causationId());

        try {
            RendezVousPayload enrichi = creneauService.reserverCreneau(event.rendezVous());
            RendezVousCreneauReserveEvent evt =
                    RendezVousCreneauReserveEvent.depuis(env, enrichi);

            kafkaTemplate.send("rendezvous.creneau.reserve",
                    event.rendezVous().id().toString(), evt);

            System.out.println("✅ [praticiens] creneau.reserve publié — appointmentId="
                    + event.rendezVous().id());

        } catch (Exception e) {
            RendezVousCreneauRefuseEvent evt = RendezVousCreneauRefuseEvent.depuis(
                    env, event.rendezVous(), e.getMessage());

            kafkaTemplate.send("rendezvous.creneau.refuse",
                    event.rendezVous().id().toString(), evt);

            System.out.println("❌ [praticiens] creneau.refuse publié — appointmentId="
                    + event.rendezVous().id() + " motif=" + e.getMessage());
        }
    }

    @KafkaListener(topics = "rendezvous.annule", groupId = "praticiens-service-group")
    public void onRendezVousAnnule(RendezVousAnnuleEvent event) {
        creneauService.libererCreneau(event.rendezVous().id());
    }
}