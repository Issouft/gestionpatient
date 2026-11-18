package com.forceN.gestionpatient.rendezvous.controller;

import com.forceN.gestionpatient.rendezvous.entities.Notification;
import com.forceN.gestionpatient.rendezvous.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    // Lister toutes les notifications
    @GetMapping
    public ResponseEntity<List<Notification>> lister() {

        return ResponseEntity.ok(notificationService.lister());
    }

    // Rechercher les notifications d'un utilisateur
    @GetMapping("/utilisateur/{destinataireId}")
    public ResponseEntity<List<Notification>> rechercherParDestinataire(
            @PathVariable Integer destinataireId) {

        return ResponseEntity.ok(
                notificationService.rechercherParDestinataire(destinataireId)
        );
    }

    // Rechercher les notifications non lues d'un utilisateur
    @GetMapping("/utilisateur/{destinataireId}/non-lues")
    public ResponseEntity<List<Notification>> rechercherNonLues(
            @PathVariable Integer destinataireId) {

        return ResponseEntity.ok(
                notificationService.rechercherNonLues(destinataireId)
        );
    }

    // Marquer une notification comme lue
    @PatchMapping("/{id}/lue")
    public ResponseEntity<Notification> marquerCommeLue(
            @PathVariable Integer id) {

        return ResponseEntity.ok(
                notificationService.marquerCommeLue(id)
        );
    }

    // Supprimer une notification
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(
            @PathVariable Integer id) {

        notificationService.supprimer(id);

        return ResponseEntity.noContent().build();
    }
}