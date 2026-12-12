package be.profacile.menagefacile.rest.controller;

import be.profacile.menagefacile.domain.service.IndisponibiliteService;
import be.profacile.menagefacile.rest.dto.request.CreationIndisponibiliteRequest;
import be.profacile.menagefacile.rest.dto.response.IndisponibiliteResponse;
import be.profacile.menagefacile.rest.mapper.IndisponibiliteMapper;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.security.Principal;

@RestController
@RequestMapping("/api/mes-indisponibilites")
public class IndisponibiliteController {
    private final IndisponibiliteService service;
    private final IndisponibiliteMapper mapper;

    public IndisponibiliteController(IndisponibiliteService service, IndisponibiliteMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity<IndisponibiliteResponse> declarer(
            @Valid @RequestBody CreationIndisponibiliteRequest request, Principal principal) {
        var response =
                mapper.toResponse(service.declarer(mapper.toEntity(request), principal.getName()));
        return ResponseEntity.created(URI.create("/api/mes-indisponibilites")).body(response);
    }
}
