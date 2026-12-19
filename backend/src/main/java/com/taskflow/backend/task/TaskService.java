package com.taskflow.backend.task;

import com.taskflow.backend.project.Project;
import com.taskflow.backend.project.ProjectRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;

    public TaskService(TaskRepository taskRepository, ProjectRepository projectRepository) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
    }

    public List<TaskResponse> findByProject(Long projectId) {
        findProject(projectId);
        return taskRepository.findByProjectIdOrderByCreatedAtAsc(projectId).stream()
                .map(TaskResponse::from)
                .toList();
    }

    public TaskResponse create(Long projectId, TaskRequest request) {
        Project project = findProject(projectId);
        Task saved = taskRepository.save(new Task(request.title(), request.description(), project));
        return TaskResponse.from(saved);
    }

    public TaskResponse changeStatus(Long taskId, TaskStatus status) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Tâche introuvable : " + taskId));
        task.changeStatus(status);
        return TaskResponse.from(taskRepository.save(task));
    }

    public void delete(Long taskId) {
        taskRepository.deleteById(taskId);
    }

    private Project findProject(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Projet introuvable : " + projectId));
    }
}