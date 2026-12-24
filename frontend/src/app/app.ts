import { Component, inject } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { AuthService } from './core/auth.service';
import { Topbar } from './layout/topbar/topbar';

@Component({
  imports: [RouterOutlet, Topbar],
  selector: 'app-root',
  styleUrl: './app.scss',
  templateUrl: './app.html',
})
export class App {
  protected readonly isLoggedIn = inject(AuthService).isLoggedIn;
}
