package com.enroque.pedido.repository;

import java.util.List;

import com.enroque.pedido.model.EstadoPedido;
import com.enroque.pedido.model.Pedido;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    /** Trae en una sola consulta todo lo que se muestra de cada pedido. */
    @EntityGraph(attributePaths = {"convocatoria", "comisionActual.materia", "primeraOpcion", "segundaOpcion"})
    List<Pedido> findByEstudianteIdOrderByFechaCreacionDesc(Long estudianteId);

    /** Con CANCELADO como estado, dice si el estudiante ya tiene un pedido activo en esa materia. */
    boolean existsByEstudianteIdAndConvocatoriaIdAndComisionActualMateriaIdAndEstadoNot(
            Long estudianteId, Long convocatoriaId, Long materiaId, EstadoPedido estado);
}
