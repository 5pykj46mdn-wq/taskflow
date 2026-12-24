import { Injectable, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';

// Les valeurs exactes des enums Java Job et MainUse
export type Job = 'STUDENT' | 'DEVELOPER' | 'DESIGNER' | 'PROJECT_MANAGER' | 'TEACHER' | 'MARKETING' | 'OTHER';
export type MainUse = 'STUDIES' | 'WORK' | 'PERSONAL';

// Ce qu'on affiche dans les listes déroulantes
export const JOB_OPTIONS: { value: Job; label: string }[] = [
  { value: 'STUDENT', label: 'Étudiant(e)' },
  { value: 'DEVELOPER', label: 'Développeur / Développeuse' },
  { value: 'DESIGNER', label: 'Designer' },
  { value: 'PROJECT_MANAGER', label: 'Chef(fe) de projet' },
  { value: 'TEACHER', label: 'Enseignant(e)' },
  { value: 'MARKETING', label: 'Marketing' },
  { value: 'OTHER', label: 'Autre' }
];

export const MAIN_USE_OPTIONS: { value: MainUse; label: string }[] = [
  { value: 'STUDIES', label: 'Mes études' },
  { value: 'WORK', label: 'Mon travail' },
  { value: 'PERSONAL', label: 'Ma vie perso' }
];

// Même forme que ProfileResponse en Java
export interface Profile {
  id: number;
  firstName: string;
  lastName: string;
  email: string;
  job: Job;
  mainUse: MainUse;
  createdAt: string;
}

// Même forme que ProfileRequest en Java
export interface ProfileUpdate {
  firstName: string;
  lastName: string;
  job: Job;
  mainUse: MainUse;
}

@Injectable({ providedIn: 'root' })
export class ProfileService {
  private http = inject(HttpClient);

  // Le profil partagé : la barre du haut se met à jour toute seule
  readonly current = signal<Profile | null>(null);

  me(): Observable<Profile> {
    return this.http.get<Profile>('/api/me')
      .pipe(tap(profile => this.current.set(profile)));
  }

  update(data: ProfileUpdate): Observable<Profile> {
    return this.http.put<Profile>('/api/me', data)
      .pipe(tap(profile => this.current.set(profile)));
  }
}
