package com.taskflow.backend.project;

import com.taskflow.backend.task.Task;
import com.taskflow.backend.task.TaskRepository;
import com.taskflow.backend.user.User;
import com.taskflow.backend.user.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProjectService {

    private final ProjectRepository repository;
    private final UserRepository userRepository;
    private final TaskRepository taskRepository;

    public ProjectService(ProjectRepository repository, UserRepository userRepository,
                          TaskRepository taskRepository) {
        this.repository = repository;
        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
    }

    public List<ProjectResponse> findAll(Long userId) {
        return repository.findByOwnerId(userId).stream()
                .map(ProjectResponse::from)
                .toList();
    }

    public ProjectResponse findById(Long id, Long userId) {
        return ProjectResponse.from(findOwnedProject(id, userId));
    }

    // Tout ou rien : si une tâche échoue, le projet n'est pas créé non plus
    @Transactional
    public ProjectResponse create(ProjectRequest request, Long userId) {
        User owner = userRepository.getReferenceById(userId);
        Project saved = repository.save(new Project(request.name(), request.description(), owner));

        if (request.template() != null) {
            List<Task> tasks = request.template().getTasks().stream()
                    .map(title -> new Task(title, null, saved))
                    .toList();
            taskRepository.saveAll(tasks);
        }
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