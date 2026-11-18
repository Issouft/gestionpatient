package com.forceN.gestionpatient.rendezvous.service;

import com.forceN.gestionpatient.rendezvous.entities.Notification;
import com.forceN.gestionpatient.rendezvous.enums.TypeNotification;
import com.forceN.gestionpatient.rendezvous.repository.NotificationRepository;
import com.forceN.gestionpatient.utilisateur.entities.Utilisateur;
import com.forceN.gestionpatient.utilisateur.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UtilisateurRepository utilisateurRepository;

    // Créer une notification
    public Notification creer(
            String message,
            TypeNotification type,
            Integer destinataireId) {

        Utilisateur destinataire = utilisateurRepository.findById(destinataireId)
                .orElseThrow(() ->
                        new RuntimeException("Destinataire introuvable"));

        Notification notification = Notification.builder()
                .message(message)
                .type(type)
                .dateEnvoi(LocalDateTime.now())
                .lue(false)
                .destinataire(destinataire)
                .build();

        return notificationRepository.save(notification);
    }

    // Lister toutes les notifications
    @Transactional(readOnly = true)
    public List<Notification> lister() {

        return notificationRepository.findAll();
    }

    // Rechercher les notifications d'un utilisateur
    @Transactional(readOnly = true)
    public List<Notification> rechercherParDestinataire(Integer destinataireId) {

        return notificationRepository.findByDestinataireId(destinataireId);
    }

    // Rechercher les notifications non lues
    @Transactional(readOnly = true)
    public List<Notification> rechercherNonLues(Integer destinataireId) {

        return notificationRepository.findByDestinataireIdAndLueFalse(destinataireId);
    }

    // Marquer une notification comme lue
    public Notification marquerCommeLue(Integer id) {

        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Notification introuvable"));

        notification.marquerCommeLue();

        return notificationRepository.save(notification);
    }

    // Supprimer une notification
    public void supprimer(Integer id) {

        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Notification introuvable"));

        notificationRepository.delete(notification);
    }
}