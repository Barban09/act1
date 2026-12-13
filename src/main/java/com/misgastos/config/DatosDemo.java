package com.misgastos.config;

import com.misgastos.modelo.Categoria;
import com.misgastos.repositorio.MovimientoRepository;
import com.misgastos.servicio.CategoriaService;
import com.misgastos.servicio.MovimientoForm;
import com.misgastos.servicio.MovimientoService;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;

/**
 * Carga 6 meses de movimientos y presupuestos de ejemplo si la base de datos está vacía.
 * Solo se activa con el perfil "demo": ./mvnw spring-boot:run -Dspring-boot.run.profiles=demo
 */
@Configuration
@Profile("demo")
public class DatosDemo {

    private static final Logger log = LoggerFactory.getLogger(DatosDemo.class);

    private record Concepto(String categoria, String descripcion, double min, double max) {
    }

    private static final Concepto[] GASTOS = {
        new Concepto("Vivienda", "Alquiler", 650, 650),
        new Concepto("Comida", "Supermercado", 25, 90),
        new Concepto("Comida", "Restaurante", 15, 45),
        new Concepto("Transporte", "Abono transporte", 40, 40),
        new Concepto("Transporte", "Gasolina", 30, 60),
        new Concepto("Ocio", "Cine", 8, 20),
        new Concepto("Ocio", "Concierto", 30, 60),
        new Concepto("Salud", "Farmacia", 6, 30),
    };

    private static final Map<String, String> PRESUPUESTOS = Map.of(
            "Comida", "450", "Transporte", "130", "Ocio", "150", "Vivienda", "700", "Salud", "60");

    @Bean
    @Order(2)
    ApplicationRunner cargarDatosDemo(MovimientoRepository movimientos, MovimientoService servicio,
                                      CategoriaService categorias) {
        return args -> {
            if (movimientos.count() > 0) {
                log.info("La base de datos ya tiene movimientos: no se cargan datos de ejemplo.");
                return;
            }
            Map<String, Categoria> cat = categorias.listar().stream()
                    .collect(Collectors.toMap(Categoria::getNombre, Function.identity()));
            Random r = new Random(7);
            LocalDate hoy = LocalDate.now();
            for (int i = 5; i >= 0; i--) {
                YearMonth mes = YearMonth.from(hoy).minusMonths(i);
                int ultimoDia = i == 0 ? hoy.getDayOfMonth() : 28;
                servicio.crear(form("INGRESO", 1850, mes.atDay(1), cat.get("Nómina"), "Nómina"));
                for (Concepto c : GASTOS) {
                    int veces = c.min() == c.max() ? 1 : 2 + r.nextInt(4);
                    for (int v = 0; v < veces; v++) {
                        double importe = c.min() + r.nextDouble() * (c.max() - c.min());
                        LocalDate dia = c.min() == c.max() ? mes.atDay(1) : mes.atDay(1 + r.nextInt(ultimoDia));
                        servicio.crear(form("GASTO", importe, dia, cat.get(c.categoria()), c.descripcion()));
                    }
                }
            }
            PRESUPUESTOS.forEach((nombre, importe) -> categorias.fijarPresupuesto(cat.get(nombre).getId(), importe));
            log.info("Datos de ejemplo cargados.");
        };
    }

    private static MovimientoForm form(String tipo, double importe, LocalDate fecha, Categoria c, String desc) {
        MovimientoForm f = new MovimientoForm();
        f.setTipo(tipo);
        f.setImporte(String.format(Locale.ROOT, "%.2f", importe));
        f.setFecha(fecha.toString());
        f.setCategoriaId(c.getId());
        f.setDescripcion(desc);
        return f;
    }
}
