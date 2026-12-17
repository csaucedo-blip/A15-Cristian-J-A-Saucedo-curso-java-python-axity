package com.axity.rentavehiculos.entity;

/**
 * Estados posibles de un vehiculo.
 * Solo los vehiculos DISPONIBLE se pueden rentar.
 */
public enum VehicleStatus {
    DISPONIBLE,
    RENTADO,
    EN_MANTENIMIENTO
}
