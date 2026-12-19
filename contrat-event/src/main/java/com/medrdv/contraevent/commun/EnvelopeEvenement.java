package com.medrdv.contraevent.commun;

import java.time.Instant;
import java.util.UUID;

public record EnvelopeEvenement(
        UUID eventId,
        int eventVersion,
        String occurredAt,
        String correlationId,
        UUID causationId
) {
    public static EnvelopeEvenement racine(String correlationId) {
        return new EnvelopeEvenement(UUID.randomUUID(), 1,
                Instant.now().toString(), correlationId, null);
    }

    public static EnvelopeEvenement derive(EnvelopeEvenement source) {
        return new EnvelopeEvenement(UUID.randomUUID(), 1,
                Instant.now().toString(),
                source.correlationId(), source.eventId());
    }
}