import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ProfileService, UserProfile, UpdateProfileRequest, ChangePasswordRequest } from '../../../../core/services/profile';
import { ToastrService } from 'ngx-toastr';
import { AuthSessionService } from '../../../../core/services/auth-session';

@Component({
  selector: 'app-profile',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './profile.html',
  styleUrl: './profile.css'
})
export class Profile implements OnInit {
  profile: UserProfile | null = null;
  loading = false;
  
  // Formulario de perfil
  profileForm: UpdateProfileRequest = {
    email: '',
    fullName: ''
  };
  
  // Formulario de contraseña
  passwordForm: ChangePasswordRequest = {
    currentPassword: '',
    newPassword: ''
  };
  
  passwordConfirm = '';
  activeTab: 'profile' | 'password' = 'profile';

  constructor(
    private profileService: ProfileService,
    private toast: ToastrService,
    public session: AuthSessionService
  ) {}

  ngOnInit() {
    this.loadProfile();
  }

  loadProfile() {
    this.loading = true;
    this.profileService.getCurrentUser().subscribe({
      next: (profile: UserProfile) => {
        this.profile = profile;
        this.profileForm = {
          email: profile.email,
          fullName: profile.fullName
        };
        this.loading = false;
      },
      error: () => {
        this.toast.error('No se pudo cargar el perfil');
        this.loading = false;
      }
    });
  }

  updateProfile() {
    if (!this.profileForm.email || !this.profileForm.fullName) {
      this.toast.warning('Por favor completa todos los campos');
      return;
    }

    this.loading = true;
    this.profileService.updateProfile(this.profileForm).subscribe({
      next: (updated: UserProfile) => {
        this.profile = updated;
        this.toast.success('Perfil actualizado correctamente');
        this.loading = false;
      },
      error: (err: any) => {
        const message = err.error?.message || 'No se pudo actualizar el perfil';
        this.toast.error(message);
        this.loading = false;
      }
    });
  }

  changePassword() {
    if (!this.passwordForm.currentPassword || !this.passwordForm.newPassword) {
      this.toast.warning('Por favor completa todos los campos');
      return;
    }

    if (this.passwordForm.newPassword !== this.passwordConfirm) {
      this.toast.warning('Las contraseñas no coinciden');
      return;
    }

    if (this.passwordForm.newPassword.length < 6) {
      this.toast.warning('La contraseña debe tener al menos 6 caracteres');
      return;
    }

    this.loading = true;
    this.profileService.changePassword(this.passwordForm).subscribe({
      next: () => {
        this.toast.success('Contraseña cambiada correctamente');
        this.passwordForm = { currentPassword: '', newPassword: '' };
        this.passwordConfirm = '';
        this.loading = false;
      },
      error: (err: any) => {
        const message = err.error?.message || 'No se pudo cambiar la contraseña';
        this.toast.error(message);
        this.loading = false;
      }
    });
  }

  setTab(tab: 'profile' | 'password') {
    this.activeTab = tab;
  }
}

