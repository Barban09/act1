package com.misgastos.repositorio;

import com.misgastos.modelo.Movimiento;
import com.misgastos.modelo.Tipo;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MovimientoRepository extends JpaRepository<Movimiento, Long>, JpaSpecificationExecutor<Movimiento> {

    long countByCategoriaId(Long categoriaId);

    @Query("select coalesce(sum(m.importeCent), 0) from Movimiento m "
            + "where m.tipo = :tipo and m.fecha between :desde and :hasta")
    long sumar(@Param("tipo") Tipo tipo, @Param("desde") LocalDate desde, @Param("hasta") LocalDate hasta);

    /** Filas [idCategoria, totalCentimos] de los gastos del periodo. */
    @Query("select m.categoria.id, sum(m.importeCent) from Movimiento m "
            + "where m.tipo = com.misgastos.modelo.Tipo.GASTO and m.fecha between :desde and :hasta "
            + "group by m.categoria.id")
    List<Object[]> gastosPorCategoria(@Param("desde") LocalDate desde, @Param("hasta") LocalDate hasta);
}
