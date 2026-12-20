package com.medrdv.servicerendezvous.read;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "appointment_vue")
public class AppointmentVue {

    @Id
    private Long id;

    private Long patientId;
    private String patientNom;
    private String emailPatient;

    private Long doctorId;
    private String doctorNom;
    private String doctorSpecialite;

    private Long availabilityId;
    private String dateHeure;

    private String motif;
    private String statut;
    private Integer statutRang;
    private Instant derniereMaj;

    public AppointmentVue() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }
    public String getPatientNom() { return patientNom; }
    public void setPatientNom(String patientNom) { this.patientNom = patientNom; }
    public String getEmailPatient() { return emailPatient; }
    public void setEmailPatient(String emailPatient) { this.emailPatient = emailPatient; }
    public Long getDoctorId() { return doctorId; }
    public void setDoctorId(Long doctorId) { this.doctorId = doctorId; }
    public String getDoctorNom() { return doctorNom; }
    public void setDoctorNom(String doctorNom) { this.doctorNom = doctorNom; }
    public String getDoctorSpecialite() { return doctorSpecialite; }
    public void setDoctorSpecialite(String doctorSpecialite) { this.doctorSpecialite = doctorSpecialite; }
    public Long getAvailabilityId() { return availabilityId; }
    public void setAvailabilityId(Long availabilityId) { this.availabilityId = availabilityId; }
    public String getDateHeure() { return dateHeure; }
    public void setDateHeure(String dateHeure) { this.dateHeure = dateHeure; }
    public String getMotif() { return motif; }
    public void setMotif(String motif) { this.motif = motif; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
    public Integer getStatutRang() { return statutRang; }
    public void setStatutRang(Integer statutRang) { this.statutRang = statutRang; }
    public Instant getDerniereMaj() { return derniereMaj; }
    public void setDerniereMaj(Instant derniereMaj) { this.derniereMaj = derniereMaj; }
}