import { Component, OnInit, computed, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Cars, CarDto } from '../../core/services/cars';
import { AdminService } from '../../core/services/admin';
import { AuthSessionService } from '../../core/services/auth-session';

interface ChartData {
  label: string;
  value: number;
}

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css'
})
export class Dashboard implements OnInit {
  loading = signal(true);
  cars = signal<CarDto[]>([]);
  totalUsers = signal(0);

  total = computed(() => this.cars().length);
  totalBrands = computed(() => new Set(this.cars().map(c => c.brand)).size);
  totalModels = computed(() => new Set(this.cars().map(c => `${c.brand}:${c.model}`)).size);
  avgYear = computed(() => {
    const list = this.cars();
    if (!list.length) return 0;
    const sum = list.reduce((acc, c) => acc + (Number(c.year) || 0), 0);
    return Math.round(sum / list.length);
  });

  // Gráfica de autos por marca
  carsByBrand = computed(() => {
    const brandCounts = new Map<string, number>();
    this.cars().forEach(car => {
      brandCounts.set(car.brand, (brandCounts.get(car.brand) || 0) + 1);
    });
    return Array.from(brandCounts.entries())
      .map(([label, value]) => ({ label, value }))
      .sort((a, b) => b.value - a.value)
      .slice(0, 5); // Top 5 marcas
  });

  // Gráfica de autos por color
  carsByColor = computed(() => {
    const colorCounts = new Map<string, number>();
    this.cars().forEach(car => {
      const colorName = car.color || 'Desconocido';
      colorCounts.set(colorName, (colorCounts.get(colorName) || 0) + 1);
    });
    return Array.from(colorCounts.entries())
      .map(([label, value]) => ({ label, value }))
      .sort((a, b) => b.value - a.value);
  });

  // Gráfica de autos por año (últimos 5 años)
  carsByYear = computed(() => {
    const currentYear = new Date().getFullYear();
    const yearCounts = new Map<number, number>();
    
    // Inicializar últimos 5 años
    for (let i = 0; i < 5; i++) {
      yearCounts.set(currentYear - i, 0);
    }
    
    this.cars().forEach(car => {
      const year = car.year;
      if (year >= currentYear - 4 && year <= currentYear) {
        yearCounts.set(year, (yearCounts.get(year) || 0) + 1);
      }
    });
    
    return Array.from(yearCounts.entries())
      .sort((a, b) => a[0] - b[0])
      .map(([label, value]) => ({ label: label.toString(), value }));
  });

  // Gráfica de autos creados por mes (últimos 6 meses)
  carsByMonth = computed(() => {
    const months: ChartData[] = [];
    const now = new Date();
    const monthNames = ['Ene', 'Feb', 'Mar', 'Abr', 'May', 'Jun', 'Jul', 'Ago', 'Sep', 'Oct', 'Nov', 'Dic'];
    
    for (let i = 5; i >= 0; i--) {
      const date = new Date(now.getFullYear(), now.getMonth() - i, 1);
      const monthKey = `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}`;
      const label = `${monthNames[date.getMonth()]} ${date.getFullYear()}`;
      
      let count = 0;
      this.cars().forEach(car => {
        // Manejar casos donde createdAt puede ser null o undefined
        if (car.createdAt) {
          try {
            const carDate = new Date(car.createdAt);
            if (!isNaN(carDate.getTime())) {
              // Comparar año y mes
              const carYear = carDate.getFullYear();
              const carMonth = carDate.getMonth() + 1; // getMonth() devuelve 0-11
              const targetYear = date.getFullYear();
              const targetMonth = date.getMonth() + 1;
              
              if (carYear === targetYear && carMonth === targetMonth) {
                count++;
              }
            }
          } catch (e) {
            // Ignorar errores de parsing de fecha
          }
        }
      });
      
      months.push({ label, value: count });
    }
    
    return months;
  });

  maxBrandValue = computed(() => Math.max(...this.carsByBrand().map(d => d.value), 1));
  maxColorValue = computed(() => Math.max(...this.carsByColor().map(d => d.value), 1));
  maxYearValue = computed(() => Math.max(...this.carsByYear().map(d => d.value), 1));
  maxMonthValue = computed(() => Math.max(...this.carsByMonth().map(d => d.value), 1));

  constructor(
    private carsApi: Cars,
    private adminService: AdminService,
    public session: AuthSessionService
  ) {}

  getBarColor(index: number): string {
    const colors = [
      'linear-gradient(180deg, #3b82f6 0%, #2563eb 100%)', // blue
      'linear-gradient(180deg, #10b981 0%, #059669 100%)', // green
      'linear-gradient(180deg, #f59e0b 0%, #d97706 100%)', // amber
      'linear-gradient(180deg, #8b5cf6 0%, #7c3aed 100%)', // purple
      'linear-gradient(180deg, #ef4444 0%, #dc2626 100%)', // red
      'linear-gradient(180deg, #06b6d4 0%, #0891b2 100%)', // cyan
      'linear-gradient(180deg, #f97316 0%, #ea580c 100%)', // orange
    ];
    return colors[index % colors.length];
  }

  getColorHex(colorName: string): string {
    const colorMap: { [key: string]: string } = {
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
    return colorMap[colorName] || '#6b7280';
  }

  getBarHeight(value: number, max: number): number {
    if (max === 0) return 0;
    return Math.max((value / max) * 100, 5); // Mínimo 5% para visibilidad
  }

  ngOnInit(): void {
    this.carsApi.list().subscribe({
      next: data => {
        this.cars.set(data || []);
        this.loading.set(false);
        
        // Si es admin, cargar estadísticas de usuarios
        if (this.session.isCurrentUserAdmin) {
          this.adminService.listUsers().subscribe({
            next: users => {
              this.totalUsers.set(users.length);
            },
            error: () => {}
          });
        }
      },
      error: () => {
        this.cars.set([]);
        this.loading.set(false);
      }
    });
  }
}


