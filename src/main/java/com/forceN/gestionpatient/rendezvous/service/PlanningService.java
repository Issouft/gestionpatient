package com.forceN.gestionpatient.rendezvous.service;

import com.forceN.gestionpatient.commun.exception.ApplicationException;
import com.forceN.gestionpatient.rendezvous.dto.PlanningDto;
import com.forceN.gestionpatient.rendezvous.entities.Planning;
import com.forceN.gestionpatient.rendezvous.exception.RendezVousErreur;
import com.forceN.gestionpatient.rendezvous.repository.PlanningRepository;
import com.forceN.gestionpatient.utilisateur.entities.Medecin;
import com.forceN.gestionpatient.utilisateur.repository.MedecinRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class PlanningService {

    private final PlanningRepository planningRepository;
    private final MedecinRepository medecinRepository;
    private final CreneauService creneauService;


    // 1. Conversion de Planning en PlanningDto
    private PlanningDto convertirPlanningEnDTO(Planning planning) {

        PlanningDto planningDto = new PlanningDto();

        planningDto.setMedecinId(planning.getMedecin().getId());

        planningDto.setCreneaux(
                planning.getCreneaux()
                        .stream()
                        .map(creneauService::convertirCreneauEnDto)
                        .toList()
        );

        return planningDto;
    }


    // 2. Rechercher un planning par son ID
    public PlanningDto getPlanningById(Integer id) {

        Planning planning = planningRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(
                        RendezVousErreur.PLANNING_INTROUVABLE,
                        "Planning introuvable"
                ));

        return convertirPlanningEnDTO(planning);
    }


    // 3. Récupérer tous les plannings
    public List<PlanningDto> getAllPlanning() {

        return planningRepository.findAll()
                .stream()
                .map(this::convertirPlanningEnDTO)
                .toList();
    }


    // 4. Créer un planning
    public PlanningDto savePlanning(PlanningDto dto) {

        Medecin medecin = medecinRepository.findById(dto.getMedecinId())
                .orElseThrow(() -> new ApplicationException(
                        RendezVousErreur.MEDECIN_INTROUVABLE,
                        "Médecin introuvable"
                ));

        Planning planning = new Planning();

        planning.setMedecin(medecin);

        Planning planningEnregistre = planningRepository.save(planning);

        return convertirPlanningEnDTO(planningEnregistre);
    }


    // 5. Modifier un planning
    public PlanningDto updatePlanning(Integer id, PlanningDto dto) {

        Planning planning = planningRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(
                        RendezVousErreur.PLANNING_INTROUVABLE,
                        "Planning introuvable"
                ));

        Medecin medecin = medecinRepository.findById(dto.getMedecinId())
                .orElseThrow(() -> new ApplicationException(
                        RendezVousErreur.MEDECIN_INTROUVABLE,
                        "Médecin introuvable"
                ));

        planning.setMedecin(medecin);

        Planning planningModifie = planningRepository.save(planning);

        return convertirPlanningEnDTO(planningModifie);
    }


    // 6. Supprimer un planning
    public void deletePlanning(Integer id) {

        Planning planning = planningRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(
                        RendezVousErreur.PLANNING_INTROUVABLE,
                        "Planning introuvable"
                ));

        planningRepository.delete(planning);
    }

}