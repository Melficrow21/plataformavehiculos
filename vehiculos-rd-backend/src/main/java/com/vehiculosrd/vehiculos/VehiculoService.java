package com.vehiculosrd.vehiculos;

import com.vehiculosrd.usuarios.Usuario;
import com.vehiculosrd.usuarios.UsuarioRepository;
import com.vehiculosrd.vehiculos.dto.VehiculoCreateRequest;
import com.vehiculosrd.vehiculos.dto.VehiculoResponse;
import com.vehiculosrd.vehiculos.dto.VehiculoUpdateRequest;
import com.vehiculosrd.vehiculos.exception.AccesoDenegadoException;
import com.vehiculosrd.vehiculos.exception.EstadoNoPermitidoException;
import com.vehiculosrd.vehiculos.exception.VehiculoNoEncontradoException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumSet;
import java.util.Set;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class VehiculoService {

    // Estados que el DUENO puede asignar el mismo desde PUT /api/vehiculos/{id}.
    // PENDIENTE_REVISION y RECHAZADO son exclusivos del panel de moderacion.
    private static final Set<EstadoVehiculo> ESTADOS_PERMITIDOS_PARA_DUENO =
            EnumSet.of(EstadoVehiculo.DISPONIBLE, EstadoVehiculo.PAUSADO, EstadoVehiculo.VENDIDO);

    private final VehiculoRepository vehiculoRepository;
    private final UsuarioRepository usuarioRepository;

    public VehiculoService(VehiculoRepository vehiculoRepository, UsuarioRepository usuarioRepository) {
        this.vehiculoRepository = vehiculoRepository;
        this.usuarioRepository = usuarioRepository;
    }

public Page<VehiculoResponse> listar(VehiculoFiltro filtro, Pageable pageable) {
    return vehiculoRepository
            .findAll(VehiculoSpecifications.deCatalogoPublico(filtro), pageable)
            .map(VehiculoResponse::desde);
}

public Page<VehiculoResponse> listarMios(UserDetails principal, Pageable pageable) {
    Usuario usuario = resolverUsuarioActual(principal);

    return vehiculoRepository.findByUsuarioId(usuario.getId(), pageable)
            .map(VehiculoResponse::desde);
}

    /**
     * El detalle es publico solo si el vehiculo esta DISPONIBLE. Si esta en
     * otro estado (pendiente, pausado, vendido, rechazado), solo el dueno o
     * un admin pueden verlo; para cualquier otro caso respondemos "no
     * encontrado" en vez de "prohibido", para no revelar que el recurso
     * existe.
     */
    public VehiculoResponse obtenerDetalle(UUID id, UserDetails principal) {
        Vehiculo vehiculo = buscarOFallar(id);

        boolean esPublico = vehiculo.getEstado() == EstadoVehiculo.DISPONIBLE;
        boolean puedeVerlo = esPublico || esDuenoOAdmin(vehiculo, principal);

        if (!puedeVerlo) {
            throw new VehiculoNoEncontradoException(id);
        }

        return VehiculoResponse.desde(vehiculo);
    }

    @Transactional
    public VehiculoResponse crear(VehiculoCreateRequest request, UserDetails principal) {
        Usuario duenio = resolverUsuarioActual(principal);

        Vehiculo vehiculo = Vehiculo.builder()
                .usuario(duenio)
                .marca(request.marca())
                .modelo(request.modelo())
                .anio(request.anio())
                .kilometraje(request.kilometraje())
                .precio(request.precio())
                .provincia(request.provincia())
                .condicion(request.condicion())
                .transmision(request.transmision())
                .combustible(request.combustible())
                .descripcion(request.descripcion())
                .estado(EstadoVehiculo.PENDIENTE_REVISION)
                .build();

        vehiculoRepository.save(vehiculo);
        return VehiculoResponse.desde(vehiculo);
    }

    @Transactional
    public VehiculoResponse actualizar(UUID id, VehiculoUpdateRequest request, UserDetails principal) {
        Vehiculo vehiculo = buscarOFallar(id);

        if (!esDuenoOAdmin(vehiculo, principal)) {
            throw new AccesoDenegadoException("No tienes permiso para modificar esta publicacion");
        }

        vehiculo.setMarca(request.marca());
        vehiculo.setModelo(request.modelo());
        vehiculo.setAnio(request.anio());
        vehiculo.setKilometraje(request.kilometraje());
        vehiculo.setPrecio(request.precio());
        vehiculo.setProvincia(request.provincia());
        vehiculo.setCondicion(request.condicion());
        vehiculo.setTransmision(request.transmision());
        vehiculo.setCombustible(request.combustible());
        vehiculo.setDescripcion(request.descripcion());

        if (request.estado() != null) {
            aplicarCambioDeEstado(vehiculo, request.estado(), principal);
        }

        return VehiculoResponse.desde(vehiculo);
    }

    @Transactional
    public void eliminar(UUID id, UserDetails principal) {
        Vehiculo vehiculo = buscarOFallar(id);

        if (!esDuenoOAdmin(vehiculo, principal)) {
            throw new AccesoDenegadoException("No tienes permiso para eliminar esta publicacion");
        }

        vehiculoRepository.delete(vehiculo);
    }

    private void aplicarCambioDeEstado(Vehiculo vehiculo, EstadoVehiculo nuevoEstado, UserDetails principal) {
        boolean esAdmin = esAdmin(principal);

        if (!esAdmin && !ESTADOS_PERMITIDOS_PARA_DUENO.contains(nuevoEstado)) {
            throw new EstadoNoPermitidoException(
                    "No puedes asignar el estado " + nuevoEstado +
                            " directamente; ese cambio lo hace el equipo de moderacion");
        }

        vehiculo.setEstado(nuevoEstado);
    }

    private Vehiculo buscarOFallar(UUID id) {
        return vehiculoRepository.findById(id)
                .orElseThrow(() -> new VehiculoNoEncontradoException(id));
    }

    private Usuario resolverUsuarioActual(UserDetails principal) {
        // No deberia pasar: estos metodos solo se llaman desde endpoints que
        // ya exigen autenticacion en SecurityConfig.
        if (principal == null) {
            throw new AccesoDenegadoException("Se requiere autenticacion");
        }
        return usuarioRepository.findByEmail(principal.getUsername())
                .orElseThrow(() -> new AccesoDenegadoException("Usuario autenticado no encontrado"));
    }

    private boolean esDuenoOAdmin(Vehiculo vehiculo, UserDetails principal) {
        if (principal == null) {
            return false;
        }
        if (esAdmin(principal)) {
            return true;
        }
        Usuario usuarioActual = resolverUsuarioActual(principal);
        return vehiculo.getUsuario().getId().equals(usuarioActual.getId());
    }

    private boolean esAdmin(UserDetails principal) {
        if (principal == null) {
            return false;
        }
        return principal.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_ADMIN"::equals);
    }
}
