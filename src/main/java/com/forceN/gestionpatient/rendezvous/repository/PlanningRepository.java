package com.forceN.gestionpatient.rendezvous.repository;

import com.forceN.gestionpatient.rendezvous.entities.Planning;
import com.forceN.gestionpatient.rendezvous.entities.RendezVous;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlanningRepository extends JpaRepository<Planning,Integer> {

}
