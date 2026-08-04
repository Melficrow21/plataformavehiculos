package com.vehiculosrd.imagenes;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ImagenVehiculoRepository extends JpaRepository<ImagenVehiculo, UUID> {

    List<ImagenVehiculo> findByVehiculoIdOrderByOrdenAsc(UUID vehiculoId);

    void deleteByVehiculoId(UUID vehiculoId);
}
