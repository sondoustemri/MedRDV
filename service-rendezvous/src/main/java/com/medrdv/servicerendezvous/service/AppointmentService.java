package com.medrdv.servicerendezvous.service;

import com.medrdv.contraevent.commun.RendezVousPayload;
import com.medrdv.servicerendezvous.client.PatientClient;
import com.medrdv.servicerendezvous.dto.AppointmentEnrichedDTO;
import com.medrdv.servicerendezvous.entity.Appointment;
import com.medrdv.servicerendezvous.exception.ServiceExterneIndisponibleException;
import com.medrdv.servicerendezvous.publisher.RendezVousPublisher;
import com.medrdv.servicerendezvous.repository.AppointmentRepository;
import feign.FeignException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Instant;
import java.util.List;

@Service
@Transactional
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final ResilientClientService resilientClientService;
    private final PatientClient patientClient;
    private final RendezVousPublisher rendezVousPublisher;

    public AppointmentService(AppointmentRepository appointmentRepository,
                              ResilientClientService resilientClientService,
                              PatientClient patientClient,
                              RendezVousPublisher rendezVousPublisher) {
        this.appointmentRepository = appointmentRepository;
        this.resilientClientService = resilientClientService;
        this.patientClient = patientClient;
        this.rendezVousPublisher = rendezVousPublisher;
    }

    @Transactional(readOnly = true)
    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Appointment getAppointmentById(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rendez-vous introuvable avec l'ID " + id));
    }

    public Appointment createAppointment(Appointment appointment, String idempotencyKey) {
        if (idempotencyKey == null || idempotencyKey.isBlank() || idempotencyKey.length() > 255) {
            throw new IllegalArgumentException("Clé d'idempotence invalide.");
        }
        if (appointmentRepository.findByIdempotencyKey(idempotencyKey).isPresent()) {
            throw new IllegalArgumentException("Opération déjà traitée.");
        }

        // Vérifications Feign (lectures synchrones)
        try {
            resilientClientService.getPatientSecurise(appointment.getPatientId());
        } catch (ServiceExterneIndisponibleException e) { throw e; }
        catch (FeignException.NotFound e) {
            throw new RuntimeException("Patient introuvable avec l'ID " + appointment.getPatientId());
        }
        try {
            resilientClientService.getDoctorSecurise(appointment.getDoctorId());
        } catch (ServiceExterneIndisponibleException e) { throw e; }
        catch (FeignException.NotFound e) {
            throw new RuntimeException("Docteur introuvable avec l'ID " + appointment.getDoctorId());
        }
        try {
            resilientClientService.getAvailabilitySecurise(
                    appointment.getDoctorId(), appointment.getAvailabilityId());
        } catch (ServiceExterneIndisponibleException e) { throw e; }
        catch (FeignException.NotFound e) {
            throw new RuntimeException("Créneau introuvable ou n'appartient pas à ce docteur.");
        }

        // Sauvegarde en EN_ATTENTE_PATIENT
        appointment.setStatut("EN_ATTENTE_PATIENT");
        appointment.setIdempotencyKey(idempotencyKey);
        Appointment saved = appointmentRepository.save(appointment);

        // Payload initial
        RendezVousPayload payload = new RendezVousPayload(
                saved.getId(),
                saved.getPatientId(),
                saved.getDoctorId(),
                saved.getAvailabilityId(),
                null,
                saved.getMotif(),
                Instant.now().toString(),
                null,
                "EN_ATTENTE_PATIENT"
        );

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                rendezVousPublisher.publierRendezVousCree(idempotencyKey, payload);
            }
        });

        return saved;
    }

    public void deleteAppointment(Long id) {
        Appointment appointment = getAppointmentById(id);
        appointmentRepository.delete(appointment);
    }

    @Transactional(readOnly = true)
    public AppointmentEnrichedDTO getEnrichedAppointment(Long id) {
        Appointment appointment = getAppointmentById(id);
        AppointmentEnrichedDTO enriched = new AppointmentEnrichedDTO();
        enriched.setAppointment(appointment);
        enriched.setPatient(resilientClientService.getPatientSecuriseTolerant(appointment.getPatientId()));
        enriched.setDoctor(resilientClientService.getDoctorSecuriseTolerant(appointment.getDoctorId()));
        enriched.setAvailability(resilientClientService.getAvailabilitySecurise(
                appointment.getDoctorId(), appointment.getAvailabilityId()));
        try {
            enriched.setMedicalRecord(patientClient.getMedicalRecordByPatientId(appointment.getPatientId()));
        } catch (Exception e) {
            enriched.setMedicalRecord(null);
        }
        return enriched;
    }
}