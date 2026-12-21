package com.taskflow.backend.user;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "first_name", nullable = false, length = 60)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 60)
    private String lastName;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Job job = Job.OTHER;

    @Enumerated(EnumType.STRING)
    @Column(name = "main_use", nullable = false, length = 30)
    private MainUse mainUse = MainUse.PERSONAL;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected User() { }

    public User(String firstName, String lastName, String email, String passwordHash,
                Job job, MainUse mainUse) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.passwordHash = passwordHash;
        this.job = job;
        this.mainUse = mainUse;
    }

    public void updateProfile(String firstName, String lastName, Job job, MainUse mainUse) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.job = job;
        this.mainUse = mainUse;
    }

    public Long getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public Job getJob() { return job; }
    public MainUse getMainUse() { return mainUse; }
    public Instant getCreatedAt() { return createdAt; }
}