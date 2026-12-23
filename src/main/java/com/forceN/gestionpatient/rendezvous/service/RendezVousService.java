package com.forceN.gestionpatient.rendezvous.service;

import com.forceN.gestionpatient.rendezvous.dto.RendezVousDto;
import com.forceN.gestionpatient.rendezvous.entities.RendezVous;
import com.forceN.gestionpatient.rendezvous.entities.Creneau;
import com.forceN.gestionpatient.rendezvous.enums.StatutRendezVous;
import com.forceN.gestionpatient.rendezvous.repository.RendezVousRepository;
import com.forceN.gestionpatient.rendezvous.repository.CreneauRepository;
import com.forceN.gestionpatient.utilisateur.entities.Patient;
import com.forceN.gestionpatient.utilisateur.entities.Medecin;
import com.forceN.gestionpatient.utilisateur.entities.Secretaire;
import com.forceN.gestionpatient.utilisateur.entities.Utilisateur;
import com.forceN.gestionpatient.utilisateur.repository.MedecinRepository;
import com.forceN.gestionpatient.utilisateur.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class RendezVousService {

    private final RendezVousRepository rendezVousRepository;
    private final MedecinRepository medecinRepository;
    private final CreneauRepository creneauRepository;
    private final UtilisateurRepository utilisateurRepository;

    // Créer un rendez-vous
    public RendezVousDto creer(RendezVousDto dto) {

        // Rechercher le patient
        Utilisateur utilisateurPatient = utilisateurRepository.findById(dto.getPatientId())
                .orElseThrow(() -> new RuntimeException("Patient introuvable"));

        if (!(utilisateurPatient instanceof Patient patient)) {
            throw new RuntimeException("L'utilisateur sélectionné n'est pas un patient");
        }

        // Rechercher le médecin
        Medecin medecin = medecinRepository.findById(dto.getMedecinId())
                .orElseThrow(() -> new RuntimeException("Médecin introuvable"));

        // Rechercher le créneau
        Creneau creneau = creneauRepository.findById(dto.getCreneauId())
                .orElseThrow(() -> new RuntimeException("Créneau introuvable"));

        if (!creneau.isDisponible()) {
            throw new RuntimeException("Ce créneau n'est plus disponible");
        }

        // Vérifier que le créneau appartient au médecin sélectionné
        if (!creneau.getPlanning().getMedecin().getId().equals(medecin.getId())) {
            throw new RuntimeException(
                    "Ce créneau n'appartient pas au médecin sélectionné"
            );
        }

        RendezVous rendezVous = new RendezVous();

        rendezVous.setPatient(patient);
        rendezVous.setMedecin(medecin);
        rendezVous.setCreneau(creneau);
        rendezVous.setMotif(dto.getMotif());
        rendezVous.setStatut(StatutRendezVous.EN_ATTENTE);

        // Associer la secrétaire si elle est renseignée
        if (dto.getSecretaireId() != null) {

            Utilisateur utilisateurSecretaire = utilisateurRepository
                    .findById(dto.getSecretaireId())
                    .orElseThrow(() ->
                            new RuntimeException("Secrétaire introuvable"));

            if (!(utilisateurSecretaire instanceof Secretaire secretaire)) {
                throw new RuntimeException(
                        "L'utilisateur sélectionné n'est pas une secrétaire"
                );
            }

            rendezVous.setSecretaire(secretaire);
        }

        // Réserver le créneau
        creneau.setDisponible(false);

        return convertirEnDto(rendezVousRepository.save(rendezVous));
    }

    // Rechercher un rendez-vous par son identifiant
    @Transactional(readOnly = true)
    public RendezVousDto rechercherParId(Integer id) {

        RendezVous rendezVous = trouverRendezVous(id);

        return convertirEnDto(rendezVous);
    }

    // Lister tous les rendez-vous
    @Transactional(readOnly = true)
    public List<RendezVousDto> lister() {

        return rendezVousRepository.findAll()
                .stream()
                .map(this::convertirEnDto)
                .toList();
    }

    // Confirmer un rendez-vous
    public RendezVousDto confirmer(Integer id) {

        RendezVous rendezVous = trouverRendezVous(id);

        if (rendezVous.getStatut() != StatutRendezVous.EN_ATTENTE) {
            throw new RuntimeException(
                    "Seul un rendez-vous en attente peut être confirmé"
            );
        }

        rendezVous.setStatut(StatutRendezVous.CONFIRME);

        return convertirEnDto(rendezVousRepository.save(rendezVous));
    }

    // Rejeter un rendez-vous
    public RendezVousDto rejeter(Integer id) {

        RendezVous rendezVous = trouverRendezVous(id);

        rendezVous.setStatut(StatutRendezVous.REJETE);

        libererCreneau(rendezVous);

        return convertirEnDto(rendezVousRepository.save(rendezVous));
    }

    // Annuler un rendez-vous
    public RendezVousDto annuler(Integer id) {

        RendezVous rendezVous = trouverRendezVous(id);

        rendezVous.setStatut(StatutRendezVous.ANNULE);

        libererCreneau(rendezVous);

        return convertirEnDto(rendezVousRepository.save(rendezVous));
    }

    // Supprimer un rendez-vous
    public void supprimer(Integer id) {

        RendezVous rendezVous = trouverRendezVous(id);

        libererCreneau(rendezVous);

        rendezVousRepository.delete(rendezVous);
    }

    // Rechercher une entité RendezVous
    private RendezVous trouverRendezVous(Integer id) {

        return rendezVousRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Rendez-vous introuvable"));
    }

    // Libérer le créneau
    private void libererCreneau(RendezVous rendezVous) {

        Creneau creneau = rendezVous.getCreneau();

        if (creneau != null) {

            creneau.setDisponible(true);

            rendezVous.setCreneau(null);
        }
    }

    // Conversion Entité vers DTO
    private RendezVousDto convertirEnDto(RendezVous rendezVous) {

        RendezVousDto dto = new RendezVousDto();

        dto.setMotif(rendezVous.getMotif());
        dto.setStatut(rendezVous.getStatut());

        if (rendezVous.getPatient() != null) {
            dto.setPatientId(rendezVous.getPatient().getId());
        }

        if (rendezVous.getMedecin() != null) {
            dto.setMedecinId(rendezVous.getMedecin().getId());
        }

        if (rendezVous.getSecretaire() != null) {
            dto.setSecretaireId(rendezVous.getSecretaire().getId());
        }

        if (rendezVous.getCreneau() != null) {
            dto.setCreneauId(rendezVous.getCreneau().getId());
        }

        return dto;
    }
}