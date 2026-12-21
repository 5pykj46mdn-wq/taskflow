package com.taskflow.backend.user;

import com.taskflow.backend.auth.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/me")
public class UserController {

    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    // Lire mon profil
    @GetMapping
    public ProfileResponse me(@AuthenticationPrincipal Jwt jwt) {
        return service.me(CurrentUser.id(jwt));
    }

    // Modifier mon profil
    @PutMapping
    public ProfileResponse updateMe(@AuthenticationPrincipal Jwt jwt,
                                    @Valid @RequestBody ProfileRequest request) {
        return service.updateMe(CurrentUser.id(jwt), request);
    }
}