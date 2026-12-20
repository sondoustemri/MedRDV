package com.medrdv.servicerendezvous.read;

import com.medrdv.contraevent.creneau.RendezVousCreneauRefuseEvent;
import com.medrdv.contraevent.creneau.RendezVousCreneauReserveEvent;
import com.medrdv.contraevent.patient.RendezVousPatientRefuseEvent;
import com.medrdv.contraevent.patient.RendezVousPatientValideEvent;
import com.medrdv.contraevent.rendezvous.RendezVousAnnuleEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Component
public class AppointmentProjector {

    private final AppointmentVueRepository repo;

    public AppointmentProjector(AppointmentVueRepository repo) {
        this.repo = repo;
    }

    private int rang(String statut) {
        return switch (statut) {
            case "EN_ATTENTE_PATIENT" -> 1;
            case "EN_ATTENTE_CRENEAU" -> 2;
            case "CONFIRME" -> 3;
            case "ANNULE" -> 3;
            default -> 0;
        };
    }

    private void appliquer(Long id, String cible, java.util.function.Consumer<AppointmentVue> enrich) {
        AppointmentVue vue = repo.findById(id).orElse(null);
        if (vue == null) return;
        if (rang(cible) < rang(vue.getStatut())) {
            System.out.println("♻️ Fait obsolète ignoré — id=" + id
                    + " courant=" + vue.getStatut() + " cible=" + cible);
            return;
        }
        if (enrich != null) enrich.accept(vue);
        vue.setStatut(cible);
        vue.setStatutRang(rang(cible));
        vue.setDerniereMaj(Instant.now());
        repo.save(vue);
        System.out.println("✅ Vue mise à jour — id=" + id + " → " + cible);
    }

    @KafkaListener(
            topics = "rendezvous.patient.valide",
            groupId = "projection-rendezvous-group",
            properties = "spring.json.value.default.type=com.medrdv.contraevent.patient.RendezVousPatientValideEvent")
    @Transactional
    public void onPatientValide(RendezVousPatientValideEvent event) {
        appliquer(event.rendezVous().id(), "EN_ATTENTE_CRENEAU", vue -> {
            vue.setPatientNom(event.rendezVous().patientNom());
            vue.setEmailPatient(event.rendezVous().emailPatient());
        });
    }

    @KafkaListener(
            topics = "rendezvous.patient.refuse",
            groupId = "projection-rendezvous-group",
            properties = "spring.json.value.default.type=com.medrdv.contraevent.patient.RendezVousPatientRefuseEvent")
    @Transactional
    public void onPatientRefuse(RendezVousPatientRefuseEvent event) {
        appliquer(event.rendezVous().id(), "ANNULE", null);
    }

    @KafkaListener(
            topics = "rendezvous.creneau.reserve",
            groupId = "projection-rendezvous-group",
            properties = "spring.json.value.default.type=com.medrdv.contraevent.creneau.RendezVousCreneauReserveEvent")
    @Transactional
    public void onCreneauReserve(RendezVousCreneauReserveEvent event) {
        appliquer(event.rendezVous().id(), "CONFIRME", vue -> {
            vue.setDoctorNom(event.rendezVous().doctorNom());
            vue.setDoctorSpecialite(event.rendezVous().doctorSpecialite());
            vue.setDateHeure(event.rendezVous().dateHeure());
        });
    }

    @KafkaListener(
            topics = "rendezvous.creneau.refuse",
            groupId = "projection-rendezvous-group",
            properties = "spring.json.value.default.type=com.medrdv.contraevent.creneau.RendezVousCreneauRefuseEvent")
    @Transactional
    public void onCreneauRefuse(RendezVousCreneauRefuseEvent event) {
        appliquer(event.rendezVous().id(), "ANNULE", null);
    }

    @KafkaListener(
            topics = "rendezvous.annule",
            groupId = "projection-rendezvous-group",
            properties = "spring.json.value.default.type=com.medrdv.contraevent.rendezvous.RendezVousAnnuleEvent")
    @Transactional
    public void onAnnule(RendezVousAnnuleEvent event) {
        appliquer(event.rendezVous().id(), "ANNULE", null);
    }
}