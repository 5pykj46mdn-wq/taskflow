package com.taskflow.backend.project;

import com.taskflow.backend.user.User;
import com.taskflow.backend.user.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProjectService {

    private final ProjectRepository repository;
    private final UserRepository userRepository;

    public ProjectService(ProjectRepository repository, UserRepository userRepository) {
        this.repository = repository;
        this.userRepository = userRepository;
    }

    public List<ProjectResponse> findAll(Long userId) {
        return repository.findByOwnerId(userId).stream()
                .map(ProjectResponse::from)
                .toList();
    }

    public ProjectResponse findById(Long id, Long userId) {
        return ProjectResponse.from(findOwnedProject(id, userId));
    }

    public ProjectResponse create(ProjectRequest request, Long userId) {
        User owner = userRepository.getReferenceById(userId);
        Project saved = repository.save(new Project(request.name(), request.description(), owner));
        return ProjectResponse.from(saved);
    }

    public void delete(Long id, Long userId) {
        repository.delete(findOwnedProject(id, userId));
    }

    public Project findOwnedProject(Long id, Long userId) {
        return repository.findByIdAndOwnerId(id, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Projet introuvable : " + id));
    }
}