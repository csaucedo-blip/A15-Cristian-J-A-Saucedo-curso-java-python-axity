import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { AuthService } from '../../services/auth.service';
import { getErrorMessage } from '../../services/error.util';

@Component({
  selector: 'app-login',
  imports: [ReactiveFormsModule],
  templateUrl: './login.component.html'
})
export class LoginComponent {
  private fb = inject(FormBuilder);
  private authService = inject(AuthService);
  private router = inject(Router);

  error = signal('');
  loading = signal(false);

  form = this.fb.nonNullable.group({
    employeeNumber: ['', Validators.required],
    password: ['', Validators.required]
  });

  login(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.error.set('Captura tu numero de empleado y contraseña');
      return;
    }
    this.loading.set(true);
    this.error.set('');
    const { employeeNumber, password } = this.form.getRawValue();

    this.authService.login(employeeNumber, password).subscribe({
      next: () => {
        this.loading.set(false);
        this.router.navigate(['/rentas']);
      },
      error: (err: HttpErrorResponse) => {
        this.loading.set(false);
        this.error.set(getErrorMessage(err));
      }
    });
  }
}
