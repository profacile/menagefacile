# MénageFacile

Ancien nom : Eva Services. Projet de plateforme pour les services d’aide ménagère, de nettoyage et de repassage à domicile.

Objectif : permettre aux clients de demander une prestation, aux prestataires de proposer leurs disponibilités et à la plateforme de suivre les demandes, propositions et avis.

Le socle existant est un backend générique de services. Son adaptation à ce périmètre reste à développer ; le renommage ne crée pas de nouvelles fonctionnalités. Les anciens types de prestations et identifiants Java/Maven eva-services sont conservés pour préserver les données et la compatibilité.

Code : code/. Dépôt Git et historique conservés. Aucun nouveau domaine ni régime de titres-services n’est déclaré ou présumé.

Le backend dans `code/` attend `JWT_SECRET` et accepte `MAIL_PASSWORD` pour la messagerie.
