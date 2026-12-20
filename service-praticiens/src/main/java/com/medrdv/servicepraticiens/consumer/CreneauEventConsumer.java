package com.medrdv.servicepraticiens.consumer;

import com.medrdv.contraevent.patient.RendezVousPatientValideEvent;
import com.medrdv.contraevent.rendezvous.RendezVousAnnuleEvent;
import com.medrdv.servicepraticiens.service.CreneauSagaService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class CreneauEventConsumer {

    private final CreneauSagaService sagaService;

    public CreneauEventConsumer(CreneauSagaService sagaService) {
        this.sagaService = sagaService;
    }

    @KafkaListener(
            topics = "rendezvous.patient.valide",
            groupId = "praticiens-service-group",
            properties = "spring.json.value.default.type=com.medrdv.contraevent.patient.RendezVousPatientValideEvent")
    public void onPatientValide(RendezVousPatientValideEvent event) {
        sagaService.traiterPatientValide(event);
    }

    @KafkaListener(
            topics = "rendezvous.annule",
            groupId = "praticiens-service-group",
            properties = "spring.json.value.default.type=com.medrdv.contraevent.rendezvous.RendezVousAnnuleEvent")
    public void onRendezVousAnnule(RendezVousAnnuleEvent event) {
        sagaService.traiterAnnulation(event);
    }
}