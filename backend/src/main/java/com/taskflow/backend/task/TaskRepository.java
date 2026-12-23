package com.taskflow.backend.task;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TaskRepository extends JpaRepository<Task, Long> {

    // Trié par numéro : les tâches d'un modèle restent toujours dans l'ordre
    List<Task> findByProjectIdOrderByIdAsc(Long projectId);

    Optional<Task> findByIdAndProjectOwnerId(Long id, Long ownerId);
}