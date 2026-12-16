package be.smc.services.eva_services.domain.models;

import be.smc.services.eva_services.domain.enums.SkilLevel;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/************* COMPÉTENCE D'UN PRESTATAIRE *************/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "provider_skills")
public class ProviderSkill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "provider_id", nullable = false)
    private EvaProvider provider;

    @Column(name = "skill_name", nullable = false)
    private String skillName;

    @Column(name = "experience_years")
    private Integer experienceYears;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SkilLevel skillLevel;

    @Column(name = "has_certification")
    private boolean hasCertification;

    @Column(name = "certification_details")
    private String certificationDetails;
}