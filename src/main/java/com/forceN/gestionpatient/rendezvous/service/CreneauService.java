package com.forceN.gestionpatient.rendezvous.service;

import com.forceN.gestionpatient.commun.exception.ApplicationException;
import com.forceN.gestionpatient.rendezvous.dto.CreneauDto;
import com.forceN.gestionpatient.rendezvous.entities.Creneau;
import com.forceN.gestionpatient.rendezvous.entities.Planning;
import com.forceN.gestionpatient.rendezvous.exception.RendezVousErreur;
import com.forceN.gestionpatient.rendezvous.repository.CreneauRepository;
import com.forceN.gestionpatient.rendezvous.repository.PlanningRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CreneauService {

    private final CreneauRepository creneauRepository;
    private final PlanningRepository planningRepository;

//Recupérer les éléments se la base sous forme dto
    public CreneauDto convertirCreneauEnDto(Creneau creneau) {

        CreneauDto dto = new CreneauDto();

        dto.setDate(creneau.getDate());
        dto.setHeureDebut(creneau.getHeureDebut());
        dto.setHeureFin(creneau.getHeureFin());
        dto.setDisponible(creneau.isDisponible());
        dto.setPlanningId(creneau.getPlanning().getId());
        return dto;
    }

    public CreneauService(
            CreneauRepository creneauRepository,
            PlanningRepository planningRepository) {

        this.creneauRepository = creneauRepository;
        this.planningRepository = planningRepository;
    }

    // Récupérer tous les créneaux
    public List<CreneauDto> getAllCreneau() {
        return creneauRepository.findAll()
                .stream().map(this::convertirCreneauEnDto).toList();
    }

    // Rechercher un créneau par ID
    public CreneauDto getCreneauById(int id) {

        Creneau creneau= creneauRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(
                        RendezVousErreur.CRENEAU_INTROUVABLE,
                        "Le créneau demandé n'existe pas."
                ));
        return convertirCreneauEnDto(creneau);

    }

    // Enregistrer un créneau
    public CreneauDto saveCreneau(CreneauDto dto) {

        // Rechercher le planning à partir de son identifiant
        Planning planning = planningRepository.findById(dto.getPlanningId())
                .orElseThrow(() -> new ApplicationException(
                        RendezVousErreur.PLANNING_INTROUVABLE,
                        "Le planning demandé n'existe pas."
                ));

        // Créer un nouveau créneau
        Creneau creneau = new Creneau();
        creneau.setDate(dto.getDate());
        creneau.setHeureDebut(dto.getHeureDebut());
        creneau.setHeureFin(dto.getHeureFin());
        creneau.setDisponible(dto.isDisponible());
        creneau.setPlanning(planning);// Associer le planning au créneau

        Creneau creneauResult = creneauRepository.save(creneau);

        return convertirCreneauEnDto(creneauResult);
    }

    // Modifier un créneau
    public CreneauDto updateCreneauById(int id, CreneauDto dto) {

        Creneau creneau = creneauRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(
                        RendezVousErreur.CRENEAU_INTROUVABLE,
                        "Le créneau demandé n'existe pas."
                ));

        Planning planning = planningRepository.findById(dto.getPlanningId())
                .orElseThrow(() -> new ApplicationException(
                        RendezVousErreur.PLANNING_INTROUVABLE,
                        "Le planning demandé n'existe pas."
                ));

        creneau.setDate(dto.getDate());
        creneau.setHeureDebut(dto.getHeureDebut());
        creneau.setHeureFin(dto.getHeureFin());
        creneau.setDisponible(dto.isDisponible());
        creneau.setPlanning(planning);

        Creneau creneauModified = creneauRepository.save(creneau);

        return convertirCreneauEnDto(creneauModified);

    }

    // Supprimer un créneau
    public void deleteCreneauById(int id) {

        Creneau creneau = creneauRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(
                        RendezVousErreur.CRENEAU_INTROUVABLE,
                        "Le créneau demandé n'existe pas."
                ));

        creneauRepository.delete(creneau);
    }
}