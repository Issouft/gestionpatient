package com.forceN.gestionpatient.rendezvous.repository;

import com.forceN.gestionpatient.rendezvous.dto.CreneauDto;
import com.forceN.gestionpatient.rendezvous.entities.Creneau;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CreneauRepository extends JpaRepository<Creneau, Integer> {

    // Récupérer tous les créneaux d'un planning
    List<Creneau> findByPlanningId(Integer planningId);

    // Récupérer les créneaux disponibles
    List<Creneau> findByDisponibleTrue();

    // Récupérer les créneaux disponibles d'un planning
    List<Creneau> findByPlanningIdAndDisponibleTrue(Integer planningId);

}
