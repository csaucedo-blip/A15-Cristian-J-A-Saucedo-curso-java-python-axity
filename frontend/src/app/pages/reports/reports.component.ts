import { Component, OnInit, inject, signal } from '@angular/core';
import { CurrencyPipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { ReportService } from '../../services/report.service';
import { AvailabilityReport, Rental, RentalsReport } from '../../models/models';
import { getErrorMessage } from '../../services/error.util';

@Component({
  selector: 'app-reports',
  imports: [CurrencyPipe],
  templateUrl: './reports.component.html'
})
export class ReportsComponent implements OnInit {
  private reportService = inject(ReportService);

  tab = signal<'rentas' | 'activas' | 'disponibilidad'>('rentas');
  rentalsReport = signal<RentalsReport | null>(null);
  activeRentals = signal<Rental[]>([]);
  availability = signal<AvailabilityReport | null>(null);
  error = signal('');

  ngOnInit(): void {
    this.loadRentals('', '');
  }

  showTab(tab: 'rentas' | 'activas' | 'disponibilidad'): void {
    this.tab.set(tab);
    this.error.set('');
    if (tab === 'activas') {
      this.reportService.getActiveRentals().subscribe({
        next: data => this.activeRentals.set(data),
        error: (err: HttpErrorResponse) => this.error.set(getErrorMessage(err))
      });
    } else if (tab === 'disponibilidad') {
      this.reportService.getAvailability().subscribe({
        next: data => this.availability.set(data),
        error: (err: HttpErrorResponse) => this.error.set(getErrorMessage(err))
      });
    } else {
      this.loadRentals('', '');
    }
  }

  loadRentals(from: string, to: string): void {
    if ((from && !to) || (!from && to)) {
      this.error.set('Selecciona las dos fechas para filtrar');
      return;
    }
    this.error.set('');
    this.reportService.getRentals(from, to).subscribe({
      next: data => this.rentalsReport.set(data),
      error: (err: HttpErrorResponse) => this.error.set(getErrorMessage(err))
    });
  }
}
