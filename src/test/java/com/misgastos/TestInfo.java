package com.misgastos;

import java.lang.annotation.*;

/** Metadatos de prioridad, tipo y funcionalidad para el log de tests. */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface TestInfo {
    String prioridad();
    String tipo();
    String funcionalidad();
}
