package com.vehiculosrd.vehiculos.dto;

import com.vehiculosrd.imagenes.ImagenVehiculo;

import java.util.UUID;

public record ImagenResponse(
        UUID id,
        String url,
        Integer orden
) {
    public static ImagenResponse desde(ImagenVehiculo imagen) {
        return new ImagenResponse(imagen.getId(), imagen.getUrl(), imagen.getOrden());
    }
}
