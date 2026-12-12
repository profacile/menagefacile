package be.profacile.menagefacile.rest.controller;

import be.profacile.menagefacile.domain.service.AuthentificationService;
import be.profacile.menagefacile.rest.dto.request.ConnexionRequest;
import be.profacile.menagefacile.rest.dto.response.ConnexionResponse;
import be.profacile.menagefacile.rest.mapper.AuthentificationMapper;

import jakarta.validation.Valid;

import org.springframework.context.annotation.Profile;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Profile("local")
@RequestMapping("/api/auth")
public class AuthentificationController {
    private final AuthentificationService service;
    private final AuthentificationMapper mapper;

    public AuthentificationController(
            AuthentificationService service, AuthentificationMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @PostMapping("/login")
    public ResponseEntity<ConnexionResponse> connecter(
            @Valid @RequestBody ConnexionRequest request) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(mapper.toResponse(service.connecter(request.email(), request.motDePasse())));
    }
}
