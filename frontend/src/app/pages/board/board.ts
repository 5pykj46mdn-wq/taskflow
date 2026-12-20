import { Component, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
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

interface Project {
  id: number;
  name: string;
}

@Component({
  selector: 'app-board',
  imports: [FormsModule, RouterLink, CdkDropListGroup, CdkDropList, CdkDrag],
  templateUrl: './board.html',
  styleUrl: './board.scss'
})
export class Board {
  private http = inject(HttpClient);
  private projectId = Number(inject(ActivatedRoute).snapshot.paramMap.get('id'));

  project = signal<Project | null>(null);
  tasks = signal<Task[]>([]);
  newTitle = '';

  columns: { status: Status; label: string }[] = [
    { status: 'TODO', label: 'À faire' },
    { status: 'IN_PROGRESS', label: 'En cours' },
    { status: 'DONE', label: 'Terminé' }
  ];

  constructor() {
    this.http.get<Project>(`/api/projects/${this.projectId}`)
      .subscribe(project => this.project.set(project));
    this.http.get<Task[]>(`/api/projects/${this.projectId}/tasks`)
      .subscribe(list => this.tasks.set(list));
  }

  tasksOf(status: Status): Task[] {
    return this.tasks().filter(task => task.status === status);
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