package com.medrdv.contraevent.creneau;

import com.medrdv.contraevent.commun.EnvelopeEvenement;
import com.medrdv.contraevent.commun.RendezVousPayload;
import java.util.UUID;

public record RendezVousCreneauRefuseEvent(
        UUID eventId, int eventVersion, String occurredAt,
        String correlationId, UUID causationId,
        RendezVousPayload rendezVous, String motif
) {
    public static RendezVousCreneauRefuseEvent depuis(EnvelopeEvenement source,
                                                      RendezVousPayload payload, String motif) {
        EnvelopeEvenement env = EnvelopeEvenement.derive(source);
        return new RendezVousCreneauRefuseEvent(env.eventId(), env.eventVersion(),
                env.occurredAt(), env.correlationId(), env.causationId(), payload, motif);
    }
}