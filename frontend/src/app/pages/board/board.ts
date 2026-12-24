import { Component, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatSelectModule } from '@angular/material/select';
import { concatMap, finalize, from } from 'rxjs';
import { CdkDrag, CdkDragDrop, CdkDropList, CdkDropListGroup } from '@angular/cdk/drag-drop';

type Status = 'TODO' | 'IN_PROGRESS' | 'DONE';

interface Task {
  id: number;
  title: string;
  description: string | null;
  status: Status;
  priority: number;
  dueDate: string | null;
  projectId: number;
  createdAt: string;
}

interface Suggestion {
  title: string;
  selected: boolean;
}

interface Project {
  id: number;
  name: string;
}

@Component({
  selector: 'app-board',
  imports: [
    FormsModule, RouterLink, DatePipe, CdkDropListGroup, CdkDropList, CdkDrag,
    MatButtonModule, MatCheckboxModule, MatFormFieldModule, MatIconModule,
    MatInputModule, MatProgressBarModule, MatSelectModule
  ],
  templateUrl: './board.html',
  styleUrl: './board.scss'
})
export class Board {
  private http = inject(HttpClient);
  private projectId = Number(inject(ActivatedRoute).snapshot.paramMap.get('id'));

  project = signal<Project | null>(null);
  tasks = signal<Task[]>([]);
  newTitle = '';

  // La fenêtre : null = fermée, une tâche = ouverte sur cette tâche
  editing = signal<Task | null>(null);
  saving = signal(false);
  error = signal('');
  draft = { title: '', description: '', priority: 2, dueDate: '' };

  // L'IA : l'objectif écrit, puis les idées reçues
  goal = '';
  suggestions = signal<Suggestion[]>([]);
  thinking = signal(false);
  adding = signal(false);
  aiError = signal('');

  columns: { status: Status; label: string }[] = [
    { status: 'TODO', label: 'À faire' },
    { status: 'IN_PROGRESS', label: 'En cours' },
    { status: 'DONE', label: 'Terminé' }
  ];

  priorities = [
    { value: 1, label: 'Basse' },
    { value: 2, label: 'Moyenne' },
    { value: 3, label: 'Haute' }
  ];

  constructor() {
    this.http.get<Project>(`/api/projects/${this.projectId}`)
      .subscribe(project => this.project.set(project));
    this.http.get<Task[]>(`/api/projects/${this.projectId}/tasks`)
      .subscribe(list => this.tasks.set(list));

    // Si on arrive du bouton « Créer avec l'IA », on demande tout de suite des idées
    // (mais pas si on recharge la page ou si on revient en arrière)
    const navigation = inject(Router).currentNavigation();
    const goal = navigation?.extras.state?.['goal'];
    if (typeof goal === 'string' && navigation?.trigger === 'imperative' && navigation.previousNavigation) {
      this.goal = goal;
      this.askAi();
    }
  }

  tasksOf(status: Status): Task[] {
    return this.tasks().filter(task => task.status === status);
  }

  priorityLabel(priority: number): string {
    return this.priorities.find(p => p.value === priority)?.label ?? '';
  }

  isLate(task: Task): boolean {
    // Donne la date du jour comme le backend : 2026-12-23
    const today = new Date().toLocaleDateString('sv-SE');
    return !!task.dueDate && task.dueDate < today && task.status !== 'DONE';
  }

  addTask(): void {
    const title = this.newTitle.trim();
    if (!title) return;
    this.http.post<Task>(`/api/projects/${this.projectId}/tasks`, { title })
      .subscribe(created => {
        this.tasks.update(list => [...list, created]);
        this.newTitle = '';
      });
  }

  askAi(): void {
    const goal = this.goal.trim();
    if (!goal || this.thinking()) return;

    this.thinking.set(true);
    this.aiError.set('');
    this.suggestions.set([]);
    this.http.post<string[]>('/api/ai/suggestions', { goal })
      .pipe(finalize(() => this.thinking.set(false)))
      .subscribe({
        next: titles => this.suggestions.set(titles.map(title => ({ title, selected: true }))),
        error: err => this.aiError.set(err.error?.message ?? "L'IA n'a pas pu répondre")
      });
  }

  toggle(suggestion: Suggestion): void {
    this.suggestions.update(list =>
      list.map(s => (s === suggestion ? { ...s, selected: !s.selected } : s)));
  }

  selectedCount(): number {
    return this.suggestions().filter(s => s.selected).length;
  }

  addSelected(): void {
    const chosen = this.suggestions().filter(s => s.selected);
    if (chosen.length === 0 || this.adding()) return;

    this.adding.set(true);
    this.aiError.set('');
    // Une par une, pour garder l'ordre proposé par l'IA
    from(chosen).pipe(
      concatMap(s => this.http.post<Task>(`/api/projects/${this.projectId}/tasks`, { title: s.title })),
      finalize(() => this.adding.set(false))
    ).subscribe({
      next: created => {
        this.tasks.update(list => [...list, created]);
        // Déjà ajoutée : on l'enlève des idées
        this.suggestions.update(list => list.filter(s => s.title !== created.title));
      },
      error: err => this.aiError.set(err.error?.message ?? 'Une erreur est survenue'),
      complete: () => this.closeAi()
    });
  }

  closeAi(): void {
    this.suggestions.set([]);
    this.goal = '';
  }

  open(task: Task): void {
    // On travaille sur une copie : si on annule, la vraie tâche ne bouge pas
    this.draft = {
      title: task.title,
      description: task.description ?? '',
      priority: task.priority,
      dueDate: task.dueDate ?? ''
    };
    this.error.set('');
    this.editing.set(task);
  }

  close(): void {
    this.editing.set(null);
  }

  save(): void {
    const task = this.editing();
    if (!task) return;
    const title = this.draft.title.trim();
    if (!title) {
      this.error.set('Le titre est obligatoire');
      return;
    }

    this.saving.set(true);
    this.error.set('');
    this.http.put<Task>(`/api/tasks/${task.id}`, {
      title,
      description: this.draft.description.trim() || null,
      priority: this.draft.priority,
      dueDate: this.draft.dueDate || null
    }).subscribe({
      next: updated => {
        this.tasks.update(list => list.map(t => (t.id === updated.id ? updated : t)));
        this.saving.set(false);
        this.close();
      },
      error: err => {
        this.saving.set(false);
        this.error.set(err.error?.message ?? 'Une erreur est survenue');
      }
    });
  }

  drop(event: CdkDragDrop<Status>): void {
    const task: Task = event.item.data;
    const oldStatus = task.status;
    const newStatus = event.container.data;
    if (oldStatus === newStatus) return;

    this.setStatus(task.id, newStatus);
    this.http.patch<Task>(`/api/tasks/${task.id}/status`, { status: newStatus })
      .subscribe({ error: () => this.setStatus(task.id, oldStatus) });
  }

  remove(task: Task): void {
    this.http.delete(`/api/tasks/${task.id}`)
      .subscribe(() => this.tasks.update(list => list.filter(t => t.id !== task.id)));
  }

  private setStatus(taskId: number, status: Status): void {
    this.tasks.update(list => list.map(t => (t.id === taskId ? { ...t, status } : t)));
  }
}
