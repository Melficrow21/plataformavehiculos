package com.vehiculosrd.vehiculos;

import java.math.BigDecimal;

/**
 * Filtros opcionales para GET /api/vehiculos. Cualquier campo nulo se
 * ignora en la busqueda.
 */
public record VehiculoFiltro(
        String marca,
        String modelo,
        Provincia provincia,
        CondicionVehiculo condicion,
        TipoTransmision transmision,
        TipoCombustible combustible,
        Integer anioMin,
        Integer anioMax,
        BigDecimal precioMin,
        BigDecimal precioMax
) {
}
