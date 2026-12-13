# MisGastos

Aplicación web de control de finanzas personales construida con Spring Boot y Thymeleaf.

## Tecnologías

- Java 17+
- Spring Boot 4.2
- Thymeleaf
- H2 (base de datos embebida, fichero local)
- Maven Wrapper (no requiere Maven instalado)
- Tailwind CSS (CDN)

## Requisitos previos

- **JDK 17 o superior** instalado y configurado en el PATH
- Puerto **8080** disponible

Verifica tu versión de Java:
```bash
java -version
```

## Pasos para ejecutar

### 1. Clonar el repositorio

```bash
git clone <url-del-repositorio>
cd misgastos
```

### 2. Ejecutar la aplicación

**Linux / macOS:**
```bash
./mvnw spring-boot:run
```

**Windows:**
```cmd
.\mvnw.cmd spring-boot:run
```

La primera vez Maven descargará las dependencias automáticamente. El proceso tarda aproximadamente 1-2 minutos.

### 3. Abrir en el navegador

Una vez que veas en la consola:

```
Started MisGastosApplication in X seconds
```

Accede a: **http://localhost:8080**

## Datos de demostración

Al arrancar por primera vez, la aplicación carga automáticamente:

- 5 usuarios de demostración
- Historial de transacciones de los últimos 7 meses
- Presupuestos configurados por categoría

### Usuarios disponibles

| Nombre | Email | Contraseña |
|--------|-------|------------|
| Ana García | ana.garcia@demo.com | Ana2024! |
| Carlos López | carlos.lopez@demo.com | Carlos2024! |
| María Martínez | maria.martinez@demo.com | Maria2024! |
| David Sánchez | david.sanchez@demo.com | David2024! |
| Laura Fernández | laura.fernandez@demo.com | Laura2024! |

## Funcionalidades

- **Dashboard** — resumen mensual con gráficos de evolución e ingresos/gastos
- **Transacciones** — listado filtrable por mes, categoría y tipo
- **Nuevo gasto** — formulario con teclado numérico para registrar movimientos
- **Presupuesto** — seguimiento de límites mensuales por categoría
- **Registro / Login** — autenticación con contraseña cifrada (BCrypt)

## Base de datos

La base de datos H2 se guarda en el directorio personal del usuario que ejecuta la aplicación:

| Sistema operativo | Ruta |
|-------------------|------|
| Windows | `C:\Users\<tu-usuario>\.misgastos\data\misgastos.mv.db` |
| macOS / Linux | `~/.misgastos/data/misgastos.mv.db` |

La carpeta se crea automáticamente en el primer arranque.

La consola web está disponible en:

**http://localhost:8080/h2-console**

- JDBC URL: `jdbc:h2:file:~/.misgastos/data/misgastos` *(reemplaza `~` por tu ruta completa en Windows)*
- Usuario: `sa`
- Contraseña: *(vacía)*
