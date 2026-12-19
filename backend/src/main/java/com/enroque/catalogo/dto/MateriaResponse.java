package com.enroque.catalogo.dto;

import com.enroque.catalogo.model.Materia;

public record MateriaResponse(Long id, String nombre, int anio) {

    public static MateriaResponse desde(Materia materia) {
        return new MateriaResponse(materia.getId(), materia.getNombre(), materia.getAnio());
    }
}
