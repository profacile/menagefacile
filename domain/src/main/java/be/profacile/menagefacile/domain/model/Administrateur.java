package be.profacile.menagefacile.domain.model;

import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;

@Entity
@Table(name = "administrateur")
@PrimaryKeyJoinColumn(name = "utilisateur_id")

/** Exercice : compléter selon docs/sprint-2.md et les diagrammes. */
public class Administrateur extends Utilisateur{
    // TODO : annotations JPA, champs, relations et accesseurs.
    public Administrateur() {
    }
}
