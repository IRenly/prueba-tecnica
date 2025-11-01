import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { Auth } from '../../../../core/services/auth';
import { ToastrService } from 'ngx-toastr';

@Component({
  selector: 'app-register',
  imports: [FormsModule],
  templateUrl: './register.html',
  styleUrl: './register.css',
})
export class Register {
  email = '';
  password = '';
  fullName = '';

  constructor(private auth: Auth, private router: Router, private toast: ToastrService) {}

  submit() {
    this.auth.register({ email: this.email, password: this.password, fullName: this.fullName }).subscribe({
      next: () => { 
        this.toast.success('Registro exitoso');
        this.router.navigate(['/auth/login']);
      },
      error: (e) => {
        const msg = e?.error?.message || 'No fue posible registrar';
        this.toast.error(msg);
      }
    });
  }
}
