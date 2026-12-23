package com.forceN.gestionpatient.rendezvous.repository;

import com.forceN.gestionpatient.rendezvous.entities.Creneau;
import com.forceN.gestionpatient.rendezvous.entities.RendezVous;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RendezVousRepository extends JpaRepository<RendezVous,Integer> {

}
