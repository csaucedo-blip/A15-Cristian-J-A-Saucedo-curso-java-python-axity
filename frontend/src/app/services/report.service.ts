import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { AvailabilityReport, Rental, RentalsReport } from '../models/models';

@Injectable({ providedIn: 'root' })
export class ReportService {
  private http = inject(HttpClient);
  private url = `${environment.apiUrl}/reports`;

  getRentals(from = '', to = ''): Observable<RentalsReport> {
    let params = new HttpParams();
    if (from && to) {
      params = params.set('from', from).set('to', to);
    }
    return this.http.get<RentalsReport>(`${this.url}/rentals`, { params });
  }

  getActiveRentals(): Observable<Rental[]> {
    return this.http.get<Rental[]>(`${this.url}/active-rentals`);
  }

  getAvailability(): Observable<AvailabilityReport> {
    return this.http.get<AvailabilityReport>(`${this.url}/availability`);
  }
}
