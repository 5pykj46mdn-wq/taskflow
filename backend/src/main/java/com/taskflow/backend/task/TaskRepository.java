package com.taskflow.backend.task;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TaskRepository extends JpaRepository<Task, Long> {

    // Trié par numéro : les tâches d'un modèle restent toujours dans l'ordre
    List<Task> findByProjectIdOrderByIdAsc(Long projectId);

    Optional<Task> findByIdAndProjectOwnerId(Long id, Long ownerId);

    long countByProjectId(Long projectId);

    long countByProjectIdAndStatus(Long projectId, TaskStatus status);

    // Une seule question à la base pour compter dans tous mes projets
    @Query("""
            select t.project.id as projectId,
                   count(t) as total,
                   count(case when t.status = com.taskflow.backend.task.TaskStatus.DONE then 1 end) as done
            from Task t
            where t.project.owner.id = :ownerId
            group by t.project.id
            """)
    List<ProjectProgress> countByOwner(@Param("ownerId") Long ownerId);
}