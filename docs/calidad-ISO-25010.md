# Evaluación de calidad según ISO/IEC 25010

Este documento reúne las **evidencias** de calidad del proyecto, organizadas por
las características del modelo de calidad del producto de ISO/IEC 25010 (familia
ISO/IEC 25000). Cada afirmación apunta a un archivo del proyecto para poder
verificarla. Lo que **no** se evaluó se declara como tal.

> Nota: ISO 25010 define las características de calidad; no impone un tiempo
> máximo ni un formato de registro. Esos criterios los fija el equipo y se
> justifican en este documento.

## 1. Resumen

| Característica | Estado | Evidencia principal |
|---|---|---|
| Adecuación funcional | Cumple | Reglas de negocio en `VueloControlador` y `TiqueteControlador`; pruebas JUnit |
| Eficiencia de desempeño | Parcial | Medición de tiempos con `Auditoria.tiempo` (sección 4): las tres operaciones cumplen el objetivo de 2 s; falta medir el uso de recursos (memoria y CPU) |
| Compatibilidad | Parcial | Pruebas en Windows (NetBeans) y Linux (GitHub Actions) con Java 17; MySQL por JDBC estándar |
| Usabilidad | Parcial | Mensajes de error claros en español; no se hicieron pruebas con usuarios |
| Fiabilidad | Cumple | Transacciones con `commit`/`rollback` (`ReservaDAO`, `VueloDAO`, `AvionDAO`); pruebas automáticas en cada `push` |
| Seguridad | Cumple parcialmente | Ver sección 3 |
| Mantenibilidad | Cumple | Arquitectura MVC por capas (`modelo`, `vista`, `controlador`, `modelo.dao`), constantes con nombre, pruebas de regresión |
| Portabilidad | Cumple | Maven, `release 17`, codificación UTF-8, jar ejecutable, scripts SQL en `sql/` |

## 2. Arquitectura y pruebas

- Capas: `modelo` (entidades), `modelo.dao` (acceso a datos), `controlador`
  (reglas de negocio y validaciones) y `vista` (pantallas Swing).
- Pruebas: JUnit 5 en `src/test/java`; se ejecutan con `mvn test` y de forma
  automática en GitHub Actions (`.github/workflows/pruebas.yml`).

## 3. Seguridad

| Subcaracterística | Qué se hizo | Dónde está |
|---|---|---|
| Confidencialidad | La clave de la base de datos no está en el código: se lee de la variable de entorno `DB_PASS` (y el usuario de `DB_USER`). Las contraseñas de los usuarios se guardan con BCrypt. | `modelo/Conexion.java`, `modelo/dao/UsuarioDAO.java` |
| Integridad | Consultas con `PreparedStatement` (sin concatenar texto del usuario en el SQL); validaciones antes de tocar la base de datos. | `modelo/dao/*`, `controlador/*` |
| Autenticidad | Bloqueo de 30 segundos tras 5 intentos fallidos; no se puede dejar el sistema sin administrador activo. | `vista/Loginn.java`, `controlador/UsuarioControlador.java` |
| **Responsabilidad** | Registro de auditoría: quién hizo qué y cuándo (sección 3.1). | `modelo/Auditoria.java` |

### 3.1 Responsabilidad: quién hizo qué y cuándo

La clase `modelo/Auditoria.java` escribe en `logs/auditoria.0.log` (archivos
rotativos de hasta 1 MB, se conservan 5). Cada línea tiene fecha, hora, nivel,
usuario y acción. Nunca se escribe la contraseña, y los saltos de línea se
eliminan para impedir que alguien falsifique registros.

Eventos registrados:

| Evento | Nivel | Dónde |
|---|---|---|
| Login correcto | INFO | `vista/Loginn.java` |
| Login fallido (con número de intento) | WARNING | `vista/Loginn.java` |
| Crear, actualizar y eliminar usuarios | INFO | `controlador/UsuarioControlador.java` |
| Crear, actualizar y eliminar vuelos | INFO | `controlador/VueloControlador.java` |
| Compra de tiquetes | INFO | `controlador/ReservaControlador.java` |
| Eliminar reservas y tiquetes | INFO | `ReservaControlador`, `ConsultaReservaControlador`, `TiqueteControlador` |

Ejemplo de registro:

```
2026-12-01 15:02:11 WARNING usuario=sin-sesion | Login fallido para el usuario 'admin' (intento 1)
2026-12-01 15:02:20 INFO    usuario=admin | Login correcto
2026-12-01 15:03:05 INFO    usuario=admin | Compra de tiquete TQ-0005: reserva id=12, total=350000.50
2026-12-01 15:04:30 INFO    usuario=admin | Vuelo eliminado: id=8
```

La carpeta `logs/` está en `.gitignore`: el registro contiene nombres de usuario y
no debe subirse a GitHub. La prueba `AuditoriaTest` verifica el formato, que se
registre el usuario y que no se puedan falsificar líneas.

### 3.2 Pendientes de seguridad (declarados)

- Cambiar la contraseña por defecto `admin` / `admin123` en la primera instalación.
- Usar en la base de datos un usuario con permisos mínimos (`gestion_app`, ver
  `README.md`) en lugar de `root`.
- Evitar mostrar `e.getMessage()` de errores SQL al usuario final; enviar el
  detalle al registro.
- No existen pruebas automáticas de los DAO contra una base de datos.

## 4. Eficiencia de desempeño: comportamiento temporal

`Auditoria.tiempo(...)` registra en el mismo archivo cuántos milisegundos tarda
cada operación principal:

| Operación | Dónde se mide |
|---|---|
| Inicio de sesión | `vista/Loginn.java` |
| Listar vuelos | `controlador/VueloControlador.java` |
| Compra de tiquete | `controlador/ReservaControlador.java` |

Ejemplo de línea: `usuario=admin | TIEMPO Listar vuelos (24 registros) = 41 ms`.

### 4.1 Objetivo definido por el equipo

Cada operación debe responder en **2 segundos o menos** (criterio razonable para
una aplicación de escritorio con base de datos local; el equipo puede ajustarlo
y justificarlo).

### 4.2 Resultados

Procedimiento: ejecutar cada operación 5 veces con los datos de prueba
(`sql/datos_prueba.sql`), leer los tiempos de `logs/auditoria.0.log` y anotar el
promedio. La primera ejecución suele ser más lenta porque abre la conexión; se
reporta aparte y no entra en el promedio.

| Operación | Objetivo | Promedio medido (ms) | ¿Cumple? |
|---|---|---|---|
| Inicio de sesión | ≤ 2000 ms | 108 | Sí |
| Listar vuelos | ≤ 2000 ms | 50 | Sí |
| Compra de tiquete | ≤ 2000 ms | 28 | Sí |

Primera ejecución (en frío):

| Operación | Tiempo (ms) |
|---|---|
| Inicio de sesión | 827 y 843 |
| Listar vuelos | 435 |
| Compra de tiquete | 51 |

Detalle de las mediciones:

- **Inicio de sesión:** 5 mediciones en caliente (108, 108, 107, 110, 106 ms).
- **Listar vuelos:** 18 mediciones con 379 registros, entre 35 y 103 ms.
- **Compra de tiquete:** 5 compras; la primera tardó 51 ms y las 4 siguientes
  (31, 25, 30, 27 ms) promedian 28 ms.
- Se excluyeron las pruebas automáticas (`usuario=usuario-prueba`) y las consultas
  sin resultados (0 registros, 28–43 ms).
- El peor caso observado (843 ms, inicio de sesión en frío) usa menos de la mitad
  del tiempo permitido.

Condiciones de la medición: 379 vuelos de prueba, mediciones del 2026-12-01,
sistema Windows de 64 bits (x86_64), MySQL Community Server (GPL) administrado
con MySQL Workbench 26.7.0 y MySQL Shell 26.7.1.
_Pendiente completar:_ procesador y RAM del equipo, y la versión exacta del
servidor MySQL.

## 5. Compatibilidad

- Las pruebas se ejecutan en Windows (NetBeans y Maven local) y en Linux
  (GitHub Actions, `ubuntu-latest`) con Java 17.
- La conexión usa JDBC estándar (`mysql-connector-j`) sin funciones propias de
  una versión de MySQL.
- No se probó con otras versiones de MySQL ni con otros sistemas operativos de
  escritorio.

## 6. Características no evaluadas a fondo

- **Usabilidad:** no hay pruebas con usuarios reales.
- **Eficiencia (uso de recursos):** no se midió memoria ni CPU; no hay índices
  adicionales en las tablas más consultadas.

## 7. Referencias

- ISO/IEC 25010: modelo de calidad del producto de software.
- ISO/IEC 25023: medidas de calidad del producto (cómo medir cada característica).
