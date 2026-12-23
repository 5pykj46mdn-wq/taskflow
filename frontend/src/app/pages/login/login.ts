import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../core/auth.service';

@Component({
  selector: 'app-login',
  imports: [ReactiveFormsModule],
  templateUrl: './login.html',
  styleUrl: './login.scss'
})
export class Login {
  private fb = inject(FormBuilder);
  private auth = inject(AuthService);
  private router = inject(Router);

  mode = signal<'login' | 'register'>('login');
  error = signal('');
  loading = signal(false);

  // value = le mot envoyé au backend, label = le texte affiché à l'écran
  jobs = [
    { value: 'STUDENT', label: 'Étudiant(e)' },
    { value: 'DEVELOPER', label: 'Développeur / Développeuse' },
    { value: 'DESIGNER', label: 'Designer' },
    { value: 'PROJECT_MANAGER', label: 'Chef(fe) de projet' },
    { value: 'TEACHER', label: 'Enseignant(e)' },
    { value: 'MARKETING', label: 'Marketing' },
    { value: 'OTHER', label: 'Autre' }
  ];

  mainUses = [
    { value: 'STUDIES', label: 'Mes études' },
    { value: 'WORK', label: 'Mon travail' },
    { value: 'PERSONAL', label: 'Ma vie personnelle' }
  ];

  form = this.fb.nonNullable.group({
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(8)]],
    // Les champs de l'inscription, rangés dans un tiroir à part
    profile: this.fb.nonNullable.group({
      firstName: ['', [Validators.required, Validators.maxLength(60)]],
      lastName: ['', [Validators.required, Validators.maxLength(60)]],
      confirmPassword: ['', Validators.required],
      job: ['', Validators.required],
      mainUse: ['', Validators.required]
    })
  });

  profile = this.form.controls.profile;

  constructor() {
    // Au départ on est en mode connexion : le tiroir est fermé
    this.profile.disable();
  }

  toggleMode(): void {
    if (this.mode() === 'login') {
      this.mode.set('register');
      this.profile.enable();
    } else {
      this.mode.set('login');
      this.profile.disable();
    }
    this.form.markAsUntouched();
    this.error.set('');
  }

  submit(): void {
    this.error.set('');
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const { email, password, profile } = this.form.getRawValue();
    const isRegister = this.mode() === 'register';

    if (isRegister && password !== profile.confirmPassword) {
      this.error.set('Les deux mots de passe ne sont pas identiques');
      return;
    }

    const request = isRegister
      ? this.auth.register({ email, password, ...profile })
      : this.auth.login(email, password);

    this.loading.set(true);
    request.subscribe({
      next: () => this.router.navigate(['/projects']),
      error: (err) => {
        this.loading.set(false);
        this.error.set(err.error?.message ?? 'Une erreur est survenue');
      }
    });
  }
}