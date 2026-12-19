package com.medrdv.servicepraticiens.repository;

import com.medrdv.servicepraticiens.entity.Availability;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AvailabilityRepository extends JpaRepository<Availability, Long> {
    List<Availability> findByDoctorId(Long doctorId);

    @Modifying
    @Query("UPDATE Availability a SET a.statut = :nouveauStatut " +
            "WHERE a.id = :id AND a.statut = :statutAttendu")
    int transitionStatut(@Param("id") Long id,
                         @Param("statutAttendu") String statutAttendu,
                         @Param("nouveauStatut") String nouveauStatut);
}