package com.medrdv.servicerendezvous.publisher;

import com.medrdv.servicerendezvous.messaging.event.NotificationEmailRequestedEvent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class NotificationPublisher {

    private final KafkaTemplate<String, NotificationEmailRequestedEvent> kafkaTemplate;
    private final String topicNotification;

    public NotificationPublisher(
            KafkaTemplate<String, NotificationEmailRequestedEvent> kafkaTemplate,
            @Value("${app.kafka.topic.notification}") String topicNotification) {
        this.kafkaTemplate = kafkaTemplate;
        this.topicNotification = topicNotification;
    }

    public void envoyer(Long rendezvousId, String correlationId, String email, String sujet, String contenu) {
        // 1. Création de l'événement
        NotificationEmailRequestedEvent event = new NotificationEmailRequestedEvent(
                UUID.randomUUID(),
                1, // eventVersion
                Instant.now().toString(), // occurredAt
                correlationId, // idempotencyKey du rendez-vous
                rendezvousId,
                email,
                sujet,
                contenu
        );

        // 2. Clé du message = rendezvousId (garantit l'ordre dans la même partition)
        String messageKey = rendezvousId.toString();

        // 3. Envoi vers Kafka
        kafkaTemplate.send(topicNotification, messageKey, event)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        System.err.println("❌ [Kafka] Échec de publication pour rendezvousId=" + rendezvousId);
                    } else {
                        System.out.println("✅ [Kafka] Événement publié : rendezvousId=" + rendezvousId
                                + " partition=" + result.getRecordMetadata().partition()
                                + " offset=" + result.getRecordMetadata().offset());
                    }
                });
    }
}