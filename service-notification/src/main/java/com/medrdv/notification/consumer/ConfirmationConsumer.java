package com.medrdv.notification.consumer;

import com.medrdv.contraevent.rendezvous.RendezVousConfirmeEvent;
import com.medrdv.notification.dto.NotificationEmailDto;
import com.medrdv.notification.service.EmailService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class ConfirmationConsumer {

    private final EmailService emailService;

    public ConfirmationConsumer(EmailService emailService) {
        this.emailService = emailService;
    }

    @KafkaListener(topics = "rendezvous.confirme", groupId = "notification-service-group")
    public void onRendezVousConfirme(RendezVousConfirmeEvent event) {
        var payload = event.rendezVous();
        System.out.println("📩 [notification] rendezvous.confirme reçu — appointmentId="
                + payload.id() + " email=" + payload.emailPatient());

        String contenu = "Votre rendez-vous médical n°" + payload.id()
                + " est confirmé.<br><strong>Motif :</strong> " + payload.motif();

        NotificationEmailDto dto = new NotificationEmailDto(
                payload.emailPatient(),
                "Confirmation de votre rendez-vous n°" + payload.id(),
                contenu
        );

        emailService.envoyerEmail(dto);
        System.out.println("📧 [notification] E-mail envoyé à " + payload.emailPatient());
    }
}