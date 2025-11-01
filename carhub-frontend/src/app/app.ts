import { Component, signal } from '@angular/core';
import { RouterLink, RouterOutlet, Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { AuthSessionService } from './core/services/auth-session';
import { Auth } from './core/services/auth';

@Component({
  selector: 'app-root',
  imports: [CommonModule, RouterOutlet, RouterLink],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {
  protected readonly title = signal('carhub-frontend');
  
  constructor(public session: AuthSessionService, private auth: Auth, private router: Router) {
    // Modo oscuro fijo
    document.documentElement.classList.add('dark');
    document.body.classList.add('dark');
  }

  logout() {
    this.auth.logout().subscribe({ 
      complete: () => {
        this.session.clear();
        this.router.navigate(['/auth/login']);
      }
    });
  }
}
