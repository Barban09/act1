package com.misgastos.servicio;

import com.misgastos.modelo.Categoria;
import com.misgastos.modelo.Tipo;
import com.misgastos.repositorio.MovimientoRepository;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Cálculos del panel: totales del mes, estado de los presupuestos y evolución. */
@Service
@Transactional(readOnly = true)
public class ResumenService {

    /** Proporción del presupuesto a partir de la cual se avisa. */
    public static final double UMBRAL_AVISO = 0.8;

    public enum Estado { SIN_PRESUPUESTO, OK, AVISO, EXCEDIDO }

    public record LineaCategoria(String nombre, long gastadoCent, Long presupuestoCent, Estado estado, Integer porcentaje) {
    }

    public record Resumen(YearMonth mes, long ingresosCent, long gastosCent, List<LineaCategoria> categorias) {
        public long balanceCent() {
            return ingresosCent - gastosCent;
        }

        public List<LineaCategoria> alertas() {
            return categorias.stream().filter(c -> c.estado() == Estado.AVISO || c.estado() == Estado.EXCEDIDO).toList();
        }
    }

    public record Evolucion(List<YearMonth> meses, List<Double> ingresos, List<Double> gastos) {
    }

    private final MovimientoRepository movimientos;
    private final CategoriaService categorias;

    public ResumenService(MovimientoRepository movimientos, CategoriaService categorias) {
        this.movimientos = movimientos;
        this.categorias = categorias;
    }

    public static Estado estado(long gastadoCent, Long presupuestoCent) {
        if (presupuestoCent == null || presupuestoCent <= 0) {
            return Estado.SIN_PRESUPUESTO;
        }
        if (gastadoCent > presupuestoCent) {
            return Estado.EXCEDIDO;
        }
        if (gastadoCent >= UMBRAL_AVISO * presupuestoCent) {
            return Estado.AVISO;
        }
        return Estado.OK;
    }

    public Resumen resumen(YearMonth mes) {
        var desde = mes.atDay(1);
        var hasta = mes.atEndOfMonth();
        Map<Long, Long> gastado = new HashMap<>();
        for (Object[] fila : movimientos.gastosPorCategoria(desde, hasta)) {
            gastado.put((Long) fila[0], ((Number) fila[1]).longValue());
        }
        List<LineaCategoria> lineas = new ArrayList<>();
        for (Categoria c : categorias.listar(Tipo.GASTO)) {
            long g = gastado.getOrDefault(c.getId(), 0L);
            Long p = c.getPresupuestoCent();
            // Se trunca (no se redondea) para que 99,9 % no aparezca como 100 % sin estar excedido.
            Integer porcentaje = p == null ? null : (int) (100 * g / p);
            lineas.add(new LineaCategoria(c.getNombre(), g, p, estado(g, p), porcentaje));
        }
        lineas.sort(Comparator.comparingLong(LineaCategoria::gastadoCent).reversed()
                .thenComparing(LineaCategoria::nombre));
        return new Resumen(mes,
                movimientos.sumar(Tipo.INGRESO, desde, hasta),
                movimientos.sumar(Tipo.GASTO, desde, hasta),
                lineas);
    }

    /** Ingresos y gastos (en euros) de los n meses que terminan en mesFinal. */
    public Evolucion evolucion(YearMonth mesFinal, int n) {
        List<YearMonth> meses = new ArrayList<>();
        List<Double> ingresos = new ArrayList<>();
        List<Double> gastos = new ArrayList<>();
        for (int i = n - 1; i >= 0; i--) {
            YearMonth m = mesFinal.minusMonths(i);
            meses.add(m);
            ingresos.add(movimientos.sumar(Tipo.INGRESO, m.atDay(1), m.atEndOfMonth()) / 100.0);
            gastos.add(movimientos.sumar(Tipo.GASTO, m.atDay(1), m.atEndOfMonth()) / 100.0);
        }
        return new Evolucion(meses, ingresos, gastos);
    }
}
