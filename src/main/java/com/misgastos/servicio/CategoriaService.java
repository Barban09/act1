package com.misgastos.servicio;

import com.misgastos.modelo.Categoria;
import com.misgastos.modelo.Tipo;
import com.misgastos.repositorio.CategoriaRepository;
import com.misgastos.repositorio.MovimientoRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CategoriaService {

    private final CategoriaRepository categorias;
    private final MovimientoRepository movimientos;

    public CategoriaService(CategoriaRepository categorias, MovimientoRepository movimientos) {
        this.categorias = categorias;
        this.movimientos = movimientos;
    }

    @Transactional(readOnly = true)
    public List<Categoria> listar() {
        return categorias.findAllByOrderByTipoAscNombreAsc();
    }

    @Transactional(readOnly = true)
    public List<Categoria> listar(Tipo tipo) {
        return categorias.findByTipoOrderByNombreAsc(tipo);
    }

    @Transactional(readOnly = true)
    public Categoria obtener(Long id) {
        if (id == null) {
            throw new ErrorValidacion("Elige una categoría.");
        }
        return categorias.findById(id).orElseThrow(() -> new ErrorValidacion("La categoría no existe."));
    }

    public Categoria crear(String nombre, String tipo) {
        String limpio = validarNombre(nombre);
        Tipo t = Validaciones.tipo(tipo);
        if (categorias.existsByNombreIgnoreCase(limpio)) {
            throw new ErrorValidacion("Ya existe una categoría llamada «" + limpio + "».");
        }
        return categorias.save(new Categoria(limpio, t));
    }

    public void renombrar(Long id, String nombre) {
        Categoria c = obtener(id);
        String limpio = validarNombre(nombre);
        if (categorias.existsByNombreIgnoreCaseAndIdNot(limpio, id)) {
            throw new ErrorValidacion("Ya existe una categoría llamada «" + limpio + "».");
        }
        c.setNombre(limpio);
    }

    public void eliminar(Long id) {
        Categoria c = obtener(id);
        long usados = movimientos.countByCategoriaId(id);
        if (usados > 0) {
            throw new ErrorValidacion("No se puede eliminar: la categoría tiene " + usados + " movimiento(s).");
        }
        categorias.delete(c);
    }

    /** Fija el presupuesto mensual. Vacío o 0 elimina el límite. */
    public void fijarPresupuesto(Long id, String importe) {
        Categoria c = obtener(id);
        if (c.getTipo() != Tipo.GASTO) {
            throw new ErrorValidacion("Solo las categorías de gasto pueden tener presupuesto.");
        }
        if (importe == null || importe.isBlank() || importe.trim().replace(",", ".").matches("0+(\\.0+)?")) {
            c.setPresupuestoCent(null);
        } else {
            c.setPresupuestoCent(Importes.aCentimos(importe));
        }
    }

    private static String validarNombre(String nombre) {
        String limpio = nombre == null ? "" : nombre.trim();
        if (limpio.isEmpty()) {
            throw new ErrorValidacion("El nombre de la categoría es obligatorio.");
        }
        if (limpio.length() > 40) {
            throw new ErrorValidacion("El nombre de la categoría admite como máximo 40 caracteres.");
        }
        return limpio;
    }
}
