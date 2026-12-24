import { Component, computed, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';

interface Project {
  id: number;
  name: string;
  description: string | null;
  createdAt: string;
  totalTasks: number;
  doneTasks: number;
}

interface Template {
  id: string;
  label: string;
  tasks: string[];
}

@Component({
  selector: 'app-projects',
  imports: [FormsModule, RouterLink, MatButtonModule, MatIconModule, MatProgressBarModule],
  templateUrl: './projects.html',
  styleUrl: './projects.scss'
})
export class Projects {
  private http = inject(HttpClient);
  private router = inject(Router);

  projects = signal<Project[]>([]);
  templates = signal<Template[]>([]);
  // Le bouton « Vide » est à part, on montre les autres modèles
  readyTemplates = computed(() => this.templates().filter(t => t.id !== 'EMPTY'));
  loaded = signal(false);
  creating = signal(false);
  error = signal('');
  newName = '';

  constructor() {
    this.http.get<Project[]>('/api/projects').subscribe({
      next: list => {
        this.projects.set(list);
        this.loaded.set(true);
      },
      error: () => this.error.set('Impossible de charger tes projets')
    });
    this.http.get<Template[]>('/api/templates')
      .subscribe({ next: list => this.templates.set(list), error: () => { } });
  }

  percent(project: Project): number {
    if (project.totalTasks === 0) return 0;
    return Math.round((project.doneTasks / project.totalTasks) * 100);
  }

  /** Crée le projet, puis ouvre son tableau. Avec l'IA, le tableau lui demande des idées. */
  create(template: string, withAi = false): void {
    const name = this.newName.trim();
    if (!name) {
      this.error.set("Écris d'abord ce que tu veux organiser");
      return;
    }
    if (this.creating()) return;

    this.creating.set(true);
    this.error.set('');
    this.http.post<Project>('/api/projects', { name, template }).subscribe({
      next: created => this.router.navigate(
        ['/projects', created.id],
        { state: withAi ? { goal: name } : {} }
      ),
      error: err => {
        this.creating.set(false);
        this.error.set(err.error?.message ?? 'Une erreur est survenue');
      }
    });
  }

  remove(project: Project): void {
    // Supprimer un projet supprime aussi ses tâches : on demande avant
    if (!confirm(`Supprimer « ${project.name} » et toutes ses tâches ?`)) return;
    this.http.delete(`/api/projects/${project.id}`).subscribe({
      next: () => this.projects.update(list => list.filter(p => p.id !== project.id)),
      error: () => this.error.set("Le projet n'a pas pu être supprimé")
    });
  }
}
