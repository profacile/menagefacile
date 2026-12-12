package be.profacile.menagefacile.rest.controller;

import be.profacile.menagefacile.domain.service.PrestationService;
import be.profacile.menagefacile.rest.dto.response.ConsignesResponse;
import be.profacile.menagefacile.rest.mapper.ConsignesMapper;

import jakarta.validation.constraints.Positive;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequestMapping("/api/prestations")
public class ConsignesController {
    private final PrestationService service;
    private final ConsignesMapper mapper;

    public ConsignesController(PrestationService service, ConsignesMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping("/{id}/consignes")
    public ResponseEntity<ConsignesResponse> consulter(
            @PathVariable @Positive Long id, Principal principal) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(mapper.toResponse(service.consulterConsignesAcces(id, principal.getName())));
    }
}
