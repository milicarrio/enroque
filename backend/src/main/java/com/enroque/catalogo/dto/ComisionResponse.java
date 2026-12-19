package com.enroque.catalogo.dto;

import com.enroque.catalogo.model.Comision;
import com.enroque.catalogo.model.Turno;

public record ComisionResponse(Long id, String codigo, Turno turno, String horario) {

    public static ComisionResponse desde(Comision comision) {
        return new ComisionResponse(
                comision.getId(), comision.getCodigo(), comision.getTurno(), comision.getHorario());
    }
}
