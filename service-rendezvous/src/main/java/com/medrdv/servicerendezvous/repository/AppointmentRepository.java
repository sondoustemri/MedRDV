package com.medrdv.servicerendezvous.repository;

import com.medrdv.servicerendezvous.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByPatientId(Long patientId);
    Optional<Appointment> findByIdempotencyKey(String idempotencyKey);

    @Modifying
    @Query("UPDATE Appointment a SET a.statut = :nouveauStatut " +
            "WHERE a.id = :id AND a.statut IN :statutsAutorises")
    int transitionStatut(@Param("id") Long id,
                         @Param("nouveauStatut") String nouveauStatut,
                         @Param("statutsAutorises") List<String> statutsAutorises);
}