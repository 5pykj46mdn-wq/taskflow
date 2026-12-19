package com.taskflow.backend.project;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProjectService {

    private final ProjectRepository repository;

    public ProjectService(ProjectRepository repository) {
        this.repository = repository;
    }

    public List<ProjectResponse> findAll() {
        return repository.findAll().stream()
                .map(ProjectResponse::from)
                .toList();
    }

    public ProjectResponse findById(Long id) {
        Project project = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Projet introuvable : " + id));
        return ProjectResponse.from(project);
    }

    public ProjectResponse create(ProjectRequest request) {
        Project saved = repository.save(new Project(request.name(), request.description()));
        return ProjectResponse.from(saved);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }
}