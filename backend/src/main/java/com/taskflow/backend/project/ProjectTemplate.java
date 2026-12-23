package com.taskflow.backend.project;

import java.util.List;

/** Les modèles de projet, avec leurs tâches déjà prêtes. */
public enum ProjectTemplate {

    EMPTY("Vide", List.of()),

    EXAM("Révision d'examen", List.of(
            "Lister les chapitres",
            "Faire une fiche par chapitre",
            "Refaire les exercices",
            "Faire un examen blanc",
            "Revoir mes erreurs")),

    SOFTWARE("Projet logiciel", List.of(
            "Écrire les besoins",
            "Dessiner la base de données",
            "Coder l'API",
            "Coder les écrans",
            "Écrire les tests",
            "Mettre en ligne")),

    MOVING("Déménagement", List.of(
            "Trouver un logement",
            "Faire les cartons",
            "Réserver le transport",
            "Changer d'adresse",
            "Faire l'état des lieux"));

    private final String label;
    private final List<String> tasks;

    ProjectTemplate(String label, List<String> tasks) {
        this.label = label;
        this.tasks = tasks;
    }

    public String getLabel() { return label; }
    public List<String> getTasks() { return tasks; }
}