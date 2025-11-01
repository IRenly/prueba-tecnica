import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';

@Injectable({
  providedIn: 'root',
})
export class Cars {
  private readonly baseUrl = `${environment.apiBaseUrl}`;

  constructor(private http: HttpClient) {}

  list() {
    return this.http.get<CarDto[]>(`${this.baseUrl}/cars`);
  }

  getById(id: number) {
    return this.http.get<CarDto>(`${this.baseUrl}/cars/${id}`);
  }

  create(payload: CarUpsertDto) {
    return this.http.post<CarDto>(`${this.baseUrl}/cars`, payload);
  }

  update(id: number, payload: CarUpsertDto) {
    return this.http.put<CarDto>(`${this.baseUrl}/cars/${id}`, payload);
  }

  delete(id: number) {
    return this.http.delete<void>(`${this.baseUrl}/cars/${id}`);
  }
}

export interface CarDto {
  id: number;
  brand: string;
  model: string;
  year: number;
  licensePlate: string;
  color: string;
  userId?: number; // Opcional: solo presente si es admin
  createdAt?: string; // Opcional: fecha de creación
}

export interface CarUpsertDto {
  brand: string;
  model: string;
  year: number;
  licensePlate: string;
  color: string;
}
