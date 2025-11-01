import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { Cars, CarDto } from '../../../../core/services/cars';
import { AuthSessionService } from '../../../../core/services/auth-session';
import Swal from 'sweetalert2';
import { ToastrService } from 'ngx-toastr';

@Component({
  selector: 'app-cars-list',
  imports: [CommonModule, FormsModule],
  templateUrl: './cars-list.html',
  styleUrl: './cars-list.css',
})
export class CarsList {
  cars: CarDto[] = [];
  search = '';

  // Mapeo de nombres de colores a valores hexadecimales
  private colorMap: { [key: string]: string } = {
    'Negro': '#000000',
    'Blanco': '#ffffff',
    'Gris': '#6b7280',
    'Rojo': '#ef4444',
    'Azul': '#3b82f6',
    'Verde': '#10b981',
    'Amarillo': '#f59e0b',
    'Naranja': '#f97316',
    'Marrón': '#92400e',
    'Plateado': '#9ca3af'
  };

  constructor(
    private carsService: Cars, 
    private router: Router, 
    private toast: ToastrService,
    public session: AuthSessionService
  ) {}

  get isAdmin(): boolean {
    return this.session.isCurrentUserAdmin;
  }

  getColorValue(color: string): string {
    // Si ya es un hex, devolverlo
    if (color && color.startsWith('#')) {
      return color;
    }
    // Si es un nombre, buscar su hex
    return this.colorMap[color] || '#6b7280'; // Default a Gris si no se encuentra
  }

  ngOnInit() {
    this.refresh();
  }

  goNew() {
    this.router.navigate(['/cars/new']);
  }

  edit(car: CarDto) {
    this.router.navigate(['/cars', car.id, 'edit']);
  }

  remove(car: CarDto) {
    Swal.fire({
      title: '¿Eliminar auto?',
      text: `${car.brand} ${car.model} - ${car.licensePlate}`,
      icon: 'warning',
      showCancelButton: true,
      confirmButtonText: 'Sí, eliminar',
      cancelButtonText: 'Cancelar',
      confirmButtonColor: '#dc2626'
    }).then(res => {
      if (res.isConfirmed) {
        this.carsService.delete(car.id).subscribe({
          next: () => { this.toast.success('Auto eliminado'); this.refresh(); },
          error: () => this.toast.error('No se pudo eliminar')
        });
      }
    });
  }

  private refresh() {
    this.carsService.list().subscribe({
      next: data => this.cars = data,
      error: () => this.toast.error('No se pudo cargar la lista')
    });
  }

  get filteredCars(): CarDto[] {
    const term = this.search.trim().toLowerCase();
    if (!term) return this.cars;
    return this.cars.filter(c =>
      `${c.brand} ${c.model} ${c.licensePlate}`.toLowerCase().includes(term)
    );
  }
}
