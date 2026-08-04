package com.vehiculosrd.vehiculos.dto;

import com.vehiculosrd.vehiculos.CondicionVehiculo;
import com.vehiculosrd.vehiculos.EstadoVehiculo;
import com.vehiculosrd.vehiculos.Provincia;
import com.vehiculosrd.vehiculos.TipoCombustible;
import com.vehiculosrd.vehiculos.TipoTransmision;
import com.vehiculosrd.vehiculos.Vehiculo;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public record VehiculoResponse(
        UUID id,
        String marca,
        String modelo,
        Integer anio,
        Integer kilometraje,
        BigDecimal precio,
        Provincia provincia,
        CondicionVehiculo condicion,
        TipoTransmision transmision,
        TipoCombustible combustible,
        String descripcion,
        EstadoVehiculo estado,
        List<ImagenResponse> imagenes,
        PropietarioResumen propietario,
        Instant fechaCreacion,
        Instant fechaActualizacion
) {
    public static VehiculoResponse desde(Vehiculo v) {
        return new VehiculoResponse(
                v.getId(),
                v.getMarca(),
                v.getModelo(),
                v.getAnio(),
                v.getKilometraje(),
                v.getPrecio(),
                v.getProvincia(),
                v.getCondicion(),
                v.getTransmision(),
                v.getCombustible(),
                v.getDescripcion(),
                v.getEstado(),
                v.getImagenes().stream().map(ImagenResponse::desde).collect(Collectors.toList()),
                PropietarioResumen.desde(v.getUsuario()),
                v.getFechaCreacion(),
                v.getFechaActualizacion()
        );
    }
}
