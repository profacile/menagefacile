package be.profacile.menagefacile.rest.controller;

import be.profacile.menagefacile.domain.service.ClientService;
import be.profacile.menagefacile.rest.dto.response.ClientResponse;
import be.profacile.menagefacile.rest.mapper.ClientMapper;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequestMapping("/api/mon-profil")
public class ClientController {
    private final ClientService service;
    private final ClientMapper mapper;

    public ClientController(ClientService service, ClientMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping
    public ClientResponse consulter(Principal principal) {
        return mapper.toResponse(service.consulterMonProfil(principal.getName()));
    }
}
