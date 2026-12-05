package com.medrdv.notification.consumer;

import com.medrdv.notification.dto.NotificationEmailDto;
import com.medrdv.notification.messaging.event.NotificationEmailRequestedEvent;
import com.medrdv.notification.service.EmailService;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
public class NotificationConsumer {

    private final EmailService emailService;
    private final Validator validator;

    public NotificationConsumer(EmailService emailService, Validator validator) {
        this.emailService = emailService;
        this.validator = validator;
    }

    @KafkaListener(topics = "${app.kafka.topic.notification}")
    public void receiveNotification(
            @Payload NotificationEmailRequestedEvent event,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset) {

        System.out.println("==================================================");
        System.out.println("📩 [Kafka] Message reçu : eventId=" + event.eventId()
                + " | rendezvousId=" + event.rendezvousId()
                + " | partition=" + partition
                + " | offset=" + offset);

        // Conversion en DTO pour la validation (réutilise tes contraintes existantes)
        NotificationEmailDto dto = new NotificationEmailDto(
                event.email(),
                event.sujet(),
                event.contenu()
        );

        var violations = validator.validate(dto);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException("Événement invalide eventId=" + event.eventId(), violations);
        }

        // Envoi de l'email via Mailpit
        emailService.envoyerEmail(dto);
        System.out.println("📧 [Kafka] E-mail envoyé : eventId=" + event.eventId() + " | destinataire=" + event.email());
        System.out.println("==================================================");
    }
}