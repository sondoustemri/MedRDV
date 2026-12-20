package com.medrdv.servicepraticiens.servicepatients.outbox;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "processed_event")
public class ProcessedEvent {

    @Id
    @Column(name = "event_id")
    private UUID eventId;

    @Column(name = "traite_le", nullable = false)
    private Instant traiteLe;

    public ProcessedEvent() {}

    public ProcessedEvent(UUID eventId, Instant traiteLe) {
        this.eventId = eventId;
        this.traiteLe = traiteLe;
    }

    public UUID getEventId() { return eventId; }
    public void setEventId(UUID eventId) { this.eventId = eventId; }
    public Instant getTraiteLe() { return traiteLe; }
    public void setTraiteLe(Instant traiteLe) { this.traiteLe = traiteLe; }
}