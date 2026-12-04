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

@Entity
@Table(name = "adresse")
/** Exercice : compléter selon docs/sprint-2.md et les diagrammes. */
public class Adresse {
    // TODO : annotations JPA, champs, relations et accesseurs.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "rue", nullable = false, length = 150)
    private String rue;

    @Column(name = "code_postal", nullable = false, length = 4)
    private String codePostal;

    @Column(name = "ville", nullable = false, length = 80)
    private String ville;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_logement", nullable = false, length = 20)
    private TypeLogement typeLogement;

    @Column(name = "surface_m2", nullable = false)
    private int surfaceM2;

    @Column(name = "nb_pieces", nullable = false)
    private int nbPieces;

    @Column(name = "animaux", nullable = false)
    private boolean animaux;

    @Column(name = "consignes_acces_chiffrees", columnDefinition = "TEXT")
    private String consignesAcces;

    @ManyToOne(optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    public Adresse() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRue() {
        return rue;
    }

    public void setRue(String rue) {
        this.rue = rue;
    }

    public String getCodePostal() {
        return codePostal;
    }

    public void setCodePostal(String codePostal) {
        this.codePostal = codePostal;
    }

    public String getVille() {
        return ville;
    }

    public void setVille(String ville) {
        this.ville = ville;
    }

    public TypeLogement getTypeLogement() {
        return typeLogement;
    }

    public void setTypeLogement(TypeLogement typeLogement) {
        this.typeLogement = typeLogement;
    }

    public int getSurfaceM2() {
        return surfaceM2;
    }

    public void setSurfaceM2(int surfaceM2) {
        this.surfaceM2 = surfaceM2;
    }

    public int getNbPieces() {
        return nbPieces;
    }

    public void setNbPieces(int nbPieces) {
        this.nbPieces = nbPieces;
    }

    public boolean getAnimaux() {
        return animaux;
    }

    public void setAnimaux(boolean animaux) {
        this.animaux = animaux;
    }

    public String getConsignesAcces() {
        return consignesAcces;
    }

    public void setConsignesAcces(String consignesAcces) {
        this.consignesAcces = consignesAcces;
    }

    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
        this.client = client;
    }
}
