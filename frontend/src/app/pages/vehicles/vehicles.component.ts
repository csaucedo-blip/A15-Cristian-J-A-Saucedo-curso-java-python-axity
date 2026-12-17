import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { CurrencyPipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { VehicleService } from '../../services/vehicle.service';
import { Category, Vehicle, VehicleRequest, VehicleStatus } from '../../models/models';
import { getErrorMessage } from '../../services/error.util';

@Component({
  selector: 'app-vehicles',
  imports: [ReactiveFormsModule, CurrencyPipe],
  templateUrl: './vehicles.component.html'
})
export class VehiclesComponent implements OnInit {
  private fb = inject(FormBuilder);
  private vehicleService = inject(VehicleService);

  vehicles = signal<Vehicle[]>([]);
  categories = signal<Category[]>([]);
  editingId = signal<number | null>(null);
  showForm = signal(false);
  message = signal('');
  error = signal('');
  statusFilter = '';

  form = this.fb.group({
    plate: ['', [Validators.required, Validators.maxLength(10)]],
    brand: ['', Validators.required],
    model: ['', Validators.required],
    year: [new Date().getFullYear(), [Validators.required, Validators.min(1990)]],
    color: ['', Validators.required],
    dailyRate: [null as number | null, Validators.min(1)],
    categoryId: [null as number | null, Validators.required]
  });

  ngOnInit(): void {
    this.vehicleService.getCategories().subscribe(data => this.categories.set(data));
    this.loadVehicles();
  }

  loadVehicles(): void {
    this.vehicleService.getAll(this.statusFilter).subscribe({
      next: data => this.vehicles.set(data),
      error: (err: HttpErrorResponse) => this.error.set(getErrorMessage(err))
    });
  }

  filter(status: string): void {
    this.statusFilter = status;
    this.loadVehicles();
  }

  newVehicle(): void {
    this.form.reset({ year: new Date().getFullYear() });
    this.editingId.set(null);
    this.showForm.set(true);
    this.clearMessages();
  }

  edit(v: Vehicle): void {
    this.form.setValue({
      plate: v.plate,
      brand: v.brand,
      model: v.model,
      year: v.year,
      color: v.color,
      dailyRate: v.dailyRate,
      categoryId: v.categoryId
    });
    this.editingId.set(v.id);
    this.showForm.set(true);
    this.clearMessages();
  }

  cancel(): void {
    this.showForm.set(false);
  }

  save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.error.set('Revisa los campos marcados en rojo');
      return;
    }
    const data = this.form.getRawValue() as VehicleRequest;
    const id = this.editingId();
    const request = id ? this.vehicleService.update(id, data) : this.vehicleService.create(data);

    request.subscribe({
      next: () => {
        this.message.set(id ? 'Vehiculo actualizado' : 'Vehiculo registrado');
        this.error.set('');
        this.showForm.set(false);
        this.loadVehicles();
      },
      error: (err: HttpErrorResponse) => this.error.set(getErrorMessage(err))
    });
  }

  changeStatus(v: Vehicle, status: VehicleStatus): void {
    this.vehicleService.changeStatus(v.id, status).subscribe({
      next: () => {
        this.message.set(`El vehiculo ${v.plate} ahora esta ${status}`);
        this.error.set('');
        this.loadVehicles();
      },
      error: (err: HttpErrorResponse) => this.error.set(getErrorMessage(err))
    });
  }

  remove(v: Vehicle): void {
    if (!confirm(`¿Eliminar el vehiculo ${v.plate}?`)) {
      return;
    }
    this.vehicleService.delete(v.id).subscribe({
      next: () => {
        this.message.set('Vehiculo eliminado');
        this.error.set('');
        this.loadVehicles();
      },
      error: (err: HttpErrorResponse) => this.error.set(getErrorMessage(err))
    });
  }

  // Cuando eligen categoria se sugiere la tarifa base
  onCategoryChange(): void {
    const category = this.categories().find(c => c.id === Number(this.form.value.categoryId));
    if (category && !this.form.value.dailyRate) {
      this.form.patchValue({ dailyRate: category.baseRate });
    }
  }

  isInvalid(field: string): boolean {
    const control = this.form.get(field);
    return !!control && control.invalid && control.touched;
  }

  private clearMessages(): void {
    this.message.set('');
    this.error.set('');
  }
}
