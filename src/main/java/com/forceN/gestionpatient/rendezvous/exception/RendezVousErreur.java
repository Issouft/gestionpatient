package com.forceN.gestionpatient.rendezvous.exception;

import com.forceN.gestionpatient.commun.exception.CodeErreur;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum RendezVousErreur implements CodeErreur {

    CRENEAU_INTROUVABLE(HttpStatus.NOT_FOUND, "Créneau introuvable"),

    PLANNING_INTROUVABLE(HttpStatus.NOT_FOUND, "Planning introuvable"),

    RENDEZ_VOUS_INTROUVABLE(HttpStatus.NOT_FOUND, "Rendez-vous introuvable"),

    CRENEAU_DEJA_RESERVE(HttpStatus.CONFLICT, "Ce créneau est déjà réservé"),
    MEDECIN_INTROUVABLE(HttpStatus.NOT_FOUND,"Médecin introuvable");


    private final HttpStatus statut;
    private final String titre;
}