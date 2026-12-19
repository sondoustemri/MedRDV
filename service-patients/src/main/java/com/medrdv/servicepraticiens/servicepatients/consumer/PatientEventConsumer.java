package com.medrdv.servicepraticiens.servicepatients.consumer;

import com.medrdv.contraevent.commun.EnvelopeEvenement;
import com.medrdv.contraevent.patient.RendezVousPatientRefuseEvent;
import com.medrdv.contraevent.patient.RendezVousPatientValideEvent;
import com.medrdv.contraevent.rendezvous.RendezVousCreeEvent;
import com.medrdv.servicepraticiens.servicepatients.entity.Patient;
import com.medrdv.servicepraticiens.servicepatients.repository.PatientRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class PatientEventConsumer {

    private final PatientRepository patientRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public PatientEventConsumer(PatientRepository patientRepository,
                                KafkaTemplate<String, Object> kafkaTemplate) {
        this.patientRepository = patientRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    @KafkaListener(topics = "rendezvous.cree", groupId = "patients-service-group")
    public void onRendezVousCree(RendezVousCreeEvent event) {
        EnvelopeEvenement env = new EnvelopeEvenement(
                event.eventId(), event.eventVersion(), event.occurredAt(),
                event.correlationId(), event.causationId());

        Long patientId = event.rendezVous().patientId();
        Optional<Patient> patientOpt = patientId == null
                ? Optional.empty()
                : patientRepository.findById(patientId);

        if (patientOpt.isPresent()
                && patientOpt.get().getEmail() != null
                && !patientOpt.get().getEmail().isBlank()) {

            Patient patient = patientOpt.get();
            var enrichi = event.rendezVous()
                    .avecEmailPatient(patient.getEmail())
                    .avecStatut("EN_ATTENTE_CRENEAU");

            RendezVousPatientValideEvent evt =
                    RendezVousPatientValideEvent.depuis(env, enrichi);

            kafkaTemplate.send("rendezvous.patient.valide",
                    event.rendezVous().id().toString(), evt);

            System.out.println("✅ [patients] patient.valide publié — appointmentId="
                    + event.rendezVous().id() + " patientId=" + patientId
                    + " email=" + patient.getEmail());
        } else {
            RendezVousPatientRefuseEvent evt =
                    RendezVousPatientRefuseEvent.depuis(env, event.rendezVous(),
                            "Patient introuvable ou sans email valide");

            kafkaTemplate.send("rendezvous.patient.refuse",
                    event.rendezVous().id().toString(), evt);

            System.out.println("❌ [patients] patient.refuse publié — appointmentId="
                    + event.rendezVous().id() + " patientId=" + patientId);
        }
    }
}