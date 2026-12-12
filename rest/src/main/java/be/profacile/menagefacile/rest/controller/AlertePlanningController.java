package be.profacile.menagefacile.rest.controller;

import be.profacile.menagefacile.domain.service.AdministrateurService;
import be.profacile.menagefacile.rest.dto.response.AlertePlanningResponse;
import be.profacile.menagefacile.rest.mapper.AlertePlanningMapper;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/alertes-planning")
public class AlertePlanningController {
    private final AdministrateurService service;
    private final AlertePlanningMapper mapper;

    public AlertePlanningController(AdministrateurService service, AlertePlanningMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping
    public List<AlertePlanningResponse> rechercher(Principal principal) {
        return service.rechercherAlertes(principal.getName()).stream()
                .map(mapper::toResponse)
                .toList();
    }
}
