package com.taskflow.backend.task;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record TaskUpdateRequest(
        @NotBlank(message = "Le titre est obligatoire")
        @Size(max = 150, message = "Le titre fait 150 caractères maximum")
        String title,

        @Size(max = 2000, message = "La description fait 2000 caractères maximum")
        String description,

        // 1 = basse, 2 = moyenne, 3 = haute
        @Min(value = 1, message = "La priorité va de 1 à 3")
        @Max(value = 3, message = "La priorité va de 1 à 3")
        int priority,

        // Facultatif : une tâche peut ne pas avoir de date limite
        LocalDate dueDate
) { }