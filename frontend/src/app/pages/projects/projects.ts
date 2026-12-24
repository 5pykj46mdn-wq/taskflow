import { Component, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth.service';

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
  imports: [FormsModule, RouterLink],
  templateUrl: './projects.html',
  styleUrl: './projects.scss'
})
export class Projects {
  private http = inject(HttpClient);
  private auth = inject(AuthService);
  private router = inject(Router);

  projects = signal<Project[]>([]);
  templates = signal<Template[]>([]);
  newName = '';
  newTemplate = 'EMPTY';

  constructor() {
    this.load();
    this.http.get<Template[]>('/api/templates')
      .subscribe(list => this.templates.set(list));
  }

  load(): void {
    this.http.get<Project[]>('/api/projects')
      .subscribe(list => this.projects.set(list));
  }

  percent(project: Project): number {
    if (project.totalTasks === 0) return 0;
    return Math.round((project.doneTasks / project.totalTasks) * 100);
  }

  create(): void {
    const name = this.newName.trim();
    if (!name) return;
    this.http.post<Project>('/api/projects', { name, template: this.newTemplate })
      .subscribe(created => {
        this.projects.update(list => [...list, created]);
        this.newName = '';
        this.newTemplate = 'EMPTY';
      });
  }

  remove(project: Project): void {
    this.http.delete(`/api/projects/${project.id}`)
      .subscribe(() => this.projects.update(list => list.filter(p => p.id !== project.id)));
  }

  logout(): void {
    this.auth.logout();
    this.router.navigate(['/login']);
  }
}