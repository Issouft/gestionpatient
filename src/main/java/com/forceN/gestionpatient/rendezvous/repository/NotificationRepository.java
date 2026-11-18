package com.forceN.gestionpatient.rendezvous.repository;

import com.forceN.gestionpatient.rendezvous.entities.RendezVous;
import com.forceN.gestionpatient.rendezvous.entities.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification,Integer> {

    List<Notification> findByDestinataireIdAndLueFalse(Integer destinataireId);

    List<Notification> findByDestinataireId(Integer destinataireId);
}
