package com.taskflow.backend.project;

import com.taskflow.backend.task.Task;
import com.taskflow.backend.task.TaskRepository;
import com.taskflow.backend.user.Job;
import com.taskflow.backend.user.MainUse;
import com.taskflow.backend.user.User;
import com.taskflow.backend.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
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

    @Mock
    UserRepository userRepository;

    @Mock
    TaskRepository taskRepository;

    @Captor
    ArgumentCaptor<List<Task>> tachesRangees;

    @InjectMocks
    ProjectService service;

    @Test
    void create_range_le_projet_avec_son_proprietaire() {
        User balkis = new User("Balkis", "Barhoumi", "balkis@test.com", "hash", Job.STUDENT, MainUse.STUDIES);
        when(userRepository.getReferenceById(1L)).thenReturn(balkis);
        when(repository.save(any(Project.class))).thenAnswer(appel -> appel.getArgument(0));

        ProjectResponse response = service.create(new ProjectRequest("Site web", "Refonte", null), 1L);

        assertEquals("Site web", response.name());
        verify(repository).save(any(Project.class));
        verifyNoInteractions(taskRepository);
    }

    @Test
    void create_avec_un_modele_ajoute_ses_taches() {
        when(repository.save(any(Project.class))).thenAnswer(appel -> appel.getArgument(0));

        service.create(new ProjectRequest("Mon examen", null, ProjectTemplate.EXAM), 1L);

        verify(taskRepository).saveAll(tachesRangees.capture());
        List<Task> taches = tachesRangees.getValue();
        assertEquals(5, taches.size());
        assertEquals("Lister les chapitres", taches.get(0).getTitle());
    }

    @Test
    void findById_repond_404_si_le_projet_n_est_pas_a_moi() {
        when(repository.findByIdAndOwnerId(99L, 1L)).thenReturn(Optional.empty());

        ResponseStatusException erreur =
                assertThrows(ResponseStatusException.class, () -> service.findById(99L, 1L));

        assertEquals(404, erreur.getStatusCode().value());
    }

    @Test
    void findAll_renvoie_seulement_mes_projets() {
        when(repository.findByOwnerId(1L)).thenReturn(List.of(
                new Project("Projet A", null, null),
                new Project("Projet B", null, null)));

        List<ProjectResponse> projets = service.findAll(1L);

        assertEquals(2, projets.size());
    }
}