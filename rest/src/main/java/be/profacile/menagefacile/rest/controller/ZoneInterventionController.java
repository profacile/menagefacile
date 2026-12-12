package be.profacile.menagefacile.rest.controller;

import be.profacile.menagefacile.domain.service.ZoneInterventionService;
import be.profacile.menagefacile.rest.dto.request.AjoutZoneRequest;
import be.profacile.menagefacile.rest.dto.response.ZoneInterventionResponse;
import be.profacile.menagefacile.rest.mapper.ZoneInterventionMapper;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/mes-zones")
public class ZoneInterventionController {
    private final ZoneInterventionService service;
    private final ZoneInterventionMapper mapper;

    public ZoneInterventionController(
            ZoneInterventionService service, ZoneInterventionMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping
    public List<ZoneInterventionResponse> rechercher(Principal principal) {
        return service.rechercherMesZones(principal.getName()).stream()
                .map(mapper::toResponse)
                .toList();
    }

    @PostMapping
    public ResponseEntity<ZoneInterventionResponse> ajouter(
            @Valid @RequestBody AjoutZoneRequest request, Principal principal) {
        var response =
                mapper.toResponse(service.ajouterMaZone(request.codePostal(), principal.getName()));
        return ResponseEntity.created(URI.create("/api/mes-zones")).body(response);
    }
}
