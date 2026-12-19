package com.enroque.convocatoria.dto;

import java.time.LocalDateTime;

import com.enroque.convocatoria.model.Convocatoria;
import com.enroque.convocatoria.model.EstadoConvocatoria;

public record ConvocatoriaResponse(Long id, String nombre, LocalDateTime fechaCierre, EstadoConvocatoria estado) {

    public static ConvocatoriaResponse desde(Convocatoria convocatoria) {
        return new ConvocatoriaResponse(convocatoria.getId(), convocatoria.getNombre(),
                convocatoria.getFechaCierre(), convocatoria.getEstado());
    }
}
