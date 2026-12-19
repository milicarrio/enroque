package com.enroque.pedido;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

import com.enroque.catalogo.model.Comision;
import com.enroque.catalogo.model.Materia;
import com.enroque.catalogo.model.Turno;
import com.enroque.catalogo.service.CatalogoService;
import com.enroque.convocatoria.model.Convocatoria;
import com.enroque.convocatoria.model.EstadoConvocatoria;
import com.enroque.convocatoria.service.ConvocatoriaService;
import com.enroque.error.DatosInvalidosException;
import com.enroque.error.NoEncontradoException;
import com.enroque.error.ReglaDeNegocioException;
import com.enroque.error.SinPermisoException;
import com.enroque.pedido.dto.CrearPedidoRequest;
import com.enroque.pedido.model.EstadoPedido;
import com.enroque.pedido.model.EstadoPrioridad;
import com.enroque.pedido.model.Motivo;
import com.enroque.pedido.model.Pedido;
import com.enroque.pedido.repository.PedidoRepository;
import com.enroque.pedido.service.PedidoService;
import com.enroque.usuario.model.Rol;
import com.enroque.usuario.model.Usuario;
import com.enroque.usuario.service.UsuarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class PedidoServiceTest {

    private static final LocalDateTime AHORA = LocalDateTime.of(2027, 3, 1, 12, 0);
    private static final Long ANA = 1L;
    private static final Long BRUNO = 2L;
    private static final Long CONVOCATORIA = 50L;
    private static final Long PEDIDO = 100L;

    private final PedidoRepository repository = mock(PedidoRepository.class);
    private final UsuarioService usuarioService = mock(UsuarioService.class);
    private final CatalogoService catalogoService = mock(CatalogoService.class);
    private final ConvocatoriaService convocatoriaService = mock(ConvocatoriaService.class);
    private final Clock reloj = Clock.fixed(AHORA.toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
    private final PedidoService service = new PedidoService(
            repository, usuarioService, catalogoService, convocatoriaService, reloj);

    private final Usuario ana = Usuario.builder().id(ANA).nombre("Ana").rol(Rol.ESTUDIANTE).build();
    private final Materia analisis = Materia.builder().id(1L).nombre("Análisis Matemático I").anio(1).build();
    private final Materia fisica = Materia.builder().id(2L).nombre("Física II").anio(2).build();
    private final Comision c1k1 = comision(11L, analisis, "1K1");
    private final Comision c1k2 = comision(12L, analisis, "1K2");
    private final Comision c1k3 = comision(13L, analisis, "1K3");
    private final Comision c2k1 = comision(21L, fisica, "2K1");

    @BeforeEach
    void prepararUnCasoValido() {
        when(usuarioService.buscarEstudiante(ANA)).thenReturn(ana);
        for (Comision comision : new Comision[] {c1k1, c1k2, c1k3, c2k1}) {
            when(catalogoService.buscarComision(comision.getId())).thenReturn(comision);
        }
        when(convocatoriaService.buscarAbierta()).thenReturn(Optional.of(convocatoriaAbierta()));
        when(repository.save(any())).thenAnswer(llamada -> llamada.getArgument(0));
    }

    // --- Crear ---

    @Test
    void creaUnPedidoPendiente() {
        var creado = service.crear(ANA, request(c1k1, c1k3, c1k2));

        assertThat(creado.estado()).isEqualTo(EstadoPedido.PENDIENTE);
        assertThat(creado.materia().nombre()).isEqualTo("Análisis Matemático I");
        assertThat(creado.comisionActual().codigo()).isEqualTo("1K1");
        assertThat(creado.primeraOpcion().codigo()).isEqualTo("1K3");
        assertThat(creado.segundaOpcion().codigo()).isEqualTo("1K2");
        assertThat(creado.fechaCreacion()).isEqualTo(AHORA);
    }

    @Test
    void laSegundaOpcionPuedeRepetirLaPrimera() {
        var creado = service.crear(ANA, request(c1k1, c1k3, c1k3));

        assertThat(creado.segundaOpcion()).isEqualTo(creado.primeraOpcion());
    }

    @Test
    void lasOpcionesTienenQueSerDeLaMismaMateria() {
        assertDatosInvalidos(request(c1k1, c2k1, c1k2));
        assertDatosInvalidos(request(c1k1, c1k2, c2k1));
    }

    @Test
    void lasOpcionesTienenQueSerDistintasDeLaActual() {
        assertDatosInvalidos(request(c1k1, c1k1, c1k2));
        assertDatosInvalidos(request(c1k1, c1k2, c1k1));
    }

    @Test
    void noCreaUnSegundoPedidoActivoParaLaMismaMateria() {
        when(repository.existsByEstudianteIdAndConvocatoriaIdAndComisionActualMateriaIdAndEstadoNot(
                ANA, CONVOCATORIA, analisis.getId(), EstadoPedido.CANCELADO)).thenReturn(true);

        assertThatThrownBy(() -> service.crear(ANA, request(c1k1, c1k3, c1k2)))
                .isInstanceOf(ReglaDeNegocioException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void noCreaPedidosSiNoHayConvocatoriaAbierta() {
        when(convocatoriaService.buscarAbierta()).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.crear(ANA, request(c1k1, c1k3, c1k2)))
                .isInstanceOf(ReglaDeNegocioException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void noCreaPedidosPasadaLaFechaDeCierreAunqueSigaAbierta() {
        when(convocatoriaService.buscarAbierta())
                .thenReturn(Optional.of(convocatoria(EstadoConvocatoria.ABIERTA, AHORA.minusSeconds(1))));

        assertThatThrownBy(() -> service.crear(ANA, request(c1k1, c1k3, c1k2)))
                .isInstanceOf(ReglaDeNegocioException.class);
        verify(repository, never()).save(any());
    }

    // --- Motivo, comentario y prioridad ---

    @ParameterizedTest
    @EnumSource(value = Motivo.class, names = "NINGUNO", mode = EnumSource.Mode.EXCLUDE)
    void conUnMotivoLaPrioridadQuedaPendienteDeRevision(Motivo motivo) {
        var creado = service.crear(ANA, request(motivo, "Lo explico"));

        assertThat(creado.estadoPrioridad()).isEqualTo(EstadoPrioridad.PENDIENTE);
    }

    @Test
    void sinMotivoNoPidePrioridad() {
        var creado = service.crear(ANA, request(Motivo.NINGUNO, null));

        assertThat(creado.estadoPrioridad()).isEqualTo(EstadoPrioridad.NO_PIDE);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    void elMotivoOtroNecesitaUnComentario(String comentario) {
        assertDatosInvalidos(request(Motivo.OTRO, comentario));
    }

    @Test
    void sinMotivoNoSePuedeDejarUnComentario() {
        assertDatosInvalidos(request(Motivo.NINGUNO, "Un comentario"));
    }

    @ParameterizedTest
    @EnumSource(value = Motivo.class, names = {"TRABAJO", "DISTANCIA", "CUIDADO"})
    void enLosDemasMotivosElComentarioEsOpcional(Motivo motivo) {
        var creado = service.crear(ANA, request(motivo, "  "));

        assertThat(creado.comentario()).isNull();
    }

    // --- Cancelar ---

    @Test
    void cancelaUnPedidoPropio() {
        Pedido pedido = pedidoDeAna(EstadoPedido.PENDIENTE, convocatoriaAbierta());

        service.cancelar(ANA, PEDIDO);

        assertThat(pedido.getEstado()).isEqualTo(EstadoPedido.CANCELADO);
    }

    @Test
    void noCancelaUnPedidoAjeno() {
        Pedido pedido = pedidoDeAna(EstadoPedido.PENDIENTE, convocatoriaAbierta());

        assertThatThrownBy(() -> service.cancelar(BRUNO, PEDIDO)).isInstanceOf(SinPermisoException.class);
        assertThat(pedido.getEstado()).isEqualTo(EstadoPedido.PENDIENTE);
    }

    @ParameterizedTest
    @EnumSource(value = EstadoPedido.class, names = "PENDIENTE", mode = EnumSource.Mode.EXCLUDE)
    void soloCancelaPedidosPendientes(EstadoPedido estado) {
        pedidoDeAna(estado, convocatoriaAbierta());

        assertThatThrownBy(() -> service.cancelar(ANA, PEDIDO)).isInstanceOf(ReglaDeNegocioException.class);
    }

    @Test
    void noCancelaConLaConvocatoriaCerrada() {
        Pedido pedido = pedidoDeAna(
                EstadoPedido.PENDIENTE, convocatoria(EstadoConvocatoria.CERRADA, AHORA.plusDays(7)));

        assertThatThrownBy(() -> service.cancelar(ANA, PEDIDO)).isInstanceOf(ReglaDeNegocioException.class);
        assertThat(pedido.getEstado()).isEqualTo(EstadoPedido.PENDIENTE);
    }

    @Test
    void noCancelaPasadaLaFechaDeCierreAunqueSigaAbierta() {
        Pedido pedido = pedidoDeAna(
                EstadoPedido.PENDIENTE, convocatoria(EstadoConvocatoria.ABIERTA, AHORA.minusSeconds(1)));

        assertThatThrownBy(() -> service.cancelar(ANA, PEDIDO)).isInstanceOf(ReglaDeNegocioException.class);
        assertThat(pedido.getEstado()).isEqualTo(EstadoPedido.PENDIENTE);
    }

    @Test
    void noCancelaUnPedidoQueNoExiste() {
        when(repository.findById(PEDIDO)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.cancelar(ANA, PEDIDO)).isInstanceOf(NoEncontradoException.class);
    }

    // --- Ayudas ---

    private void assertDatosInvalidos(CrearPedidoRequest request) {
        assertThatThrownBy(() -> service.crear(ANA, request)).isInstanceOf(DatosInvalidosException.class);
        verify(repository, never()).save(any());
    }

    private CrearPedidoRequest request(Comision actual, Comision primera, Comision segunda) {
        return new CrearPedidoRequest(actual.getId(), primera.getId(), segunda.getId(), Motivo.NINGUNO, null);
    }

    private CrearPedidoRequest request(Motivo motivo, String comentario) {
        return new CrearPedidoRequest(c1k1.getId(), c1k3.getId(), c1k2.getId(), motivo, comentario);
    }

    private Pedido pedidoDeAna(EstadoPedido estado, Convocatoria convocatoria) {
        Pedido pedido = Pedido.builder()
                .id(PEDIDO).estudiante(ana).convocatoria(convocatoria)
                .comisionActual(c1k1).primeraOpcion(c1k3).segundaOpcion(c1k2)
                .estado(estado).motivo(Motivo.NINGUNO).estadoPrioridad(EstadoPrioridad.NO_PIDE)
                .fechaCreacion(AHORA.minusDays(1)).build();
        when(repository.findById(PEDIDO)).thenReturn(Optional.of(pedido));
        return pedido;
    }

    private Convocatoria convocatoriaAbierta() {
        return convocatoria(EstadoConvocatoria.ABIERTA, AHORA.plusDays(7));
    }

    private Convocatoria convocatoria(EstadoConvocatoria estado, LocalDateTime fechaCierre) {
        return Convocatoria.builder()
                .id(CONVOCATORIA).nombre("1er cuatrimestre 2027").estado(estado).fechaCierre(fechaCierre).build();
    }

    private static Comision comision(Long id, Materia materia, String codigo) {
        return Comision.builder()
                .id(id).materia(materia).codigo(codigo).turno(Turno.MANANA).horario("Lun 8:00 a 11:45").build();
    }
}
