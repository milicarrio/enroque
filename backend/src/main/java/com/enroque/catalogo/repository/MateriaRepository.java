package com.enroque.catalogo.repository;

import java.util.List;

import com.enroque.catalogo.model.Materia;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MateriaRepository extends JpaRepository<Materia, Long> {

    List<Materia> findAllByOrderByAnioAscNombreAsc();
}
