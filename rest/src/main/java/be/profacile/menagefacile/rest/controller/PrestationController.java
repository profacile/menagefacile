package be.profacile.menagefacile.rest.controller;

import be.profacile.menagefacile.domain.service.PrestationService;
import be.profacile.menagefacile.rest.dto.request.AffectationPrestationRequest;
import be.profacile.menagefacile.rest.dto.request.EvaluationPrestationRequest;
import be.profacile.menagefacile.rest.dto.response.PrestationResponse;
import be.profacile.menagefacile.rest.mapper.PrestationMapper;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api")
public class PrestationController {
    private final PrestationService service;
    private final PrestationMapper mapper;

    public PrestationController(PrestationService service, PrestationMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping("/mes-prestations")
    public List<PrestationResponse> rechercher(Principal principal) {
        return service.rechercherMesPrestations(principal.getName()).stream()
                .map(mapper::toResponse)
                .toList();
    }

    @PostMapping("/prestations/{id}/affectation")
    public PrestationResponse affecter(
            @PathVariable @Positive Long id,
            @Valid @RequestBody AffectationPrestationRequest request,
            Principal principal) {
        return mapper.toResponse(service.affecter(id, request.aideId(), principal.getName()));
    }

    @PostMapping("/prestations/{id}/acceptation")
    public PrestationResponse accepter(@PathVariable @Positive Long id, Principal principal) {
        return mapper.toResponse(service.accepter(id, principal.getName()));
    }

    @PostMapping("/prestations/{id}/refus")
    public PrestationResponse refuser(@PathVariable @Positive Long id, Principal principal) {
        return mapper.toResponse(service.refuser(id, principal.getName()));
    }

    @PostMapping("/prestations/{id}/debut")
    public PrestationResponse debut(@PathVariable @Positive Long id, Principal principal) {
        return mapper.toResponse(service.pointerDebut(id, principal.getName()));
    }

    @PostMapping("/prestations/{id}/fin")
    public PrestationResponse fin(@PathVariable @Positive Long id, Principal principal) {
        return mapper.toResponse(service.pointerFin(id, principal.getName()));
    }

    @PostMapping("/prestations/{id}/annulation")
    public PrestationResponse annuler(@PathVariable @Positive Long id, Principal principal) {
        return mapper.toResponse(service.annuler(id, principal.getName()));
    }

    @PostMapping("/prestations/{id}/evaluation")
    public PrestationResponse evaluer(
            @PathVariable @Positive Long id,
            @Valid @RequestBody EvaluationPrestationRequest request,
            Principal principal) {
        return mapper.toResponse(
                service.evaluer(id, request.note(), request.commentaire(), principal.getName()));
    }
}
