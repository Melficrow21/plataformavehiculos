package com.vehiculosrd.vehiculos;

import org.springframework.data.jpa.domain.Specification;

/**
 * Construye la Specification combinada a partir de un VehiculoFiltro,
 * ignorando los campos nulos. Solo se usa para el catalogo publico, asi
 * que siempre fuerza estado = DISPONIBLE.
 */
public final class VehiculoSpecifications {

    private VehiculoSpecifications() {
    }

    public static Specification<Vehiculo> deCatalogoPublico(VehiculoFiltro filtro) {
        return Specification
                .where(conEstado(EstadoVehiculo.DISPONIBLE))
                .and(conMarca(filtro.marca()))
                .and(conModelo(filtro.modelo()))
                .and(conProvincia(filtro.provincia()))
                .and(conCondicion(filtro.condicion()))
                .and(conTransmision(filtro.transmision()))
                .and(conCombustible(filtro.combustible()))
                .and(conAnioMin(filtro.anioMin()))
                .and(conAnioMax(filtro.anioMax()))
                .and(conPrecioMin(filtro.precioMin()))
                .and(conPrecioMax(filtro.precioMax()));
    }

    private static Specification<Vehiculo> conEstado(EstadoVehiculo estado) {
        return (root, query, cb) -> cb.equal(root.get("estado"), estado);
    }

    private static Specification<Vehiculo> conMarca(String marca) {
        if (marca == null || marca.isBlank()) {
            return null;
        }
        return (root, query, cb) -> cb.like(cb.lower(root.get("marca")), "%" + marca.toLowerCase() + "%");
    }

    private static Specification<Vehiculo> conModelo(String modelo) {
        if (modelo == null || modelo.isBlank()) {
            return null;
        }
        return (root, query, cb) -> cb.like(cb.lower(root.get("modelo")), "%" + modelo.toLowerCase() + "%");
    }

    private static Specification<Vehiculo> conProvincia(Provincia provincia) {
        if (provincia == null) {
            return null;
        }
        return (root, query, cb) -> cb.equal(root.get("provincia"), provincia);
    }

    private static Specification<Vehiculo> conCondicion(CondicionVehiculo condicion) {
        if (condicion == null) {
            return null;
        }
        return (root, query, cb) -> cb.equal(root.get("condicion"), condicion);
    }

    private static Specification<Vehiculo> conTransmision(TipoTransmision transmision) {
        if (transmision == null) {
            return null;
        }
        return (root, query, cb) -> cb.equal(root.get("transmision"), transmision);
    }

    private static Specification<Vehiculo> conCombustible(TipoCombustible combustible) {
        if (combustible == null) {
            return null;
        }
        return (root, query, cb) -> cb.equal(root.get("combustible"), combustible);
    }

    private static Specification<Vehiculo> conAnioMin(Integer anioMin) {
        if (anioMin == null) {
            return null;
        }
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("anio"), anioMin);
    }

    private static Specification<Vehiculo> conAnioMax(Integer anioMax) {
        if (anioMax == null) {
            return null;
        }
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("anio"), anioMax);
    }

    private static Specification<Vehiculo> conPrecioMin(java.math.BigDecimal precioMin) {
        if (precioMin == null) {
            return null;
        }
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("precio"), precioMin);
    }

    private static Specification<Vehiculo> conPrecioMax(java.math.BigDecimal precioMax) {
        if (precioMax == null) {
            return null;
        }
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("precio"), precioMax);
    }
}
