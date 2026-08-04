package com.vehiculosrd.vehiculos;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SolicitudContactoRepository extends JpaRepository<SolicitudContacto, UUID> {

    List<SolicitudContacto> findByVehiculoIdOrderByFechaCreacionDesc(UUID vehiculoId);
}
