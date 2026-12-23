package com.forceN.gestionpatient.rendezvous.controller;


import com.forceN.gestionpatient.rendezvous.dto.CreneauDto;
import com.forceN.gestionpatient.rendezvous.service.CreneauService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/creneaux")
@RequiredArgsConstructor
public class CreneauController {

    private final CreneauService creneauService;

    //Récupère tous les créneaux disponibles
    @GetMapping
    public List<CreneauDto> getAllCreneau() {
        return creneauService.getAllCreneau();
    }

    @GetMapping("/{id}")
    public CreneauDto getCreneauById(@PathVariable("id") Integer creneauId) {
        return creneauService.getCreneauById(creneauId);
    }


    @PutMapping("/{id}")
    public CreneauDto updateCreneau(
            @PathVariable("id") Integer id,
            @RequestBody CreneauDto dto) {

        return creneauService.updateCreneauById(id, dto);
    }

    @DeleteMapping("/{id}")
    public void deleteCreneauById(@PathVariable("id") Integer creneauId) {
    creneauService.deleteCreneauById(creneauId);

    }

}
