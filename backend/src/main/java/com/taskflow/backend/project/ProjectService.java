package com.taskflow.backend.project;

import com.taskflow.backend.task.ProjectProgress;
import com.taskflow.backend.task.Task;
import com.taskflow.backend.task.TaskRepository;
import com.taskflow.backend.task.TaskStatus;
import com.taskflow.backend.user.User;
import com.taskflow.backend.user.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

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
        // On range les comptages dans un classeur : numéro du projet -> comptage
        Map<Long, ProjectProgress> progress = taskRepository.countByOwner(userId).stream()
                .collect(Collectors.toMap(ProjectProgress::getProjectId, Function.identity()));

        return repository.findByOwnerId(userId).stream()
                .map(project -> {
                    ProjectProgress p = progress.get(project.getId());
                    // Pas de comptage = projet sans tâche
                    return p == null
                            ? ProjectResponse.from(project, 0, 0)
                            : ProjectResponse.from(project, p.getTotal(), p.getDone());
                })
                .toList();
    }

    public ProjectResponse findById(Long id, Long userId) {
        Project project = findOwnedProject(id, userId);
        return ProjectResponse.from(project,
                taskRepository.countByProjectId(id),
                taskRepository.countByProjectIdAndStatus(id, TaskStatus.DONE));
    }

    // Tout ou rien : si une tâche échoue, le projet n'est pas créé non plus
    @Transactional
    public ProjectResponse create(ProjectRequest request, Long userId) {
        User owner = userRepository.getReferenceById(userId);
        Project saved = repository.save(new Project(request.name(), request.description(), owner));

        int totalTasks = 0;
        if (request.template() != null) {
            List<Task> tasks = request.template().getTasks().stream()
                    .map(title -> new Task(title, null, saved))
                    .toList();
            taskRepository.saveAll(tasks);
            totalTasks = tasks.size();
        }
        return ProjectResponse.from(saved, totalTasks, 0);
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