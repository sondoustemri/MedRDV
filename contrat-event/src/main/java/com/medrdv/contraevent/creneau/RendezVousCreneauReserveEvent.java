package com.medrdv.contraevent.creneau;

import com.medrdv.contraevent.commun.EnvelopeEvenement;
import com.medrdv.contraevent.commun.RendezVousPayload;
import java.util.UUID;

public record RendezVousCreneauReserveEvent(
        UUID eventId, int eventVersion, String occurredAt,
        String correlationId, UUID causationId,
        RendezVousPayload rendezVous
) {
    public static RendezVousCreneauReserveEvent depuis(EnvelopeEvenement source,
                                                       RendezVousPayload payload) {
        EnvelopeEvenement env = EnvelopeEvenement.derive(source);
        return new RendezVousCreneauReserveEvent(env.eventId(), env.eventVersion(),
                env.occurredAt(), env.correlationId(), env.causationId(), payload);
    }
}