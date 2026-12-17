import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { CurrencyPipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { RentalService } from '../../services/rental.service';
import { CustomerService } from '../../services/customer.service';
import { VehicleService } from '../../services/vehicle.service';
import { Customer, Rental, RentalRequest, ReturnRequest, Vehicle } from '../../models/models';
import { getErrorMessage, today } from '../../services/error.util';

@Component({
  selector: 'app-rentals',
  imports: [ReactiveFormsModule, CurrencyPipe],
  templateUrl: './rentals.component.html'
})
export class RentalsComponent implements OnInit {
  private fb = inject(FormBuilder);
  private rentalService = inject(RentalService);
  private customerService = inject(CustomerService);
  private vehicleService = inject(VehicleService);

  rentals = signal<Rental[]>([]);
  customers = signal<Customer[]>([]);
  availableVehicles = signal<Vehicle[]>([]);
  selectedVehicle = signal<Vehicle | null>(null);
  estimatedTotal = signal(0);
  showForm = signal(false);
  returning = signal<Rental | null>(null);
  message = signal('');
  error = signal('');
  statusFilter = 'ACTIVA';
  minDate = today();

  rentalForm = this.fb.group({
    customerId: [null as number | null, Validators.required],
    vehicleId: [null as number | null, Validators.required],
    startDate: [today(), Validators.required],
    endDate: ['', Validators.required]
  });

  returnForm = this.fb.nonNullable.group({
    returnDate: [today(), Validators.required],
    vehicleStatus: ['DISPONIBLE', Validators.required],
    notes: ['', Validators.maxLength(300)]
  });

  ngOnInit(): void {
    this.loadRentals();
  }

  loadRentals(): void {
    this.rentalService.getAll(this.statusFilter).subscribe({
      next: data => this.rentals.set(data),
      error: (err: HttpErrorResponse) => this.error.set(getErrorMessage(err))
    });
  }

  filter(status: string): void {
    this.statusFilter = status;
    this.loadRentals();
  }

  newRental(): void {
    this.clearMessages();
    this.returning.set(null);
    this.rentalForm.reset({ startDate: today() });
    this.selectedVehicle.set(null);
    this.estimatedTotal.set(0);
    // Se cargan clientes y vehiculos disponibles en ese momento
    this.customerService.getAll().subscribe(data => this.customers.set(data));
    this.vehicleService.getAvailable().subscribe(data => this.availableVehicles.set(data));
    this.showForm.set(true);
  }

  onVehicleChange(): void {
    const id = Number(this.rentalForm.value.vehicleId);
    this.selectedVehicle.set(this.availableVehicles().find(v => v.id === id) ?? null);
    this.calculateEstimate();
  }

  // Calcula el total estimado: dias x tarifa (minimo 1 dia)
  calculateEstimate(): void {
    const vehicle = this.selectedVehicle();
    const { startDate, endDate } = this.rentalForm.value;
    if (!vehicle || !startDate || !endDate) {
      this.estimatedTotal.set(0);
      return;
    }
    const days = this.daysBetween(startDate, endDate);
    this.estimatedTotal.set(days >= 0 ? Math.max(days, 1) * vehicle.dailyRate : 0);
  }

  saveRental(): void {
    if (this.rentalForm.invalid) {
      this.rentalForm.markAllAsTouched();
      this.error.set('Selecciona cliente, vehiculo y fechas');
      return;
    }
    const data = this.rentalForm.getRawValue() as RentalRequest;
    this.rentalService.create(data).subscribe({
      next: rental => {
        this.message.set(`Renta #${rental.id} registrada. Total estimado: $${rental.estimatedTotal}`);
        this.error.set('');
        this.showForm.set(false);
        this.loadRentals();
      },
      error: (err: HttpErrorResponse) => this.error.set(getErrorMessage(err))
    });
  }

  openReturn(rental: Rental): void {
    this.clearMessages();
    this.showForm.set(false);
    this.returnForm.reset({ returnDate: today(), vehicleStatus: 'DISPONIBLE', notes: '' });
    this.returning.set(rental);
  }

  saveReturn(): void {
    const rental = this.returning();
    if (!rental || this.returnForm.invalid) {
      return;
    }
    const data = this.returnForm.getRawValue() as ReturnRequest;
    this.rentalService.registerReturn(rental.id, data).subscribe({
      next: result => {
        this.message.set(`Devolucion registrada. Total final: $${result.finalTotal}. El vehiculo quedo ${result.vehicleStatusEnd}`);
        this.error.set('');
        this.returning.set(null);
        this.loadRentals();
      },
      error: (err: HttpErrorResponse) => this.error.set(getErrorMessage(err))
    });
  }

  cancel(): void {
    this.showForm.set(false);
    this.returning.set(null);
  }

  private daysBetween(start: string, end: string): number {
    const ms = new Date(end).getTime() - new Date(start).getTime();
    return Math.round(ms / (1000 * 60 * 60 * 24));
  }

  private clearMessages(): void {
    this.message.set('');
    this.error.set('');
  }
}
