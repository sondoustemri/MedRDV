package com.medrdv.servicepraticiens.service;

import com.medrdv.contraevent.commun.RendezVousPayload;
import com.medrdv.servicepraticiens.entity.Reservation;
import com.medrdv.servicepraticiens.repository.AvailabilityRepository;
import com.medrdv.servicepraticiens.repository.ReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Service
public class CreneauService {

    private final AvailabilityRepository availabilityRepository;
    private final ReservationRepository reservationRepository;

    public CreneauService(AvailabilityRepository availabilityRepository,
                          ReservationRepository reservationRepository) {
        this.availabilityRepository = availabilityRepository;
        this.reservationRepository = reservationRepository;
    }

    @Transactional
    public RendezVousPayload reserverCreneau(RendezVousPayload payload) {
        Optional<Reservation> existante =
                reservationRepository.findByRendezVousId(payload.id());

        Long availabilityId = payload.availabilityId();

        if (existante.isPresent()) {
            System.out.println("♻️ Réservation déjà existante — appointmentId=" + payload.id());
        } else {
            int updated = availabilityRepository.transitionStatut(
                    availabilityId, "LIBRE", "RESERVE");
            if (updated == 0) {
                throw new IllegalStateException(
                        "Créneau indisponible (availabilityId=" + availabilityId + ")");
            }
            Reservation r = new Reservation();
            r.setRendezVousId(payload.id());
            r.setAvailabilityId(availabilityId);
            r.setStatut("ACQUISE");
            reservationRepository.save(r);
            System.out.println("✅ Créneau réservé — availabilityId=" + availabilityId
                    + " appointmentId=" + payload.id());
        }

        BigDecimal total = BigDecimal.valueOf(200);
        return payload.avecPrixTotal(total).avecStatut("EN_ATTENTE_CRENEAU");
    }

    @Transactional
    public void libererCreneau(Long rendezvousId) {
        Optional<Reservation> opt = reservationRepository.findByRendezVousId(rendezvousId);
        if (opt.isEmpty()) return;

        Reservation r = opt.get();
        if ("LIBEREE".equals(r.getStatut())) {
            System.out.println("♻️ Compensation ignorée (déjà LIBEREE) — appointmentId=" + rendezvousId);
            return;
        }

        availabilityRepository.transitionStatut(r.getAvailabilityId(), "RESERVE", "LIBRE");
        r.setStatut("LIBEREE");
        reservationRepository.save(r);
        System.out.println("♻️ Compensation effectuée : créneau libéré — appointmentId=" + rendezvousId);
    }
}