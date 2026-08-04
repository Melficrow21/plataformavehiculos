package com.vehiculosrd.vehiculos.dto;

import com.vehiculosrd.vehiculos.CondicionVehiculo;
import com.vehiculosrd.vehiculos.Provincia;
import com.vehiculosrd.vehiculos.TipoCombustible;
import com.vehiculosrd.vehiculos.TipoTransmision;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record VehiculoCreateRequest(

        @NotBlank(message = "La marca es obligatoria")
        @Size(max = 60)
        String marca,

        @NotBlank(message = "El modelo es obligatorio")
        @Size(max = 60)
        String modelo,

        @NotNull(message = "El anio es obligatorio")
        @Min(value = 1950, message = "El anio debe ser 1950 o posterior")
        Integer anio,

        @NotNull(message = "El kilometraje es obligatorio")
        @PositiveOrZero(message = "El kilometraje no puede ser negativo")
        Integer kilometraje,

        @NotNull(message = "El precio es obligatorio")
        @Positive(message = "El precio debe ser mayor a 0")
        BigDecimal precio,

        @NotNull(message = "La provincia es obligatoria")
        Provincia provincia,

        @NotNull(message = "La condicion es obligatoria")
        CondicionVehiculo condicion,

        TipoTransmision transmision,

        TipoCombustible combustible,

        @Size(max = 5000, message = "La descripcion no puede superar los 5000 caracteres")
        String descripcion
) {
}
