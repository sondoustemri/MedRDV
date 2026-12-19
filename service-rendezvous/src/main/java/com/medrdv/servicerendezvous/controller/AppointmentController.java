package com.medrdv.servicerendezvous.controller;

import com.medrdv.servicerendezvous.dto.AppointmentDTO;
import com.medrdv.servicerendezvous.dto.AppointmentEnrichedDTO;
import com.medrdv.servicerendezvous.entity.Appointment;
import com.medrdv.servicerendezvous.service.AppointmentService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @GetMapping
    public ResponseEntity<List<Appointment>> getAllAppointments() {
        return ResponseEntity.ok(appointmentService.getAllAppointments());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Appointment> getAppointmentById(@PathVariable Long id) {
        return ResponseEntity.ok(appointmentService.getAppointmentById(id));
    }

    @PostMapping
    public ResponseEntity<Appointment> createAppointment(
            @Valid @RequestBody AppointmentDTO dto,
            @NotNull(message = "La clé d'idempotence est obligatoire")
            @NotBlank(message = "La clé d'idempotence ne peut pas être vide")
            @Size(max = 255, message = "La clé d'idempotence est trop longue")
            @RequestHeader(value = "Idempotency-Key") String idempotencyKey) {

        Appointment appointment = new Appointment();
        appointment.setPatientId(dto.getPatientId());
        appointment.setDoctorId(dto.getDoctorId());
        appointment.setAvailabilityId(dto.getAvailabilityId());
        appointment.setMotif(dto.getMotif());

        Appointment saved = appointmentService.createAppointment(appointment, idempotencyKey);

        // V8 : 202 Accepted + Location (la confirmation arrive par événements)
        return ResponseEntity.accepted()
                .location(URI.create("/appointments/" + saved.getId()))
                .body(saved);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAppointment(@PathVariable Long id) {
        appointmentService.deleteAppointment(id);
        return ResponseEntity.noContent().build();
    }

    // === ENDPOINT ENRICHI (GET synchrone via OpenFeign, inchangé) ===
    @GetMapping("/{id}/enriched")
    public ResponseEntity<AppointmentEnrichedDTO> getEnrichedAppointment(@PathVariable Long id) {
        return ResponseEntity.ok(appointmentService.getEnrichedAppointment(id));
    }
}