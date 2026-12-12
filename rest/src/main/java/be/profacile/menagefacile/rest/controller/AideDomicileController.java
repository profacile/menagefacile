package be.profacile.menagefacile.rest.controller;

import be.profacile.menagefacile.domain.service.AideDomicileService;
import be.profacile.menagefacile.rest.dto.response.AideDomicileResponse;
import be.profacile.menagefacile.rest.mapper.AideDomicileMapper;

import jakarta.validation.constraints.Positive;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/aides")
public class AideDomicileController {
    private final AideDomicileService service;
    private final AideDomicileMapper mapper;

    public AideDomicileController(AideDomicileService service, AideDomicileMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping
    public List<AideDomicileResponse> rechercher(
            @RequestParam @Positive Long serviceId, @RequestParam String codePostal) {
        return service.rechercher(serviceId, codePostal).stream().map(mapper::toResponse).toList();
    }
}
