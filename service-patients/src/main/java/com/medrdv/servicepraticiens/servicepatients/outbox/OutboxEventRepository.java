package com.medrdv.servicepraticiens.servicepatients.outbox;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, Long> {

    @Query("SELECT o FROM OutboxEvent o WHERE o.statut = 0 AND o.creeLe < :limite")
    List<OutboxEvent> findPendingOlderThan(@Param("limite") Instant limite);
}