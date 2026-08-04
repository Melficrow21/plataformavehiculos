package com.vehiculosrd.vehiculos.exception;

import java.util.UUID;

public class VehiculoNoEncontradoException extends RuntimeException {

    public VehiculoNoEncontradoException(UUID id) {
        super("No se encontro el vehiculo con id: " + id);
    }
}
