package com.misgastos.config;

import com.misgastos.modelo.Categoria;
import com.misgastos.modelo.Tipo;
import com.misgastos.repositorio.CategoriaRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

/** Crea las categorías por defecto la primera vez que arranca la aplicación. */
@Configuration
public class DatosIniciales {

    @Bean
    @Order(1)
    ApplicationRunner categoriasPorDefecto(CategoriaRepository repo) {
        return args -> {
            if (repo.count() > 0) {
                return;
            }
            for (String n : new String[] {"Comida", "Transporte", "Vivienda", "Ocio", "Salud", "Otros"}) {
                repo.save(new Categoria(n, Tipo.GASTO));
            }
            repo.save(new Categoria("Nómina", Tipo.INGRESO));
            repo.save(new Categoria("Otros ingresos", Tipo.INGRESO));
        };
    }
}
