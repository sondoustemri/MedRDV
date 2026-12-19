package com.medrdv.contraevent.patient;

import com.medrdv.contraevent.commun.EnvelopeEvenement;
import com.medrdv.contraevent.commun.RendezVousPayload;
import java.util.UUID;

public record RendezVousPatientRefuseEvent(
        UUID eventId, int eventVersion, String occurredAt,
        String correlationId, UUID causationId,
        RendezVousPayload rendezVous, String motif
) {
    public static RendezVousPatientRefuseEvent depuis(EnvelopeEvenement source,
                                                      RendezVousPayload payload, String motif) {
        EnvelopeEvenement env = EnvelopeEvenement.derive(source);
        return new RendezVousPatientRefuseEvent(env.eventId(), env.eventVersion(),
                env.occurredAt(), env.correlationId(), env.causationId(), payload, motif);
    }
}