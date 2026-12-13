package com.misgastos.repositorio;

import com.misgastos.modelo.Categoria;
import com.misgastos.modelo.Tipo;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    List<Categoria> findAllByOrderByTipoAscNombreAsc();

    List<Categoria> findByTipoOrderByNombreAsc(Tipo tipo);

    boolean existsByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);
}
