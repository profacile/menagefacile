package be.profacile.menagefacile.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "zone_intervention")
/** Exercice : compléter selon docs/sprint-2.md et les diagrammes. */
public class ZoneIntervention {
    // TODO : annotations JPA, champs, relations et accesseurs.

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code_postal", nullable = false, length = 4)
    private String codePostal;

    @ManyToOne(optional = false)
    @JoinColumn(name = "aide_id", nullable = false)
    private AideDomicile aide;

    public ZoneIntervention() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCodePostal() {
        return codePostal;
    }

    public void setCodePostal(String codePostal) {
        this.codePostal = codePostal;
    }

    public AideDomicile getAide() {
        return aide;
    }

    public void setAide(AideDomicile aide) {
        this.aide = aide;
    }
}
