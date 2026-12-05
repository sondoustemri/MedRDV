package com.medrdv.servicerendezvous.messaging.event;

import java.util.UUID;

public record NotificationEmailRequestedEvent(
        UUID eventId,
        int eventVersion,
        String occurredAt,
        String correlationId,
        Long rendezvousId,
        String email,
        String sujet,
        String contenu
) {}