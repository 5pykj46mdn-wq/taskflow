package com.taskflow.backend.auth;

import com.taskflow.backend.user.Job;
import com.taskflow.backend.user.MainUse;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Le prénom est obligatoire")
        @Size(max = 60, message = "Le prénom fait 60 caractères maximum")
        String firstName,

        @NotBlank(message = "Le nom est obligatoire")
        @Size(max = 60, message = "Le nom fait 60 caractères maximum")
        String lastName,

        @NotBlank(message = "L'e-mail est obligatoire")
        @Email(message = "L'e-mail n'est pas valide")
        String email,

        @NotBlank(message = "Le mot de passe est obligatoire")
        @Size(min = 8, message = "Le mot de passe fait au moins 8 caractères")
        String password,

        @NotBlank(message = "Confirme le mot de passe")
        String confirmPassword,

        @NotNull(message = "Choisis ce que tu fais dans la vie")
        Job job,

        @NotNull(message = "Choisis pour quoi tu vas utiliser TaskFlow")
        MainUse mainUse
) { }