package com.taskflow.backend.task;

import com.taskflow.backend.auth.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class TaskController {

    private final TaskService service;

    public TaskController(TaskService service) {
        this.service = service;
    }

    @GetMapping("/api/projects/{projectId}/tasks")
    public List<TaskResponse> findByProject(@PathVariable Long projectId,
                                            @AuthenticationPrincipal Jwt jwt) {
        return service.findByProject(projectId, CurrentUser.id(jwt));
    }

    @PostMapping("/api/projects/{projectId}/tasks")
    @ResponseStatus(HttpStatus.CREATED)
    public TaskResponse create(@PathVariable Long projectId,
                               @Valid @RequestBody TaskRequest request,
                               @AuthenticationPrincipal Jwt jwt) {
        return service.create(projectId, request, CurrentUser.id(jwt));
    }

    @PutMapping("/api/tasks/{id}")
    public TaskResponse update(@PathVariable Long id,
                               @Valid @RequestBody TaskUpdateRequest request,
                               @AuthenticationPrincipal Jwt jwt) {
        return service.update(id, request, CurrentUser.id(jwt));
    }

    @PatchMapping("/api/tasks/{id}/status")
    public TaskResponse changeStatus(@PathVariable Long id,
                                     @Valid @RequestBody StatusRequest request,
                                     @AuthenticationPrincipal Jwt jwt) {
        return service.changeStatus(id, request.status(), CurrentUser.id(jwt));
    }

    @DeleteMapping("/api/tasks/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        service.delete(id, CurrentUser.id(jwt));
    }
}