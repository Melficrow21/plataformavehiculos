package com.vehiculosrd.vehiculos;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.UUID;

public interface VehiculoRepository extends JpaRepository<Vehiculo, UUID>, JpaSpecificationExecutor<Vehiculo> {

    Page<Vehiculo> findByEstado(EstadoVehiculo estado, Pageable pageable);

    Page<Vehiculo> findByEstadoAndProvincia(EstadoVehiculo estado, Provincia provincia, Pageable pageable);

    Page<Vehiculo> findByUsuarioId(UUID usuarioId, Pageable pageable);
}
