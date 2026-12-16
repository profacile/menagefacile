package be.smc.services.eva_services.domain.models;

import be.smc.services.eva_services.domain.enums.ServiceType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.locationtech.jts.geom.Point;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


/************* PRESTATAIRE *************/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "providers")
public class EvaProvider {

    @Id
    @Column(name = "user_id")
    private Long userId;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "user_id")
    private EvaUser evaUser;

    @Column(columnDefinition = "TEXT")
    private String bio;

    @Column(name = "avg_rating")
    private Float avgRating = 0.0f;

    @Column(columnDefinition = "Geometry(Point, 4326)")
    private Point location;

    @Column(name = "is_verified")
    private boolean verified = false;

    @Column(name = "verification_date")
    private LocalDateTime verificationDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ServiceType serviceType;


    @OneToMany(mappedBy = "provider", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProviderSkill> skills = new ArrayList<>();

    @OneToMany(mappedBy = "provider", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<GeneralAvailability> generalAvailabilities = new ArrayList<>();

    @OneToMany(mappedBy = "provider", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SpecificAvailability> specificAvailabilities = new ArrayList<>();

    @OneToMany(mappedBy = "provider", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RequestProposal> proposals = new ArrayList<>();

    @OneToMany(mappedBy = "provider", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Review> reviews = new ArrayList<>();

    @OneToMany(mappedBy = "selectedProvider")
    private List<ServiceRequest> assignedRequests = new ArrayList<>();
}