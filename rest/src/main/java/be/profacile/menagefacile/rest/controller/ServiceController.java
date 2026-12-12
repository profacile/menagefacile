package be.profacile.menagefacile.rest.controller;

import be.profacile.menagefacile.domain.service.ServiceService;
import be.profacile.menagefacile.rest.dto.request.CreationServiceRequest;
import be.profacile.menagefacile.rest.dto.response.ServiceResponse;
import be.profacile.menagefacile.rest.mapper.ServiceMapper;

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
@RequestMapping("/api/services")
public class ServiceController {
    private final ServiceService service;
    private final ServiceMapper mapper;

    public ServiceController(ServiceService service, ServiceMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping
    public List<ServiceResponse> rechercher() {
        return service.rechercher().stream().map(mapper::toResponse).toList();
    }

    @PostMapping
    public ResponseEntity<ServiceResponse> creer(
            @Valid @RequestBody CreationServiceRequest request, Principal principal) {
        var response =
                mapper.toResponse(service.creer(mapper.toEntity(request), principal.getName()));
        return ResponseEntity.created(URI.create("/api/services")).body(response);
    }
}
