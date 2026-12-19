package com.enroque.convocatoria;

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

import com.enroque.convocatoria.dto.CrearConvocatoriaRequest;
import com.enroque.convocatoria.model.Convocatoria;
import com.enroque.convocatoria.model.EstadoConvocatoria;
import com.enroque.convocatoria.repository.ConvocatoriaRepository;
import com.enroque.convocatoria.service.ConvocatoriaService;
import com.enroque.error.DatosInvalidosException;
import com.enroque.error.NoEncontradoException;
import com.enroque.error.ReglaDeNegocioException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class ConvocatoriaServiceTest {

    private static final LocalDateTime AHORA = LocalDateTime.of(2027, 3, 1, 12, 0);

    private final ConvocatoriaRepository repository = mock(ConvocatoriaRepository.class);
    private final Clock reloj = Clock.fixed(AHORA.toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
    private final ConvocatoriaService service = new ConvocatoriaService(repository, reloj);

    @Test
    void creaUnaConvocatoriaAbierta() {
        when(repository.save(any())).thenAnswer(llamada -> llamada.getArgument(0));

        var creada = service.crear(new CrearConvocatoriaRequest("1er cuatrimestre 2027", AHORA.plusDays(7)));

        assertThat(creada.estado()).isEqualTo(EstadoConvocatoria.ABIERTA);
        assertThat(creada.fechaCierre()).isEqualTo(AHORA.plusDays(7));
    }

    @Test
    void noCreaUnaSegundaConvocatoriaSiHayOtraAbierta() {
        when(repository.existsByEstado(EstadoConvocatoria.ABIERTA)).thenReturn(true);

        assertThatThrownBy(() -> service.crear(new CrearConvocatoriaRequest("Otra", AHORA.plusDays(7))))
                .isInstanceOf(ReglaDeNegocioException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void laFechaDeCierreTieneQueSerFutura() {
        assertThatThrownBy(() -> service.crear(new CrearConvocatoriaRequest("Vieja", AHORA)))
                .isInstanceOf(DatosInvalidosException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void cierraUnaConvocatoriaAbierta() {
        Convocatoria convocatoria = convocatoria(EstadoConvocatoria.ABIERTA);
        when(repository.findById(1L)).thenReturn(Optional.of(convocatoria));

        service.cerrar(1L);

        assertThat(convocatoria.getEstado()).isEqualTo(EstadoConvocatoria.CERRADA);
    }

    @ParameterizedTest
    @EnumSource(value = EstadoConvocatoria.class, names = {"CERRADA", "RESUELTA"})
    void noCierraUnaConvocatoriaQueNoEstaAbierta(EstadoConvocatoria estado) {
        when(repository.findById(1L)).thenReturn(Optional.of(convocatoria(estado)));

        assertThatThrownBy(() -> service.cerrar(1L)).isInstanceOf(ReglaDeNegocioException.class);
    }

    @Test
    void siNoHayConvocatoriaAbiertaLaActualNoExiste() {
        when(repository.findFirstByEstado(EstadoConvocatoria.ABIERTA)).thenReturn(Optional.empty());

        assertThatThrownBy(service::verActual).isInstanceOf(NoEncontradoException.class);
    }

    @Test
    void aceptaPedidosHastaLaFechaDeCierreInclusive() {
        Convocatoria convocatoria = convocatoria(EstadoConvocatoria.ABIERTA);

        assertThat(convocatoria.aceptaPedidos(convocatoria.getFechaCierre())).isTrue();
        assertThat(convocatoria.aceptaPedidos(convocatoria.getFechaCierre().plusSeconds(1))).isFalse();
    }

    private Convocatoria convocatoria(EstadoConvocatoria estado) {
        return Convocatoria.builder()
                .id(1L).nombre("1er cuatrimestre 2027").fechaCierre(AHORA.plusDays(7)).estado(estado).build();
    }
}
