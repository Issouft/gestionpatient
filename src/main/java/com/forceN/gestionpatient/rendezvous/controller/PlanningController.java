package com.forceN.gestionpatient.rendezvous.controller;

import com.forceN.gestionpatient.rendezvous.dto.PlanningDto;
import com.forceN.gestionpatient.rendezvous.service.PlanningService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/plannings")
public class PlanningController {

    private final PlanningService planningService;

    @GetMapping
    public List<PlanningDto> getPlannings() {
        return planningService.getAllPlanning();
    }

    @GetMapping("/{id}")
    public PlanningDto getPlanning(@PathVariable("id") Integer id) {
        return planningService.getPlanningById(id);
    }

    @PostMapping
    public PlanningDto createPlanning(@RequestBody PlanningDto dto) {
        return planningService.savePlanning(dto);
    }

    @PutMapping("/{id}")
    public PlanningDto updatePlanning(
            @PathVariable("id") Integer id,
            @RequestBody PlanningDto dto) {
        return planningService.updatePlanning(id, dto);
    }

    @DeleteMapping("/{id}")
    public void deletePlanning(@PathVariable("id") Integer id) {
        planningService.deletePlanning(id);
    }
}