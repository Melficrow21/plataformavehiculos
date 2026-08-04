package com.vehiculosrd.vehiculos.dto;

import com.vehiculosrd.usuarios.Usuario;

import java.util.UUID;

/**
 * Version publica y reducida del propietario. No expone email ni telefono:
 * para contactarlo, el interesado usa POST /api/vehiculos/{id}/contacto.
 */
public record PropietarioResumen(
        UUID id,
        String nombre
) {
    public static PropietarioResumen desde(Usuario usuario) {
        return new PropietarioResumen(usuario.getId(), usuario.getNombre());
    }
}
