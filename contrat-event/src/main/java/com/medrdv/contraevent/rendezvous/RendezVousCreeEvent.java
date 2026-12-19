package com.medrdv.contraevent.rendezvous;

import com.medrdv.contraevent.commun.EnvelopeEvenement;
import com.medrdv.contraevent.commun.RendezVousPayload;
import java.util.UUID;

public record RendezVousCreeEvent(
        UUID eventId, int eventVersion, String occurredAt,
        String correlationId, UUID causationId,
        RendezVousPayload rendezVous
) {
    public static RendezVousCreeEvent depuis(String correlationId, RendezVousPayload payload) {
        EnvelopeEvenement env = EnvelopeEvenement.racine(correlationId);
        return new RendezVousCreeEvent(env.eventId(), env.eventVersion(),
                env.occurredAt(), env.correlationId(), env.causationId(), payload);
    }
}