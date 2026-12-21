package com.taskflow.backend.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProfileRequest(
        @NotBlank(message = "Le prénom est obligatoire")
        @Size(max = 60, message = "Le prénom fait 60 caractères maximum")
        String firstName,

        @NotBlank(message = "Le nom est obligatoire")
        @Size(max = 60, message = "Le nom fait 60 caractères maximum")
        String lastName,

        @NotNull(message = "Choisis ce que tu fais dans la vie")
        Job job,

        @NotNull(message = "Choisis pour quoi tu utilises TaskFlow")
        MainUse mainUse
) { }