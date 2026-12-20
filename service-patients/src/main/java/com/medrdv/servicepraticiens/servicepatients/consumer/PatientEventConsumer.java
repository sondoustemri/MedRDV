package com.medrdv.servicepraticiens.servicepatients.consumer;

import com.medrdv.contraevent.rendezvous.RendezVousCreeEvent;
import com.medrdv.servicepraticiens.servicepatients.service.PatientSagaService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class PatientEventConsumer {

    private final PatientSagaService sagaService;

    public PatientEventConsumer(PatientSagaService sagaService) {
        this.sagaService = sagaService;
    }

    @KafkaListener(
            topics = "rendezvous.cree",
            groupId = "patients-service-group",
            properties = "spring.json.value.default.type=com.medrdv.contraevent.rendezvous.RendezVousCreeEvent")
    public void onRendezVousCree(RendezVousCreeEvent event) {
        sagaService.traiterRendezVousCree(event);
    }
}