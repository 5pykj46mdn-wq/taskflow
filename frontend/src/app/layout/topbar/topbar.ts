import { Component, inject } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatMenuModule } from '@angular/material/menu';
import { MatToolbarModule } from '@angular/material/toolbar';
import { AuthService } from '../../core/auth.service';
import { ProfileService } from '../../core/profile';

@Component({
  selector: 'app-topbar',
  imports: [RouterLink, MatButtonModule, MatIconModule, MatMenuModule, MatToolbarModule],
  templateUrl: './topbar.html',
  styleUrl: './topbar.scss'
})
export class Topbar {
  private auth = inject(AuthService);
  private router = inject(Router);
  private profileService = inject(ProfileService);

  profile = this.profileService.current;

  constructor() {
    this.profileService.me().subscribe({ error: () => { } });
  }

  logout(): void {
    this.auth.logout();
    this.profileService.current.set(null);
    this.router.navigate(['/login']);
  }
}
