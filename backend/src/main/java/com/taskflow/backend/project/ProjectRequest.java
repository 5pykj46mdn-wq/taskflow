package com.taskflow.backend.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProjectRequest(
        @NotBlank(message = "Le nom est obligatoire")
        @Size(max = 100, message = "Le nom fait 100 caractères maximum")
        String name,

        String description,

        // Facultatif : sans modèle, le projet est vide
        ProjectTemplate template
) { }