package com.taskflow.backend.project;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

    @Mock
    ProjectRepository repository;

    @InjectMocks
    ProjectService service;

    @Test
    void create_range_le_projet_et_le_renvoie() {
        when(repository.save(any(Project.class))).thenAnswer(appel -> appel.getArgument(0));

        ProjectResponse response = service.create(new ProjectRequest("Site web", "Refonte"));

        assertEquals("Site web", response.name());
        verify(repository).save(any(Project.class));
    }

    @Test
    void findById_repond_404_si_le_projet_n_existe_pas() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException erreur =
                assertThrows(ResponseStatusException.class, () -> service.findById(99L));

        assertEquals(404, erreur.getStatusCode().value());
    }

    @Test
    void findAll_renvoie_tous_les_projets() {
        when(repository.findAll()).thenReturn(List.of(
                new Project("Projet A", null),
                new Project("Projet B", null)));

        List<ProjectResponse> projets = service.findAll();

        assertEquals(2, projets.size());
    }
}