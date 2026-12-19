package com.medrdv.contraevent.commun;

import java.math.BigDecimal;

public record RendezVousPayload(
        Long id,
        Long patientId,
        Long doctorId,
        Long availabilityId,
        String emailPatient,
        String motif,
        String dateRendezVous,
        BigDecimal prixTotal,
        String statut
) {
    public RendezVousPayload avecEmailPatient(String email) {
        return new RendezVousPayload(id, patientId, doctorId, availabilityId,
                email, motif, dateRendezVous, prixTotal, statut);
    }

    public RendezVousPayload avecPrixTotal(BigDecimal total) {
        return new RendezVousPayload(id, patientId, doctorId, availabilityId,
                emailPatient, motif, dateRendezVous, total, statut);
    }

    public RendezVousPayload avecStatut(String nouveauStatut) {
        return new RendezVousPayload(id, patientId, doctorId, availabilityId,
                emailPatient, motif, dateRendezVous, prixTotal, nouveauStatut);
    }
}