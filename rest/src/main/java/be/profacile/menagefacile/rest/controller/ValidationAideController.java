package be.profacile.menagefacile.rest.controller;

import be.profacile.menagefacile.domain.service.AdministrateurService;
import be.profacile.menagefacile.rest.dto.response.AideDomicileResponse;
import be.profacile.menagefacile.rest.mapper.AideDomicileMapper;

import jakarta.validation.constraints.Positive;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequestMapping("/api/aides")
public class ValidationAideController {
    private final AdministrateurService service;
    private final AideDomicileMapper mapper;

    public ValidationAideController(AdministrateurService service, AideDomicileMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @PostMapping("/{id}/validation")
    public AideDomicileResponse valider(@PathVariable @Positive Long id, Principal principal) {
        return mapper.toResponse(service.validerAide(id, principal.getName()));
    }
}
