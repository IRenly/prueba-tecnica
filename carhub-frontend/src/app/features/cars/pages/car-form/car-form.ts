import { Component, HostListener } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { Cars, CarUpsertDto } from '../../../../core/services/cars';
import { ToastrService } from 'ngx-toastr';

@Component({
  selector: 'app-car-form',
  imports: [FormsModule, CommonModule],
  templateUrl: './car-form.html',
  styleUrl: './car-form.css',
})
export class CarForm {
  id?: number;
  form: CarUpsertDto = { brand: '', model: '', year: 2020, licensePlate: '', color: '' };
  colors = [
    { label: 'Negro', value: '#000000' },
    { label: 'Blanco', value: '#ffffff' },
    { label: 'Gris', value: '#6b7280' },
    { label: 'Rojo', value: '#ef4444' },
    { label: 'Azul', value: '#3b82f6' },
    { label: 'Verde', value: '#10b981' },
    { label: 'Amarillo', value: '#f59e0b' },
    { label: 'Naranja', value: '#f97316' },
    { label: 'Marrón', value: '#92400e' },
    { label: 'Plateado', value: '#9ca3af' }
  ];
  colorDropdownOpen = false;
  yearDropdownOpen = false;

  // Generar años desde el actual hasta 1900
  years: number[] = [];

  constructor(private cars: Cars, private route: ActivatedRoute, private router: Router, private toast: ToastrService) {
    const currentYear = new Date().getFullYear();
    const startYear = 1900;
    for (let year = currentYear; year >= startYear; year--) {
      this.years.push(year);
    }
  }

  get selectedColorLabel(): string {
    // Si ya es un nombre de color, devolverlo
    if (this.colors.some(c => c.label === this.form.color)) {
      return this.form.color;
    }
    // Si es un hex, buscar el nombre correspondiente
    const found = this.colors.find(c => c.value === this.form.color);
    return found?.label || this.colors[0].label;
  }

  get selectedColorValue(): string {
    // Si es un nombre, devolver su hex; si es hex, devolverlo
    const found = this.colors.find(c => c.label === this.form.color || c.value === this.form.color);
    return found?.value || this.colors[0].value;
  }

  selectColor(color: { label: string; value: string }) {
    this.form.color = color.label; // Guardar el nombre, no el hex
    this.colorDropdownOpen = false;
  }

  toggleColorDropdown() {
    this.colorDropdownOpen = !this.colorDropdownOpen;
    if (this.colorDropdownOpen) this.yearDropdownOpen = false;
  }

  toggleYearDropdown() {
    this.yearDropdownOpen = !this.yearDropdownOpen;
    if (this.yearDropdownOpen) this.colorDropdownOpen = false;
  }

  selectYear(year: number) {
    this.form.year = year;
    this.yearDropdownOpen = false;
  }

  @HostListener('document:click', ['$event'])
  closeDropdown(event: MouseEvent) {
    const target = event.target as HTMLElement;
    if (!target.closest('.color-dropdown') && !target.closest('.color-dropdown-btn')) {
      this.colorDropdownOpen = false;
    }
    if (!target.closest('.year-dropdown') && !target.closest('.year-dropdown-btn')) {
      this.yearDropdownOpen = false;
    }
  }

  ngOnInit() {
    const id = this.route.snapshot.paramMap.get('id');
    this.id = id ? +id : undefined;
    if (!this.form.color) this.form.color = this.colors[0].label; // Usar label por defecto
    
    if (this.id) {
      this.cars.getById(this.id).subscribe({
        next: car => {
          // Convertir hex a nombre si viene hex
          let colorValue = car.color;
          if (car.color && car.color.startsWith('#')) {
            const found = this.colors.find(c => c.value.toLowerCase() === car.color.toLowerCase());
            colorValue = found?.label || this.colors[0].label;
          }
          
          this.form = {
            brand: car.brand,
            model: car.model,
            year: car.year,
            licensePlate: car.licensePlate,
            color: colorValue || this.colors[0].label
          };
        },
        error: () => this.router.navigate(['/cars'])
      });
    }
  }

  save() {
    const op = this.id
      ? this.cars.update(this.id, this.form)
      : this.cars.create(this.form);
    op.subscribe({
      next: () => {
        this.toast.success(this.id ? 'Auto actualizado' : 'Auto creado');
        this.router.navigate(['/cars']);
      },
      error: () => this.toast.error('No se pudo guardar el auto')
    });
  }
}
