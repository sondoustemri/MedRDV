package com.medrdv.notification.dto;

public record NotificationEmailDto(
        String destinataire,
        String objet,
        String contenu
) {}