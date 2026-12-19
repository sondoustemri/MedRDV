package com.medrdv.servicepraticiens.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "reservations",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_reservation_rendezvous",
                columnNames = "rendezvous_id"))
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "rendezvous_id", nullable = false, unique = true)
    private Long rendezVousId;

    @Column(name = "availability_id", nullable = false)
    private Long availabilityId;

    @Column(nullable = false, length = 30)
    private String statut;

    public Reservation() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getRendezVousId() { return rendezVousId; }
    public void setRendezVousId(Long rendezVousId) { this.rendezVousId = rendezVousId; }

    public Long getAvailabilityId() { return availabilityId; }
    public void setAvailabilityId(Long availabilityId) { this.availabilityId = availabilityId; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
}