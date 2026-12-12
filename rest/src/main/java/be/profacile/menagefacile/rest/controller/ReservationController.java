package be.profacile.menagefacile.rest.controller;

import be.profacile.menagefacile.domain.service.ReservationService;
import be.profacile.menagefacile.rest.dto.request.CreationReservationRequest;
import be.profacile.menagefacile.rest.dto.response.ReservationResponse;
import be.profacile.menagefacile.rest.mapper.ReservationMapper;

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
@RequestMapping("/api/reservations")
public class ReservationController {
    private final ReservationService service;
    private final ReservationMapper mapper;

    public ReservationController(ReservationService service, ReservationMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping
    public List<ReservationResponse> rechercher(Principal principal) {
        return service.rechercherMesReservations(principal.getName()).stream()
                .map(mapper::toResponse)
                .toList();
    }

    @PostMapping
    public ResponseEntity<ReservationResponse> creer(
            @Valid @RequestBody CreationReservationRequest request, Principal principal) {
        var response =
                mapper.toResponse(
                        service.creer(
                                mapper.toEntity(request),
                                request.serviceId(),
                                request.adresseId(),
                                principal.getName()));
        return ResponseEntity.created(URI.create("/api/reservations")).body(response);
    }
}
