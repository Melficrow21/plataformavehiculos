package com.vehiculosrd.vehiculos;

/**
 * Ciclo de vida de una publicacion de vehiculo.
 *
 * PENDIENTE_REVISION -> DISPONIBLE  (admin aprueba)
 * PENDIENTE_REVISION -> RECHAZADO   (admin rechaza)
 * DISPONIBLE         -> PAUSADO     (dueno pausa temporalmente)
 * DISPONIBLE         -> VENDIDO     (dueno marca como vendido)
 * PAUSADO            -> DISPONIBLE  (dueno reactiva)
 */
public enum EstadoVehiculo {
    PENDIENTE_REVISION,
    DISPONIBLE,
    PAUSADO,
    VENDIDO,
    RECHAZADO
}
