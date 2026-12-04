package be.profacile.menagefacile.domain.model;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** Passage effectivement planifié pour une réservation (voir docs/sprint-2.md). */
@Entity
@Table(name = "prestation")
/** Exercice : compléter selon docs/sprint-2.md et les diagrammes. */
public class Prestation {
    // TODO : annotations JPA, champs, relations et accesseurs.

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "date", nullable = false)
    private LocalDate date;

    @Column(name = "heure_debut_prevue", nullable = false)
    private LocalTime heureDebutPrevue;

    @Column(name = "duree_heures", nullable = false)
    private int dureeHeures;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false, length = 20)
    private StatutPrestation statut;

    @Column(name = "heure_debut_reelle", nullable = true)
    private LocalDateTime heureDebutReelle;

    @Column(name = "heure_fin_reelle", nullable = true)
    private LocalDateTime heureFinReelle;

    @Column(name = "annulation_tardive", nullable = false)
    private boolean annulationTardive;

    @Column(name = "note_evaluation", nullable = true)
    private Integer noteEvaluation;

    @Column(name = "commentaire_evaluation", nullable = true, columnDefinition = "TEXT")
    private String commentaireEvaluation;

    @Enumerated(EnumType.STRING)
    @Column(name = "signalement", nullable = true, length = 30)
    private TypeSignalement signalement;

    /** Tarif V2 facultatif, sans calcul de facture ni paiement. */
    @Column(name = "tarif", nullable = true, precision = 10, scale = 2)
    private BigDecimal tarif;

    @ManyToOne(optional = false)
    @JoinColumn(name = "reservation_id", nullable = false)
    private Reservation reservation;

    /** Facultative : une prestation demandée peut être affectée plus tard. */
    @ManyToOne(optional = true)
    @JoinColumn(name = "aide_id", nullable = true)
    private AideDomicile aide;

    public Prestation() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public LocalTime getHeureDebutPrevue() {
        return heureDebutPrevue;
    }

    public void setHeureDebutPrevue(LocalTime heureDebutPrevue) {
        this.heureDebutPrevue = heureDebutPrevue;
    }

    public int getDureeHeures() {
        return dureeHeures;
    }

    public void setDureeHeures(int dureeHeures) {
        this.dureeHeures = dureeHeures;
    }

    public StatutPrestation getStatut() {
        return statut;
    }

    public void setStatut(StatutPrestation statut) {
        this.statut = statut;
    }

    public LocalDateTime getHeureDebutReelle() {
        return heureDebutReelle;
    }

    public void setHeureDebutReelle(LocalDateTime heureDebutReelle) {
        this.heureDebutReelle = heureDebutReelle;
    }

    public LocalDateTime getHeureFinReelle() {
        return heureFinReelle;
    }

    public void setHeureFinReelle(LocalDateTime heureFinReelle) {
        this.heureFinReelle = heureFinReelle;
    }

    public boolean getAnnulationTardive() {
        return annulationTardive;
    }

    public void setAnnulationTardive(boolean annulationTardive) {
        this.annulationTardive = annulationTardive;
    }

    public Integer getNoteEvaluation() {
        return noteEvaluation;
    }

    public void setNoteEvaluation(Integer noteEvaluation) {
        this.noteEvaluation = noteEvaluation;
    }

    public String getCommentaireEvaluation() {
        return commentaireEvaluation;
    }

    public void setCommentaireEvaluation(String commentaireEvaluation) {
        this.commentaireEvaluation = commentaireEvaluation;
    }

    public TypeSignalement getSignalement() {
        return signalement;
    }

    public void setSignalement(TypeSignalement signalement) {
        this.signalement = signalement;
    }

    public BigDecimal getTarif() {
        return tarif;
    }

    public void setTarif(BigDecimal tarif) {
        this.tarif = tarif;
    }

    public Reservation getReservation() {
        return reservation;
    }

    public void setReservation(Reservation reservation) {
        this.reservation = reservation;
    }

    public AideDomicile getAide() {
        return aide;
    }

    public void setAide(AideDomicile aide) {
        this.aide = aide;
    }
}
