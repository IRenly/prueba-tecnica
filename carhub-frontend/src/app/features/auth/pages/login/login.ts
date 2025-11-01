import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { Auth } from '../../../../core/services/auth';
import { ToastrService } from 'ngx-toastr';
import { AuthSessionService } from '../../../../core/services/auth-session';

@Component({
  selector: 'app-login',
  imports: [FormsModule],
  templateUrl: './login.html',
  styleUrl: './login.css',
})
export class Login {
  email = '';
  password = '';

  constructor(private auth: Auth, private router: Router, private session: AuthSessionService, private toast: ToastrService) {}

  submit() {
    this.auth.login({ email: this.email, password: this.password }).subscribe({
      next: (r) => { 
        this.session.setAuthenticated(r.token);
        this.toast.success('Bienvenido');
        this.router.navigate(['/cars']); 
      },
      error: () => this.toast.error('Credenciales inválidas')
    });
  }
}
