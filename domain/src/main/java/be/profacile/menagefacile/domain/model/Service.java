package be.profacile.menagefacile.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;


/** Exercice : compléter selon docs/sprint-2.md et les diagrammes. */
@Entity
@Table(name = "service")
public class Service {
    // TODO : annotations JPA, champs, relations et accesseurs.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "libelle", nullable = false, unique = true, length = 100)
    private String libelle;

    @Column(name = "tarif_indicatif", nullable = false, precision = 10, scale = 2)
    private BigDecimal tarifIndicatif;

    @Column(name = "duree_min_heures", nullable = false)
    private int dureeMinHeures;

    public Service() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public BigDecimal getTarifIndicatif() {
        return tarifIndicatif;
    }

    public void setTarifIndicatif(BigDecimal tarifIndicatif) {
        this.tarifIndicatif = tarifIndicatif;
    }

    public int getDureeMinHeures() {
        return dureeMinHeures;
    }

    public void setDureeMinHeures(int dureeMinHeures) {
        this.dureeMinHeures = dureeMinHeures;
    }
}
