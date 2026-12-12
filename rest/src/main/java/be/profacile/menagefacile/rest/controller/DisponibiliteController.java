package be.profacile.menagefacile.rest.controller;

import be.profacile.menagefacile.domain.service.DisponibiliteService;
import be.profacile.menagefacile.rest.dto.request.RemplacementDisponibilitesRequest;
import be.profacile.menagefacile.rest.dto.response.DisponibiliteResponse;
import be.profacile.menagefacile.rest.mapper.DisponibiliteMapper;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/mes-disponibilites")
public class DisponibiliteController {
    private final DisponibiliteService service;
    private final DisponibiliteMapper mapper;

    public DisponibiliteController(DisponibiliteService service, DisponibiliteMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @PutMapping
    public List<DisponibiliteResponse> remplacer(
            @Valid @RequestBody RemplacementDisponibilitesRequest request, Principal principal) {
        return service
                .remplacerMesPlages(mapper.toEntities(request.plages()), principal.getName())
                .stream()
                .map(mapper::toResponse)
                .toList();
    }
}
