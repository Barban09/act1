package com.misgastos.servicio;

import com.misgastos.modelo.Categoria;
import com.misgastos.modelo.Movimiento;
import com.misgastos.modelo.Tipo;
import com.misgastos.repositorio.MovimientoRepository;
import java.io.StringWriter;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class MovimientoService {

    private final MovimientoRepository movimientos;
    private final CategoriaService categorias;

    public MovimientoService(MovimientoRepository movimientos, CategoriaService categorias) {
        this.movimientos = movimientos;
        this.categorias = categorias;
    }

    public Movimiento crear(MovimientoForm form) {
        Validado v = validar(form);
        return movimientos.save(new Movimiento(v.tipo, v.importeCent, v.fecha, v.categoria, v.descripcion));
    }

    public void actualizar(Long id, MovimientoForm form) {
        Movimiento m = obtener(id);
        Validado v = validar(form);
        m.actualizar(v.tipo, v.importeCent, v.fecha, v.categoria, v.descripcion);
    }

    public void eliminar(Long id) {
        movimientos.delete(obtener(id));
    }

    @Transactional(readOnly = true)
    public Movimiento obtener(Long id) {
        return movimientos.findById(id).orElseThrow(() -> new ErrorValidacion("El movimiento no existe."));
    }

    /** Lista filtrada; cualquier filtro puede ser null. Ordenada por fecha descendente. */
    @Transactional(readOnly = true)
    public List<Movimiento> listar(YearMonth mes, Tipo tipo, Long categoriaId) {
        List<Specification<Movimiento>> filtros = new ArrayList<>();
        if (mes != null) {
            filtros.add((r, q, cb) -> cb.between(r.get("fecha"), mes.atDay(1), mes.atEndOfMonth()));
        }
        if (tipo != null) {
            filtros.add((r, q, cb) -> cb.equal(r.get("tipo"), tipo));
        }
        if (categoriaId != null) {
            filtros.add((r, q, cb) -> cb.equal(r.get("categoria").get("id"), categoriaId));
        }
        return movimientos.findAll(Specification.allOf(filtros),
                Sort.by(Sort.Order.desc("fecha"), Sort.Order.desc("id")));
    }

    /** CSV con separador ';' y coma decimal para que Excel en español lo abra bien. */
    public static String exportarCsv(List<Movimiento> lista) {
        StringWriter out = new StringWriter();
        out.write("fecha;tipo;categoria;importe;descripcion\r\n");
        for (Movimiento m : lista) {
            out.write(String.join(";",
                    m.getFecha().toString(),
                    m.getTipo().name().toLowerCase(),
                    csv(m.getCategoria().getNombre()),
                    Importes.paraFormulario(m.getImporteCent()),
                    csv(m.getDescripcion())));
            out.write("\r\n");
        }
        return out.toString();
    }

    private static String csv(String valor) {
        if (valor.contains(";") || valor.contains("\"") || valor.contains("\n")) {
            return "\"" + valor.replace("\"", "\"\"") + "\"";
        }
        return valor;
    }

    private Validado validar(MovimientoForm f) {
        Tipo tipo = Validaciones.tipo(f.getTipo());
        long importe = Importes.aCentimos(f.getImporte());
        LocalDate fecha = Validaciones.fecha(f.getFecha());
        Categoria categoria = categorias.obtener(f.getCategoriaId());
        if (categoria.getTipo() != tipo) {
            throw new ErrorValidacion("La categoría «" + categoria.getNombre() + "» es de tipo "
                    + categoria.getTipo().getEtiqueta().toLowerCase() + ", no " + tipo.getEtiqueta().toLowerCase() + ".");
        }
        String descripcion = f.getDescripcion() == null ? "" : f.getDescripcion().trim();
        if (descripcion.length() > 200) {
            throw new ErrorValidacion("La descripción admite como máximo 200 caracteres.");
        }
        return new Validado(tipo, importe, fecha, categoria, descripcion);
    }

    private record Validado(Tipo tipo, long importeCent, LocalDate fecha, Categoria categoria, String descripcion) {
    }
}
