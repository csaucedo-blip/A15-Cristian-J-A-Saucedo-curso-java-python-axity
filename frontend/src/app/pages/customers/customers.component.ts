import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { CustomerService } from '../../services/customer.service';
import { Customer } from '../../models/models';
import { getErrorMessage } from '../../services/error.util';

@Component({
  selector: 'app-customers',
  imports: [ReactiveFormsModule],
  templateUrl: './customers.component.html'
})
export class CustomersComponent implements OnInit {
  private fb = inject(FormBuilder);
  private customerService = inject(CustomerService);

  customers = signal<Customer[]>([]);
  editingId = signal<number | null>(null);
  showForm = signal(false);
  message = signal('');
  error = signal('');
  search = '';

  form = this.fb.nonNullable.group({
    fullName: ['', [Validators.required, Validators.maxLength(150)]],
    address: ['', [Validators.required, Validators.maxLength(250)]],
    birthDate: ['', Validators.required],
    phone: ['', [Validators.required, Validators.pattern('^[0-9]{10}$')]]
  });

  ngOnInit(): void {
    this.loadCustomers();
  }

  loadCustomers(): void {
    this.customerService.getAll(this.search).subscribe({
      next: data => this.customers.set(data),
      error: (err: HttpErrorResponse) => this.error.set(getErrorMessage(err))
    });
  }

  onSearch(value: string): void {
    this.search = value;
    this.loadCustomers();
  }

  newCustomer(): void {
    this.form.reset();
    this.editingId.set(null);
    this.showForm.set(true);
    this.clearMessages();
  }

  edit(customer: Customer): void {
    this.form.setValue({
      fullName: customer.fullName,
      address: customer.address,
      birthDate: customer.birthDate,
      phone: customer.phone
    });
    this.editingId.set(customer.id!);
    this.showForm.set(true);
    this.clearMessages();
  }

  cancel(): void {
    this.showForm.set(false);
    this.form.reset();
  }

  save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.error.set('Revisa los campos marcados en rojo');
      return;
    }
    const customer = this.form.getRawValue();
    const id = this.editingId();
    const request = id ? this.customerService.update(id, customer) : this.customerService.create(customer);

    request.subscribe({
      next: () => {
        this.message.set(id ? 'Cliente actualizado' : 'Cliente registrado');
        this.error.set('');
        this.showForm.set(false);
        this.loadCustomers();
      },
      error: (err: HttpErrorResponse) => this.error.set(getErrorMessage(err))
    });
  }

  remove(customer: Customer): void {
    if (!confirm(`¿Eliminar al cliente ${customer.fullName}?`)) {
      return;
    }
    this.customerService.delete(customer.id!).subscribe({
      next: () => {
        this.message.set('Cliente eliminado');
        this.error.set('');
        this.loadCustomers();
      },
      error: (err: HttpErrorResponse) => this.error.set(getErrorMessage(err))
    });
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
