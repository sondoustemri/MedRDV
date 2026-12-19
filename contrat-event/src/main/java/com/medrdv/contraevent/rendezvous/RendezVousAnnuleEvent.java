package com.medrdv.contraevent.rendezvous;

import com.medrdv.contraevent.commun.EnvelopeEvenement;
import com.medrdv.contraevent.commun.RendezVousPayload;
import java.util.UUID;

public record RendezVousAnnuleEvent(
        UUID eventId, int eventVersion, String occurredAt,
        String correlationId, UUID causationId,
        RendezVousPayload rendezVous, String motif
) {
    public static RendezVousAnnuleEvent depuis(EnvelopeEvenement source,
                                               RendezVousPayload payload, String motif) {
        EnvelopeEvenement env = EnvelopeEvenement.derive(source);
        return new RendezVousAnnuleEvent(env.eventId(), env.eventVersion(),
                env.occurredAt(), env.correlationId(), env.causationId(), payload, motif);
    }
}