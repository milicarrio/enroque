package com.enroque.catalogo.service;

import java.util.List;

import com.enroque.catalogo.dto.ComisionResponse;
import com.enroque.catalogo.dto.MateriaResponse;
import com.enroque.catalogo.model.Comision;
import com.enroque.catalogo.repository.ComisionRepository;
import com.enroque.catalogo.repository.MateriaRepository;
import com.enroque.error.NoEncontradoException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CatalogoService {

    private final MateriaRepository materiaRepository;
    private final ComisionRepository comisionRepository;

    public List<MateriaResponse> listarMaterias() {
        return materiaRepository.findAllByOrderByAnioAscNombreAsc().stream()
                .map(MateriaResponse::desde)
                .toList();
    }

    public List<ComisionResponse> listarComisiones(Long materiaId) {
        if (!materiaRepository.existsById(materiaId)) {
            throw new NoEncontradoException("No existe la materia " + materiaId);
        }
        return comisionRepository.findByMateriaIdOrderByCodigo(materiaId).stream()
                .map(ComisionResponse::desde)
                .toList();
    }

    public Comision buscarComision(Long id) {
        return comisionRepository.findById(id)
                .orElseThrow(() -> new NoEncontradoException("No existe la comisión " + id));
    }
}
