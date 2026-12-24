package com.taskflow.backend.ai;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SuggestionRequest(
        @NotBlank(message = "Écris ton objectif")
        @Size(max = 300, message = "L'objectif fait 300 caractères maximum")
        String goal
) { }