package com.taskflow.backend.task;

/** Le résultat du comptage : une ligne par projet. */
public interface ProjectProgress {
    Long getProjectId();
    Long getTotal();
    Long getDone();
}