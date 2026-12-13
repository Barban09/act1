package com.misgastos.config;

import com.misgastos.modelo.Categoria;
import com.misgastos.modelo.Tipo;
import com.misgastos.repositorio.CategoriaRepository;
import com.misgastos.repositorio.MovimientoRepository;
import com.misgastos.repositorio.UsuarioRepository;
import com.misgastos.servicio.CategoriaService;
import com.misgastos.servicio.MovimientoForm;
import com.misgastos.servicio.MovimientoService;
import com.misgastos.servicio.UsuarioService;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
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
import org.springframework.core.annotation.Order;

/**
 * Carga 5 usuarios de demostración y 7 meses de movimientos al arrancar
 * por primera vez (si la tabla de usuarios está vacía).
 */
@Configuration
public class DatosCarga {

    private static final Logger log = LoggerFactory.getLogger(DatosCarga.class);

    private record Tx(String cat, String desc, double min, double max, int freqMin, int freqMax) {}

    private static final Tx[] GASTOS_RECURRENTES = {
        new Tx("Vivienda",    "Alquiler",               750,  750,  1, 1),
        new Tx("Vivienda",    "Comunidad",               55,   55,  1, 1),
        new Tx("Transporte",  "Abono transporte",        56,   56,  1, 1),
        new Tx("Salud",       "Seguro médico",           45,   45,  1, 1),
    };

    private static final Tx[] GASTOS_VARIABLES = {
        new Tx("Comida",      "Supermercado",            35,  110,  4, 8),
        new Tx("Comida",      "Restaurante",             14,   52,  3, 7),
        new Tx("Comida",      "Cafetería",                3,   12,  5, 12),
        new Tx("Transporte",  "Gasolina",                38,   72,  1, 3),
        new Tx("Transporte",  "Taxi / VTC",               9,   28,  1, 4),
        new Tx("Ocio",        "Streaming",               13,   18,  1, 1),
        new Tx("Ocio",        "Cine",                     8,   22,  0, 3),
        new Tx("Ocio",        "Viaje",                  120,  420,  0, 1),
        new Tx("Ocio",        "Ropa y moda",             25,   95,  0, 2),
        new Tx("Salud",       "Farmacia",                 6,   40,  0, 3),
        new Tx("Salud",       "Gimnasio",                35,   45,  0, 1),
        new Tx("Otros",       "Amazon / compras online", 15,   85,  1, 4),
        new Tx("Otros",       "Teléfono",                20,   30,  1, 1),
        new Tx("Otros",       "Electricidad",            60,  110,  1, 1),
    };

    private static final Map<String, String> PRESUPUESTOS = Map.of(
            "Comida", "520", "Transporte", "150", "Ocio", "200",
            "Vivienda", "850", "Salud", "100", "Otros", "180");

    @Bean
    @Order(2)
    ApplicationRunner cargarUsuariosYMovimientos(
            UsuarioRepository usuariosRepo,
            UsuarioService usuariosService,
            MovimientoRepository movimientosRepo,
            MovimientoService movimientosService,
            CategoriaService categoriaService,
            CategoriaRepository categoriaRepo) {

        return args -> {
            // 1 · Crear usuarios demo (se salta los que ya existan)
            record UserDef(String nombre, String email, String pass) {}
            List<UserDef> defs = List.of(
                new UserDef("Ana García",        "ana.garcia@demo.com",        "Ana2024!"),
                new UserDef("Carlos López",      "carlos.lopez@demo.com",      "Carlos2024!"),
                new UserDef("María Martínez",    "maria.martinez@demo.com",    "Maria2024!"),
                new UserDef("David Sánchez",     "david.sanchez@demo.com",     "David2024!"),
                new UserDef("Laura Fernández",   "laura.fernandez@demo.com",   "Laura2024!")
            );
            int creados = 0;
            for (UserDef u : defs) {
                if (!usuariosRepo.existsByEmail(u.email())) {
                    usuariosService.registrar(u.nombre(), u.email(), u.pass());
                    creados++;
                }
            }
            log.info("{} usuarios de demostración creados.", creados);

            // 2 · Cargar movimientos solo si la tabla está vacía
            if (movimientosRepo.count() > 0) {
                log.info("Movimientos ya presentes; se omiten.");
                return;
            }

            Map<String, Categoria> cat = categoriaService.listar().stream()
                    .collect(Collectors.toMap(Categoria::getNombre, Function.identity()));

            Random r = new Random(42);
            LocalDate hoy = LocalDate.now();

            for (int i = 6; i >= 0; i--) {
                YearMonth mes = YearMonth.from(hoy).minusMonths(i);
                int diasMes = i == 0 ? hoy.getDayOfMonth() : mes.lengthOfMonth();

                // Nómina mensual (varía ligeramente entre usuarios)
                double nomina = 1700 + r.nextInt(1000);
                movimientosService.crear(form("INGRESO", nomina, mes.atDay(1), cat.get("Nómina"), "Nómina mensual"));

                // Ingreso extra ocasional
                if (r.nextInt(4) == 0) {
                    double extra = 100 + r.nextInt(400);
                    int dia = 1 + r.nextInt(diasMes);
                    movimientosService.crear(form("INGRESO", extra, mes.atDay(dia), cat.get("Otros ingresos"), "Ingreso extra"));
                }

                // Gastos recurrentes
                for (Tx tx : GASTOS_RECURRENTES) {
                    Categoria c = cat.get(tx.cat());
                    if (c == null) continue;
                    double importe = tx.min() + r.nextDouble() * (tx.max() - tx.min());
                    movimientosService.crear(form("GASTO", importe, mes.atDay(1), c, tx.desc()));
                }

                // Gastos variables
                for (Tx tx : GASTOS_VARIABLES) {
                    Categoria c = cat.get(tx.cat());
                    if (c == null) continue;
                    int veces = tx.freqMin() + (tx.freqMax() > tx.freqMin() ? r.nextInt(tx.freqMax() - tx.freqMin() + 1) : 0);
                    for (int v = 0; v < veces; v++) {
                        double importe = tx.min() + r.nextDouble() * (tx.max() - tx.min());
                        int dia = 1 + r.nextInt(diasMes);
                        movimientosService.crear(form("GASTO", importe, mes.atDay(dia), c, tx.desc()));
                    }
                }
            }

            // 3 · Fijar presupuestos por categoría
            PRESUPUESTOS.forEach((nombre, importe) -> {
                Categoria c = cat.get(nombre);
                if (c != null && c.getTipo() == Tipo.GASTO) {
                    categoriaService.fijarPresupuesto(c.getId(), importe);
                }
            });

            log.info("Historial de 7 meses cargado correctamente.");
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
