package com.vehiculosrd.auth.dto;

import com.vehiculosrd.usuarios.RolUsuario;
import com.vehiculosrd.usuarios.Usuario;

import java.util.UUID;

public record UsuarioResponse(
        UUID id,
        String nombre,
        String email,
        String telefono,
        RolUsuario rol
) {
    public static UsuarioResponse desde(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getEmail(),
                usuario.getTelefono(),
                usuario.getRol()
        );
    }
}
