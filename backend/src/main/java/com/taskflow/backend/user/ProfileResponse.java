package com.taskflow.backend.user;

import java.time.Instant;

public record ProfileResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        Job job,
        MainUse mainUse,
        Instant createdAt
) {
    static ProfileResponse from(User user) {
        return new ProfileResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getJob(),
                user.getMainUse(),
                user.getCreatedAt()
        );
    }
}