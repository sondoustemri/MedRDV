package com.medrdv.servicerendezvous.service;

import com.medrdv.contraevent.commun.RendezVousPayload;
import com.medrdv.servicerendezvous.client.PatientClient;
import com.medrdv.servicerendezvous.entity.Appointment;
import com.medrdv.servicerendezvous.exception.ServiceExterneIndisponibleException;
import com.medrdv.servicerendezvous.publisher.RendezVousPublisher;
import com.medrdv.servicerendezvous.read.AppointmentVue;
import com.medrdv.servicerendezvous.read.AppointmentVueRepository;
import com.medrdv.servicerendezvous.repository.AppointmentRepository;
import feign.FeignException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@Transactional
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final AppointmentVueRepository vueRepository;
    private final ResilientClientService resilientClientService;
    private final PatientClient patientClient;
    private final RendezVousPublisher rendezVousPublisher;

    public AppointmentService(AppointmentRepository appointmentRepository,
                              AppointmentVueRepository vueRepository,
                              ResilientClientService resilientClientService,
                              PatientClient patientClient,
                              RendezVousPublisher rendezVousPublisher) {
        this.appointmentRepository = appointmentRepository;
        this.vueRepository = vueRepository;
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

        appointment.setStatut("EN_ATTENTE_PATIENT");
        appointment.setIdempotencyKey(idempotencyKey);
        Appointment saved = appointmentRepository.save(appointment);

        // ✅ V8.2 : naissance de la vue dans la même transaction
        AppointmentVue vue = new AppointmentVue();
        vue.setId(saved.getId());
        vue.setPatientId(saved.getPatientId());
        vue.setDoctorId(saved.getDoctorId());
        vue.setAvailabilityId(saved.getAvailabilityId());
        vue.setMotif(saved.getMotif());
        vue.setStatut("EN_ATTENTE_PATIENT");
        vue.setStatutRang(1);
        vue.setDerniereMaj(Instant.now());
        vueRepository.save(vue);

        RendezVousPayload payload = new RendezVousPayload(
                saved.getId(),
                saved.getPatientId(),
                null,
                null,
                saved.getDoctorId(),
                null,
                null,
                saved.getAvailabilityId(),
                null,
                saved.getMotif(),
                Instant.now().toString(),
                null,
                "EN_ATTENTE_PATIENT"
        );
        rendezVousPublisher.publierRendezVousCree(idempotencyKey, payload);

        return saved;
    }

    public void deleteAppointment(Long id) {
        Appointment appointment = getAppointmentById(id);
        appointmentRepository.delete(appointment);
    }

    @Transactional(readOnly = true)
    public AppointmentVue getVueById(Long id) {
        return vueRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Vue introuvable pour RDV " + id));
    }


}