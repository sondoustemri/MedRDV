package com.medrdv.servicerendezvous.publisher;

import com.medrdv.contraevent.commun.EnvelopeEvenement;
import com.medrdv.contraevent.commun.RendezVousPayload;
import com.medrdv.contraevent.rendezvous.RendezVousAnnuleEvent;
import com.medrdv.contraevent.rendezvous.RendezVousConfirmeEvent;
import com.medrdv.contraevent.rendezvous.RendezVousCreeEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class RendezVousPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public RendezVousPublisher(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publierRendezVousCree(String correlationId, RendezVousPayload payload) {
        RendezVousCreeEvent event = RendezVousCreeEvent.depuis(correlationId, payload);
        kafkaTemplate.send("rendezvous.cree", payload.id().toString(), event);
        System.out.println("✅ [Kafka] rendezvous.cree publié — appointmentId=" + payload.id());
    }

    public void publierRendezVousConfirme(EnvelopeEvenement source, RendezVousPayload payload) {
        RendezVousConfirmeEvent event = RendezVousConfirmeEvent.depuis(source, payload);
        kafkaTemplate.send("rendezvous.confirme", payload.id().toString(), event);
        System.out.println("✅ [Kafka] rendezvous.confirme publié — appointmentId=" + payload.id());
    }

    public void publierRendezVousAnnule(EnvelopeEvenement source, RendezVousPayload payload, String motif) {
        RendezVousAnnuleEvent event = RendezVousAnnuleEvent.depuis(source, payload, motif);
        kafkaTemplate.send("rendezvous.annule", payload.id().toString(), event);
        System.out.println("✅ [Kafka] rendezvous.annule publié — appointmentId=" + payload.id());
    }
}