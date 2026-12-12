package be.profacile.menagefacile.rest.controller;

import be.profacile.menagefacile.domain.service.AdresseService;
import be.profacile.menagefacile.rest.dto.request.EditionAdresseRequest;
import be.profacile.menagefacile.rest.dto.response.AdresseResponse;
import be.profacile.menagefacile.rest.mapper.AdresseMapper;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/adresses")
public class AdresseController {
    private final AdresseService service;
    private final AdresseMapper mapper;

    public AdresseController(AdresseService service, AdresseMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping
    public List<AdresseResponse> rechercher(Principal principal) {
        return service.rechercherMesAdresses(principal.getName()).stream()
                .map(mapper::toResponse)
                .toList();
    }

    @PostMapping
    public ResponseEntity<AdresseResponse> creer(
            @Valid @RequestBody EditionAdresseRequest request, Principal principal) {
        var response =
                mapper.toResponse(service.creer(mapper.toEntity(request), principal.getName()));
        return ResponseEntity.created(URI.create("/api/adresses")).body(response);
    }

    @PatchMapping("/{id}")
    public AdresseResponse modifier(
            @PathVariable @Positive Long id,
            @Valid @RequestBody EditionAdresseRequest request,
            Principal principal) {
        return mapper.toResponse(
                service.modifier(
                        id,
                        mapper.toModifications(request),
                        request.surfaceM2(),
                        request.nbPieces(),
                        request.animaux(),
                        principal.getName()));
    }
}
