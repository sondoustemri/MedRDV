package com.medrdv.notification.consumer;

import com.medrdv.contraevent.rendezvous.RendezVousConfirmeEvent;
import com.medrdv.notification.dto.NotificationEmailDto;
import com.medrdv.notification.outbox.ProcessedEvent;
import com.medrdv.notification.outbox.ProcessedEventRepository;
import com.medrdv.notification.service.EmailService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Component
public class ConfirmationConsumer {

    private final EmailService emailService;
    private final ProcessedEventRepository processedRepo;

    public ConfirmationConsumer(EmailService emailService,
                                ProcessedEventRepository processedRepo) {
        this.emailService = emailService;
        this.processedRepo = processedRepo;
    }

    @KafkaListener(
            topics = "rendezvous.confirme",
            groupId = "notification-service-group",
            properties = "spring.json.value.default.type=com.medrdv.contraevent.rendezvous.RendezVousConfirmeEvent")
    @Transactional
    public void onRendezVousConfirme(RendezVousConfirmeEvent event) {
        if (processedRepo.existsById(event.eventId())) {
            System.out.println("♻️ Rejeu ignoré — eventId=" + event.eventId());
            return;
        }
        processedRepo.save(new ProcessedEvent(event.eventId(), Instant.now()));

        var payload = event.rendezVous();
        System.out.println("📩 rendezvous.confirme reçu — appointmentId=" + payload.id());

        String contenu = "Votre rendez-vous n°" + payload.id()
                + " est confirmé.<br><strong>Motif :</strong> " + payload.motif();

        emailService.envoyerEmail(new NotificationEmailDto(
                payload.emailPatient(),
                "Confirmation de votre rendez-vous n°" + payload.id(),
                contenu));

        System.out.println("📧 E-mail envoyé à " + payload.emailPatient());
    }
}