package com.taskflow.backend.user;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserService {

    private final UserRepository repository;

    public UserService(UserRepository repository) {
        this.repository = repository;
    }

    public ProfileResponse me(Long userId) {
        return ProfileResponse.from(find(userId));
    }

    public ProfileResponse updateMe(Long userId, ProfileRequest request) {
        User user = find(userId);
        user.updateProfile(request.firstName().trim(), request.lastName().trim(),
                request.job(), request.mainUse());
        return ProfileResponse.from(repository.save(user));
    }

    private User find(Long userId) {
        return repository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Utilisateur introuvable"));
    }
}