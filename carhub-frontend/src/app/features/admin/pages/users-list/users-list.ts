import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AdminService, UserDto, UpdateUserRequest } from '../../../../core/services/admin';
import { ToastrService } from 'ngx-toastr';
import Swal from 'sweetalert2';

@Component({
  selector: 'app-users-list',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './users-list.html',
  styleUrl: './users-list.css'
})
export class UsersList implements OnInit {
  users: UserDto[] = [];
  loading = false;
  editingUser: UserDto | null = null;
  editForm: UpdateUserRequest = {
    email: '',
    fullName: '',
    role: 'USER'
  };

  constructor(
    private adminService: AdminService,
    private toast: ToastrService
  ) {}

  ngOnInit() {
    this.loadUsers();
  }

  loadUsers() {
    this.loading = true;
    this.adminService.listUsers().subscribe({
      next: (users: UserDto[]) => {
        this.users = users;
        this.loading = false;
      },
      error: () => {
        this.toast.error('No se pudo cargar la lista de usuarios');
        this.loading = false;
      }
    });
  }

  startEdit(user: UserDto) {
    this.editingUser = user;
    this.editForm = {
      email: user.email,
      fullName: user.fullName,
      role: user.role
    };
  }

  cancelEdit() {
    this.editingUser = null;
    this.editForm = {
      email: '',
      fullName: '',
      role: 'USER'
    };
  }

  saveEdit() {
    if (!this.editingUser) return;

    if (!this.editForm.email || !this.editForm.fullName) {
      this.toast.warning('Por favor completa todos los campos');
      return;
    }

    this.loading = true;
    this.adminService.updateUser(this.editingUser.id, this.editForm).subscribe({
      next: () => {
        this.toast.success('Usuario actualizado correctamente');
        this.loadUsers();
        this.cancelEdit();
        this.loading = false;
      },
      error: (err: any) => {
        const message = err.error?.message || 'No se pudo actualizar el usuario';
        this.toast.error(message);
        this.loading = false;
      }
    });
  }

  changeRole(user: UserDto) {
    const newRole = user.role === 'ADMIN' ? 'USER' : 'ADMIN';
    const roleText = newRole === 'ADMIN' ? 'administrador' : 'usuario';

    Swal.fire({
      title: `¿Cambiar rol a ${roleText}?`,
      text: `${user.fullName} (${user.email})`,
      icon: 'question',
      showCancelButton: true,
      confirmButtonText: 'Sí, cambiar',
      cancelButtonText: 'Cancelar',
      confirmButtonColor: '#3b82f6'
    }).then((result) => {
      if (result.isConfirmed) {
        this.adminService.updateUserRole(user.id, newRole).subscribe({
          next: () => {
            this.toast.success(`Rol cambiado a ${roleText}`);
            this.loadUsers();
          },
          error: () => {
            this.toast.error('No se pudo cambiar el rol');
          }
        });
      }
    });
  }

  deleteUser(user: UserDto) {
    Swal.fire({
      title: '¿Eliminar usuario?',
      text: `${user.fullName} (${user.email})`,
      icon: 'warning',
      showCancelButton: true,
      confirmButtonText: 'Sí, eliminar',
      cancelButtonText: 'Cancelar',
      confirmButtonColor: '#dc2626'
    }).then((result) => {
      if (result.isConfirmed) {
        this.adminService.deleteUser(user.id).subscribe({
          next: () => {
            this.toast.success('Usuario eliminado');
            this.loadUsers();
          },
          error: () => {
            this.toast.error('No se pudo eliminar el usuario');
          }
        });
      }
    });
  }

  getRoleBadgeClass(role: string): string {
    return role === 'ADMIN' 
      ? 'bg-purple-600 text-purple-100' 
      : 'bg-blue-600 text-blue-100';
  }

  isEditing(user: UserDto): boolean {
    return this.editingUser?.id === user.id;
  }
}
