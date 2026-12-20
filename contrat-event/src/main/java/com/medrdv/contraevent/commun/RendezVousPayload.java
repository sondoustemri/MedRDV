package com.medrdv.contraevent.commun;

import java.math.BigDecimal;

public record RendezVousPayload(
        Long id,
        Long patientId,
        String patientNom,
        String emailPatient,
        Long doctorId,
        String doctorNom,
        String doctorSpecialite,
        Long availabilityId,
        String dateHeure,
        String motif,
        String dateRendezVous,
        BigDecimal prixTotal,
        String statut
) {
    public RendezVousPayload avecPatient(String nom, String email) {
        return new RendezVousPayload(id, patientId, nom, email,
                doctorId, doctorNom, doctorSpecialite,
                availabilityId, dateHeure, motif, dateRendezVous, prixTotal, statut);
    }

    public RendezVousPayload avecDoctor(String nom, String specialite) {
        return new RendezVousPayload(id, patientId, patientNom, emailPatient,
                doctorId, nom, specialite,
                availabilityId, dateHeure, motif, dateRendezVous, prixTotal, statut);
    }

    public RendezVousPayload avecDateHeure(String dateHeure) {
        return new RendezVousPayload(id, patientId, patientNom, emailPatient,
                doctorId, doctorNom, doctorSpecialite,
                availabilityId, dateHeure, motif, dateRendezVous, prixTotal, statut);
    }

    public RendezVousPayload avecPrixTotal(BigDecimal total) {
        return new RendezVousPayload(id, patientId, patientNom, emailPatient,
                doctorId, doctorNom, doctorSpecialite,
                availabilityId, dateHeure, motif, dateRendezVous, total, statut);
    }

    public RendezVousPayload avecStatut(String s) {
        return new RendezVousPayload(id, patientId, patientNom, emailPatient,
                doctorId, doctorNom, doctorSpecialite,
                availabilityId, dateHeure, motif, dateRendezVous, prixTotal, s);
    }
}