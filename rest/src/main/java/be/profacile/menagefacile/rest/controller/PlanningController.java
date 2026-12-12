package be.profacile.menagefacile.rest.controller;

import be.profacile.menagefacile.domain.service.AideDomicileService;
import be.profacile.menagefacile.rest.dto.response.PrestationResponse;
import be.profacile.menagefacile.rest.mapper.PrestationMapper;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/mon-planning")
public class PlanningController {
    private final AideDomicileService service;
    private final PrestationMapper mapper;

    public PlanningController(AideDomicileService service, PrestationMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping
    public List<PrestationResponse> rechercher(
            @RequestParam LocalDate debut, @RequestParam LocalDate fin, Principal principal) {
        return service.consulterMonPlanning(debut, fin, principal.getName()).stream()
                .map(mapper::toResponse)
                .toList();
    }
}
