package com.forceN.gestionpatient.rendezvous.controller;

import com.forceN.gestionpatient.rendezvous.dto.RendezVousDto;
import com.forceN.gestionpatient.rendezvous.service.RendezVousService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rendez-vous")
@RequiredArgsConstructor
public class RendezVousController {

    private final RendezVousService rendezVousService;

    // Créer un rendez-vous
    @PostMapping
    public ResponseEntity<RendezVousDto> creer(
            @RequestBody RendezVousDto dto) {

        RendezVousDto rendezVousCree = rendezVousService.creer(dto);

        return ResponseEntity.status(HttpStatus.CREATED).body(rendezVousCree);
    }

    // Rechercher un rendez-vous par son identifiant
    @GetMapping("/{id}")
    public ResponseEntity<RendezVousDto> rechercherParId(
            @PathVariable Integer id) {

        return ResponseEntity.ok(
                rendezVousService.rechercherParId(id)
        );
    }

    // Lister tous les rendez-vous
    @GetMapping
    public ResponseEntity<List<RendezVousDto>> lister() {

        return ResponseEntity.ok(
                rendezVousService.lister()
        );
    }

    // Confirmer un rendez-vous
    @PatchMapping("/{id}/confirmer")
    public ResponseEntity<RendezVousDto> confirmer(
            @PathVariable Integer id) {

        return ResponseEntity.ok(
                rendezVousService.confirmer(id)
        );
    }

    // Rejeter un rendez-vous
    @PatchMapping("/{id}/rejeter")
    public ResponseEntity<RendezVousDto> rejeter(
            @PathVariable Integer id) {

        return ResponseEntity.ok(
                rendezVousService.rejeter(id)
        );
    }

    // Annuler un rendez-vous
    @PatchMapping("/{id}/annuler")
    public ResponseEntity<RendezVousDto> annuler(
            @PathVariable Integer id) {

        return ResponseEntity.ok(
                rendezVousService.annuler(id)
        );
    }

    // Supprimer un rendez-vous
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(
            @PathVariable Integer id) {

        rendezVousService.supprimer(id);

        return ResponseEntity.noContent().build();
    }
}