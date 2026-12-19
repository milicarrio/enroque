package com.enroque.convocatoria.repository;

import java.util.Optional;

import com.enroque.convocatoria.model.Convocatoria;
import com.enroque.convocatoria.model.EstadoConvocatoria;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConvocatoriaRepository extends JpaRepository<Convocatoria, Long> {

    Optional<Convocatoria> findFirstByEstado(EstadoConvocatoria estado);

    boolean existsByEstado(EstadoConvocatoria estado);
}
