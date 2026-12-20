package com.medrdv.servicerendezvous.controller;

import com.medrdv.servicerendezvous.dto.AppointmentDTO;
import com.medrdv.servicerendezvous.entity.Appointment;
import com.medrdv.servicerendezvous.read.AppointmentVue;
import com.medrdv.servicerendezvous.read.AppointmentVueRepository;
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
    private final AppointmentVueRepository vueRepo;

    public AppointmentController(AppointmentService appointmentService,
                                 AppointmentVueRepository vueRepo) {
        this.appointmentService = appointmentService;
        this.vueRepo = vueRepo;
    }

    @GetMapping
    public ResponseEntity<List<AppointmentVue>> getAll() {
        return ResponseEntity.ok(vueRepo.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<AppointmentVue> getById(@PathVariable Long id) {
        return vueRepo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/enriched")
    public ResponseEntity<AppointmentVue> getEnriched(@PathVariable Long id) {
        return vueRepo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Appointment> createAppointment(
            @Valid @RequestBody AppointmentDTO dto,
            @NotNull @NotBlank @Size(max = 255)
            @RequestHeader(value = "Idempotency-Key") String idempotencyKey) {

        Appointment appointment = new Appointment();
        appointment.setPatientId(dto.getPatientId());
        appointment.setDoctorId(dto.getDoctorId());
        appointment.setAvailabilityId(dto.getAvailabilityId());
        appointment.setMotif(dto.getMotif());

        Appointment saved = appointmentService.createAppointment(appointment, idempotencyKey);

        return ResponseEntity.accepted()
                .location(URI.create("/appointments/" + saved.getId()))
                .body(saved);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAppointment(@PathVariable Long id) {
        appointmentService.deleteAppointment(id);
        return ResponseEntity.noContent().build();
    }
}