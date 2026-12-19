package com.enroque.catalogo.repository;

import java.util.List;

import com.enroque.catalogo.model.Comision;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ComisionRepository extends JpaRepository<Comision, Long> {

    List<Comision> findByMateriaIdOrderByCodigo(Long materiaId);
}
