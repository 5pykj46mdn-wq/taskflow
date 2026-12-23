package com.taskflow.backend.task;

import com.taskflow.backend.project.Project;
import com.taskflow.backend.project.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectService projectService;

    public TaskService(TaskRepository taskRepository, ProjectService projectService) {
        this.taskRepository = taskRepository;
        this.projectService = projectService;
    }

    public List<TaskResponse> findByProject(Long projectId, Long userId) {
        projectService.findOwnedProject(projectId, userId);
        return taskRepository.findByProjectIdOrderByIdAsc(projectId).stream()
                .map(TaskResponse::from)
                .toList();
    }

    public TaskResponse create(Long projectId, TaskRequest request, Long userId) {
        Project project = projectService.findOwnedProject(projectId, userId);
        Task saved = taskRepository.save(new Task(request.title(), request.description(), project));
        return TaskResponse.from(saved);
    }

    public TaskResponse update(Long taskId, TaskUpdateRequest request, Long userId) {
        Task task = findOwnedTask(taskId, userId);
        task.update(request.title().trim(), request.description(),
                request.priority(), request.dueDate());
        return TaskResponse.from(taskRepository.save(task));
    }

    public TaskResponse changeStatus(Long taskId, TaskStatus status, Long userId) {
        Task task = findOwnedTask(taskId, userId);
        task.changeStatus(status);
        return TaskResponse.from(taskRepository.save(task));
    }

    public void delete(Long taskId, Long userId) {
        taskRepository.delete(findOwnedTask(taskId, userId));
    }

    private Task findOwnedTask(Long taskId, Long userId) {
        return taskRepository.findByIdAndProjectOwnerId(taskId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Tâche introuvable : " + taskId));
    }
}