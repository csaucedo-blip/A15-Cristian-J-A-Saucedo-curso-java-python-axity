import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Rental, RentalRequest, ReturnRequest } from '../models/models';

@Injectable({ providedIn: 'root' })
export class RentalService {
  private http = inject(HttpClient);
  private url = `${environment.apiUrl}/rentals`;

  getAll(status = ''): Observable<Rental[]> {
    let params = new HttpParams();
    if (status) {
      params = params.set('status', status);
    }
    return this.http.get<Rental[]>(this.url, { params });
  }

  create(rental: RentalRequest): Observable<Rental> {
    return this.http.post<Rental>(this.url, rental);
  }

  registerReturn(id: number, data: ReturnRequest): Observable<Rental> {
    return this.http.post<Rental>(`${this.url}/${id}/return`, data);
  }
}
