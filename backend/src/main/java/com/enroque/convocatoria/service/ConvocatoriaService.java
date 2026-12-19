package com.enroque.convocatoria.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Optional;

import com.enroque.convocatoria.dto.ConvocatoriaResponse;
import com.enroque.convocatoria.dto.CrearConvocatoriaRequest;
import com.enroque.convocatoria.model.Convocatoria;
import com.enroque.convocatoria.model.EstadoConvocatoria;
import com.enroque.convocatoria.repository.ConvocatoriaRepository;
import com.enroque.error.DatosInvalidosException;
import com.enroque.error.NoEncontradoException;
import com.enroque.error.ReglaDeNegocioException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ConvocatoriaService {

    private final ConvocatoriaRepository convocatoriaRepository;
    private final Clock reloj;

    @Transactional
    public ConvocatoriaResponse crear(CrearConvocatoriaRequest request) {
        if (!request.fechaCierre().isAfter(LocalDateTime.now(reloj))) {
            throw new DatosInvalidosException("La fecha de cierre tiene que ser futura");
        }
        if (convocatoriaRepository.existsByEstado(EstadoConvocatoria.ABIERTA)) {
            throw new ReglaDeNegocioException("Ya hay una convocatoria abierta");
        }
        Convocatoria convocatoria = Convocatoria.builder()
                .nombre(request.nombre())
                .fechaCierre(request.fechaCierre())
                .estado(EstadoConvocatoria.ABIERTA)
                .build();
        return ConvocatoriaResponse.desde(convocatoriaRepository.save(convocatoria));
    }

    @Transactional
    public ConvocatoriaResponse cerrar(Long id) {
        Convocatoria convocatoria = convocatoriaRepository.findById(id)
                .orElseThrow(() -> new NoEncontradoException("No existe la convocatoria " + id));
        convocatoria.cerrar();
        return ConvocatoriaResponse.desde(convocatoria);
    }

    public ConvocatoriaResponse verActual() {
        return buscarAbierta()
                .map(ConvocatoriaResponse::desde)
                .orElseThrow(() -> new NoEncontradoException("No hay una convocatoria abierta"));
    }

    public Optional<Convocatoria> buscarAbierta() {
        return convocatoriaRepository.findFirstByEstado(EstadoConvocatoria.ABIERTA);
    }
}
