package com.enroque.pedido.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

import com.enroque.catalogo.model.Comision;
import com.enroque.catalogo.service.CatalogoService;
import com.enroque.convocatoria.model.Convocatoria;
import com.enroque.convocatoria.service.ConvocatoriaService;
import com.enroque.error.DatosInvalidosException;
import com.enroque.error.NoEncontradoException;
import com.enroque.error.ReglaDeNegocioException;
import com.enroque.error.SinPermisoException;
import com.enroque.pedido.dto.CrearPedidoRequest;
import com.enroque.pedido.dto.PedidoResponse;
import com.enroque.pedido.model.EstadoPedido;
import com.enroque.pedido.model.EstadoPrioridad;
import com.enroque.pedido.model.Motivo;
import com.enroque.pedido.model.Pedido;
import com.enroque.pedido.repository.PedidoRepository;
import com.enroque.usuario.model.Usuario;
import com.enroque.usuario.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final UsuarioService usuarioService;
    private final CatalogoService catalogoService;
    private final ConvocatoriaService convocatoriaService;
    private final Clock reloj;

    @Transactional
    public PedidoResponse crear(Long estudianteId, CrearPedidoRequest request) {
        LocalDateTime ahora = LocalDateTime.now(reloj);
        Usuario estudiante = usuarioService.buscarEstudiante(estudianteId);
        Convocatoria convocatoria = convocatoriaService.buscarAbierta()
                .orElseThrow(() -> new ReglaDeNegocioException("No hay una convocatoria abierta"));
        validarQueAceptePedidos(convocatoria, ahora);

        Comision actual = catalogoService.buscarComision(request.comisionActualId());
        Comision primera = catalogoService.buscarComision(request.primeraOpcionId());
        Comision segunda = catalogoService.buscarComision(request.segundaOpcionId());
        validarOpcion(actual, primera, "primera");
        validarOpcion(actual, segunda, "segunda");

        String comentario = normalizar(request.comentario());
        validarComentario(request.motivo(), comentario);

        if (pedidoRepository.existsByEstudianteIdAndConvocatoriaIdAndComisionActualMateriaIdAndEstadoNot(
                estudianteId, convocatoria.getId(), actual.getMateria().getId(), EstadoPedido.CANCELADO)) {
            throw new ReglaDeNegocioException("Ya tenés un pedido activo para esta materia");
        }

        Pedido pedido = Pedido.builder()
                .convocatoria(convocatoria)
                .estudiante(estudiante)
                .comisionActual(actual)
                .primeraOpcion(primera)
                .segundaOpcion(segunda)
                .estado(EstadoPedido.PENDIENTE)
                .motivo(request.motivo())
                .comentario(comentario)
                .estadoPrioridad(request.motivo() == Motivo.NINGUNO
                        ? EstadoPrioridad.NO_PIDE
                        : EstadoPrioridad.PENDIENTE)
                .fechaCreacion(ahora)
                .build();
        return PedidoResponse.desde(pedidoRepository.save(pedido));
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> listarMios(Long estudianteId) {
        usuarioService.buscarEstudiante(estudianteId);
        return pedidoRepository.findByEstudianteIdOrderByFechaCreacionDesc(estudianteId).stream()
                .map(PedidoResponse::desde)
                .toList();
    }

    @Transactional
    public PedidoResponse cancelar(Long estudianteId, Long pedidoId) {
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new NoEncontradoException("No existe el pedido " + pedidoId));
        if (!pedido.getEstudiante().getId().equals(estudianteId)) {
            throw new SinPermisoException("Solo podés cancelar tus propios pedidos");
        }
        validarQueAceptePedidos(pedido.getConvocatoria(), LocalDateTime.now(reloj));
        pedido.cancelar();
        return PedidoResponse.desde(pedido);
    }

    private void validarQueAceptePedidos(Convocatoria convocatoria, LocalDateTime ahora) {
        if (!convocatoria.aceptaPedidos(ahora)) {
            throw new ReglaDeNegocioException("La convocatoria ya no acepta cambios en los pedidos");
        }
    }

    private void validarOpcion(Comision actual, Comision opcion, String nombre) {
        if (!opcion.getMateria().getId().equals(actual.getMateria().getId())) {
            throw new DatosInvalidosException("La " + nombre + " opción tiene que ser de la misma materia");
        }
        if (opcion.getId().equals(actual.getId())) {
            throw new DatosInvalidosException("La " + nombre + " opción tiene que ser distinta de tu comisión actual");
        }
    }

    private void validarComentario(Motivo motivo, String comentario) {
        if (motivo == Motivo.OTRO && comentario == null) {
            throw new DatosInvalidosException("Si el motivo es OTRO, tenés que explicarlo en el comentario");
        }
        if (motivo == Motivo.NINGUNO && comentario != null) {
            throw new DatosInvalidosException("Si no hay un motivo, el comentario tiene que quedar vacío");
        }
    }

    /** Un comentario vacío o con solo espacios es lo mismo que no tener comentario. */
    private String normalizar(String comentario) {
        return comentario == null || comentario.isBlank() ? null : comentario.strip();
    }
}
