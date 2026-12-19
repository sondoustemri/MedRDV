package com.medrdv.contraevent.patient;

import com.medrdv.contraevent.commun.EnvelopeEvenement;
import com.medrdv.contraevent.commun.RendezVousPayload;
import java.util.UUID;

public record RendezVousPatientValideEvent(
        UUID eventId, int eventVersion, String occurredAt,
        String correlationId, UUID causationId,
        RendezVousPayload rendezVous
) {
    public static RendezVousPatientValideEvent depuis(EnvelopeEvenement source,
                                                      RendezVousPayload payload) {
        EnvelopeEvenement env = EnvelopeEvenement.derive(source);
        return new RendezVousPatientValideEvent(env.eventId(), env.eventVersion(),
                env.occurredAt(), env.correlationId(), env.causationId(), payload);
    }
}