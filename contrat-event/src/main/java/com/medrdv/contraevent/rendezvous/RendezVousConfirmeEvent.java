package com.medrdv.contraevent.rendezvous;

import com.medrdv.contraevent.commun.EnvelopeEvenement;
import com.medrdv.contraevent.commun.RendezVousPayload;
import java.util.UUID;

public record RendezVousConfirmeEvent(
        UUID eventId, int eventVersion, String occurredAt,
        String correlationId, UUID causationId,
        RendezVousPayload rendezVous
) {
    public static RendezVousConfirmeEvent depuis(EnvelopeEvenement source, RendezVousPayload payload) {
        EnvelopeEvenement env = EnvelopeEvenement.derive(source);
        return new RendezVousConfirmeEvent(env.eventId(), env.eventVersion(),
                env.occurredAt(), env.correlationId(), env.causationId(), payload);
    }
}