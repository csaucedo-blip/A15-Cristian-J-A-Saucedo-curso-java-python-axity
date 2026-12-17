// Interfaces que representan lo que regresa el backend

export interface LoginResponse {
  token: string;
  employeeNumber: string;
  fullName: string;
  role: string;
}

export interface Customer {
  id?: number;
  fullName: string;
  address: string;
  birthDate: string;
  phone: string;
}

export interface Category {
  id: number;
  name: string;
  description: string;
  baseRate: number;
}

export type VehicleStatus = 'DISPONIBLE' | 'RENTADO' | 'EN_MANTENIMIENTO';

export interface Vehicle {
  id: number;
  plate: string;
  brand: string;
  model: string;
  year: number;
  color: string;
  dailyRate: number;
  status: VehicleStatus;
  categoryId: number;
  categoryName: string;
}

export interface VehicleRequest {
  plate: string;
  brand: string;
  model: string;
  year: number;
  color: string;
  dailyRate: number | null;
  categoryId: number;
}

export interface Rental {
  id: number;
  customerId: number;
  customerName: string;
  vehicleId: number;
  vehicleDescription: string;
  plate: string;
  employeeNumber: string;
  startDate: string;
  endDate: string;
  dailyRate: number;
  estimatedTotal: number;
  status: 'ACTIVA' | 'FINALIZADA';
  vehicleStatusStart: string;
  returnDate: string | null;
  vehicleStatusEnd: string | null;
  finalTotal: number | null;
  returnNotes: string | null;
}

export interface RentalRequest {
  customerId: number;
  vehicleId: number;
  startDate: string;
  endDate: string;
}

export interface ReturnRequest {
  returnDate: string;
  vehicleStatus: VehicleStatus;
  notes: string;
}

export interface RentalsReport {
  totalRentals: number;
  activeRentals: number;
  finishedRentals: number;
  totalIncome: number;
  rentals: Rental[];
}

export interface AvailabilityReport {
  totalVehicles: number;
  available: number;
  rented: number;
  inMaintenance: number;
  availableVehicles: Vehicle[];
}

export interface ApiError {
  status: number;
  message: string;
  details?: string[];
}
