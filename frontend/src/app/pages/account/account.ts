import { Component, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { RouterLink } from '@angular/router';
import { Job, JOB_OPTIONS, MAIN_USE_OPTIONS, MainUse, Profile, ProfileService } from '../../core/profile';

@Component({
  selector: 'app-account',
  imports: [
    ReactiveFormsModule, RouterLink, DatePipe, MatButtonModule,
    MatFormFieldModule, MatIconModule, MatInputModule, MatSelectModule
  ],
  templateUrl: './account.html',
  styleUrl: './account.scss'
})
export class Account {
  private fb = inject(FormBuilder);
  private profileService = inject(ProfileService);

  readonly jobOptions = JOB_OPTIONS;
  readonly mainUseOptions = MAIN_USE_OPTIONS;

  profile = signal<Profile | null>(null);
  loading = signal(false);
  saved = signal(false);
  error = signal('');

  form = this.fb.nonNullable.group({
    firstName: ['', [Validators.required, Validators.maxLength(60)]],
    lastName: ['', [Validators.required, Validators.maxLength(60)]],
    job: ['' as Job | '', Validators.required],
    mainUse: ['' as MainUse | '', Validators.required]
  });

  constructor() {
    // 1. On demande au backend : « qui suis-je ? »
    this.profileService.me().subscribe(p => {
      this.profile.set(p);
      // 2. On remplit le formulaire avec la réponse
      this.form.patchValue({
        firstName: p.firstName,
        lastName: p.lastName,
        job: p.job,
        mainUse: p.mainUse
      });
    });
  }

  save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const v = this.form.getRawValue();
    this.loading.set(true);
    this.saved.set(false);
    this.error.set('');

    this.profileService.update({
      firstName: v.firstName,
      lastName: v.lastName,
      job: v.job as Job,
      mainUse: v.mainUse as MainUse
    }).subscribe({
      next: p => {
        this.profile.set(p);
        this.loading.set(false);
        this.saved.set(true);
      },
      error: err => {
        this.loading.set(false);
        this.error.set(err.error?.message ?? 'Une erreur est survenue');
      }
    });
  }
}
