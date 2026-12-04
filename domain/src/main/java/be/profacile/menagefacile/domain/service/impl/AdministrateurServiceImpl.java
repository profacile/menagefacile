package be.profacile.menagefacile.domain.service.impl;

import be.profacile.menagefacile.domain.model.AideDomicile;
import be.profacile.menagefacile.domain.model.Service;
import be.profacile.menagefacile.domain.service.AdministrateurService;
import be.profacile.menagefacile.domain.repository.AdministrateurRepository;
import be.profacile.menagefacile.domain.repository.AideDomicileRepository;
import org.springframework.transaction.annotation.Transactional;

/** Exercice : remplacer les TODO par le comportement des scénarios UML. */
@org.springframework.stereotype.Service
@Transactional(readOnly = true)
public class AdministrateurServiceImpl implements AdministrateurService {
    private final AdministrateurRepository administrateurs;
    private final AideDomicileRepository aides;

    public AdministrateurServiceImpl(AdministrateurRepository administrateurs, AideDomicileRepository aides) {
        this.administrateurs = administrateurs;
        this.aides = aides;
    }

    // Contrat de référence : AdministrateurServiceExerciceTest (-Pexercices-services).
    // UML : États compte EN_ATTENTE → VALIDEE / décision ADMIN.
    @Override
    @Transactional
    public AideDomicile validerAide(Long aideId, String emailAuthentifie) {
        // TODO 1. Relire le scénario nominal, ses alternatives et la garde du diagramme d’états ; écrire les tests succès/refus de ce parcours.
        // TODO 2. Résoudre administrateur depuis emailAuthentifie ; charger aide.
        // TODO 3. Exiger EN_ATTENTE ; contrôler manuellement les prérequis du compte selon l’analyse, sans validation automatique de documents.
        // TODO 4. Passer à VALIDEE et sauvegarder ; refus/suspension et reprise doivent avoir des transitions explicites avant extension.
        throw new UnsupportedOperationException("AdministrateurService.validerAide à implémenter");
    }
}
