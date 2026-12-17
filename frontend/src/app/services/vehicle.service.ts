import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Category, Vehicle, VehicleRequest, VehicleStatus } from '../models/models';

@Injectable({ providedIn: 'root' })
export class VehicleService {
  private http = inject(HttpClient);
  private url = `${environment.apiUrl}/vehicles`;

  getAll(status = ''): Observable<Vehicle[]> {
    let params = new HttpParams();
    if (status) {
      params = params.set('status', status);
    }
    return this.http.get<Vehicle[]>(this.url, { params });
  }

  getAvailable(): Observable<Vehicle[]> {
    return this.http.get<Vehicle[]>(`${this.url}/available`);
  }

  create(vehicle: VehicleRequest): Observable<Vehicle> {
    return this.http.post<Vehicle>(this.url, vehicle);
  }

  update(id: number, vehicle: VehicleRequest): Observable<Vehicle> {
    return this.http.put<Vehicle>(`${this.url}/${id}`, vehicle);
  }

  changeStatus(id: number, status: VehicleStatus): Observable<Vehicle> {
    return this.http.patch<Vehicle>(`${this.url}/${id}/status`, { status });
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }

  getCategories(): Observable<Category[]> {
    return this.http.get<Category[]>(`${environment.apiUrl}/categories`);
  }
}
