import { HttpErrorResponse } from '@angular/common/http';

// Saca un mensaje entendible del error que regresa el backend
export function getErrorMessage(err: HttpErrorResponse): string {
  if (err.status === 0) {
    return 'No se pudo conectar con el servidor. Revisa que el backend este corriendo.';
  }
  const body = err.error;
  if (body?.details?.length) {
    return body.message + ': ' + body.details.join(', ');
  }
  return body?.message ?? 'Ocurrio un error inesperado';
}

// Fecha de hoy en formato yyyy-MM-dd (para los input type=date)
export function today(): string {
  const d = new Date();
  const month = String(d.getMonth() + 1).padStart(2, '0');
  const day = String(d.getDate()).padStart(2, '0');
  return `${d.getFullYear()}-${month}-${day}`;
}
