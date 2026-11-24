# Proceso de Testing – Software de Gestión de Vuelos

**TodoCode Academy** · Módulos de Gestión de Vuelos y Usuario · Versión 1.0 · 23/10/2026

Este documento resume el proceso de pruebas aplicado al software de gestión de vuelos: pruebas funcionales manuales del módulo de **Gestión de Vuelos** y pruebas unitarias automatizadas del módulo **Usuario**.

---

## 1. Descripción del sistema

Aplicación de escritorio que administra la operación aérea (vuelos y usuarios) mediante una interfaz gráfica conectada a una base de datos **MySQL**. El acceso está controlado por un módulo de inicio de sesión que permite entrar solo a usuarios registrados y activos.

### Gestión de Vuelos

Desde la ventana `GestionVuelos`, el administrador puede registrar, editar, eliminar y consultar vuelos.

- `VueloControlador` valida campos obligatorios, formato de fechas y horas, coherencia entre la duración de la ruta y la del vuelo, estado según el reloj de Colombia, y disponibilidad y ubicación del avión.
- `VueloDAO` guarda los datos en MySQL.
- Al guardar un vuelo se generan sus asientos a partir del avión asignado.
- Un vuelo **no** puede eliminarse si ya tiene tiquetes o reservas.

---

## 2. Pruebas funcionales – Gestión de Vuelos

Se definieron **10 casos de prueba**: 8 aprobados y 2 fallidos. Todos se ejecutaron el 23/10/2026. Responsable: Programador Kevin Carvajal.

| ID | Caso | Resultado esperado | Estado |
|---|---|---|---|
| CP-VUELO-01 | Crear un vuelo con datos válidos | Mensaje «Vuelo guardado correctamente», vuelo en la tabla y asientos generados | ✅ Aprobado |
| CP-VUELO-02 | Editar un vuelo existente (hora de llegada) | Mensaje «Vuelo actualizado correctamente» y cambio persistido | ✅ Aprobado |
| CP-VUELO-03 | Eliminar un vuelo sin tiquetes ni reservas | Mensaje «Vuelo eliminado correctamente» y vuelo fuera de la tabla | ✅ Aprobado |
| CP-VUELO-04 | Buscar vuelos por filtro de texto («Medell») | Solo vuelos con coincidencia parcial en número, origen o destino | ✅ Aprobado |
| CP-VUELO-05 | Hora de llegada anterior a la de salida | Mensaje «La hora de llegada debe ser posterior a la hora de salida.» y no se guarda | ✅ Aprobado |
| CP-VUELO-06 | Fecha de salida con formato inválido (`2026-13-45`) | Mensaje «Fecha inválida ('2026-13-45'). Use AAAA-MM-DD.» y no se guarda | ✅ Aprobado |
| CP-VUELO-07 | Avión con un vuelo que se cruza en el horario | Mensaje «El avión seleccionado ya tiene un vuelo en ese horario» con detalle del vuelo en conflicto | ✅ Aprobado |
| CP-VUELO-08 | Eliminar un vuelo que ya tiene tiquetes | Mensaje «No se puede eliminar el vuelo: ya tiene tiquetes o reservas asociados.» | ✅ Aprobado |
| CP-VUELO-09 | Cambiar el avión al editar un vuelo | Los asientos se regeneran según el nuevo avión | ❌ Reprobado |
| CP-VUELO-10 | Número de vuelo con caracteres inválidos (`@@##!!`) | Mensaje de formato inválido y rechazo del registro | ❌ Reprobado |

### Estructura de cada caso

Cada caso se documentó con: identificador, descripción, precondiciones, datos de entrada, pasos a seguir, resultado esperado, resultado obtenido, estado, fecha y hora de ejecución y responsable.

### Ejemplo: CP-VUELO-01 (crear vuelo válido)

- **Precondiciones:** existe la ruta «1 - Bogotá -> Medellín» (1 hora), el avión «1 - Airbus A320» sin vuelos ese día y no existe el vuelo AV-101.
- **Datos de entrada:** AV-101, Nacional, salida 2026-11-15 08:00, llegada 2026-11-15 09:10, estado Programado.
- **Pasos:** iniciar sesión como administrador, abrir Gestión de Vuelos, diligenciar el formulario y pulsar GUARDAR.
- **Resultado:** el sistema mostró el mensaje de éxito, el vuelo apareció en la tabla y se generaron sus asientos.

### Evidencias de los casos aprobados

**CP-VUELO-01 – Crear un vuelo con datos válidos:** el sistema muestra «Vuelo guardado correctamente».

![CP-VUELO-01: vuelo guardado correctamente](imagenes-testing/cp-vuelo-01-crear.png)

**CP-VUELO-02 – Editar un vuelo existente:** el sistema muestra «Vuelo actualizado correctamente».

![CP-VUELO-02: vuelo actualizado correctamente](imagenes-testing/cp-vuelo-02-editar.png)

**CP-VUELO-03 – Eliminar un vuelo sin tiquetes ni reservas:** el sistema muestra «Vuelo eliminado correctamente».

![CP-VUELO-03: vuelo eliminado correctamente](imagenes-testing/cp-vuelo-03-eliminar.png)

**CP-VUELO-04 – Buscar vuelos por filtro de texto («medell»):** la tabla solo muestra vuelos con coincidencia en origen o destino.

![CP-VUELO-04: búsqueda por texto](imagenes-testing/cp-vuelo-04-buscar.png)

**CP-VUELO-05 – Hora de llegada anterior a la de salida:** el sistema rechaza el registro con el mensaje de validación.

![CP-VUELO-05: hora de llegada inválida](imagenes-testing/cp-vuelo-05-hora-invalida.png)

**CP-VUELO-06 – Fecha de salida con formato inválido:** el sistema muestra «Fecha inválida ('2026-13-45'). Use AAAA-MM-DD.»

![CP-VUELO-06: fecha inválida](imagenes-testing/cp-vuelo-06-fecha-invalida.png)

**CP-VUELO-07 – Avión con un vuelo que se cruza en el horario:** el sistema informa el vuelo en conflicto y cuándo quedará libre el avión.

![CP-VUELO-07: cruce de horario del avión](imagenes-testing/cp-vuelo-07-cruce-horario.png)

**CP-VUELO-08 – Eliminar un vuelo que ya tiene tiquetes:** el sistema impide la eliminación.

![CP-VUELO-08: no se puede eliminar un vuelo con tiquetes](imagenes-testing/cp-vuelo-08-eliminar-con-tiquetes.png)

---

## 3. Defectos encontrados

### 🐞 CP-VUELO-09: el mapa de asientos no se actualiza al cambiar de avión

- **Situación:** el vuelo WG131 estaba asignado al Airbus A321 (6 asientos por fila: A, B, C | D, E, F). Se editó para usar el avión «20 - Airbus A32333».
- **Esperado:** el sistema regenera la estructura de asientos según el nuevo avión.
- **Obtenido:** la interfaz confirma la edición, pero al abrir **VER ASIENTOS OCUPADOS** el mapa sigue mostrando la distribución del avión original.
- **Causa probable:** al editar un vuelo no se sincronizan los asientos con el avión seleccionado.

**Paso 1:** el vuelo WG131 está registrado originalmente con el avión Airbus A321.

![CP-VUELO-09 paso 1: vuelo WG131 con Airbus A321](imagenes-testing/cp-vuelo-09-paso1-vuelo-original.png)

**Paso 2:** al hacer clic en «Ver Asientos Ocupados» se despliega la cabina del Airbus A321.

![CP-VUELO-09 paso 2: mapa de asientos del A321](imagenes-testing/cp-vuelo-09-paso2-asientos-a321.png)

**Paso 3:** se edita el vuelo cambiando el avión a Airbus A32333 y el sistema confirma la edición.

![CP-VUELO-09 paso 3: cambio de avión a Airbus A32333](imagenes-testing/cp-vuelo-09-paso3-cambio-avion.png)

**Paso 4 (defecto):** al volver a abrir «Ver Asientos Ocupados», el mapa de cabina no se regeneró y sigue igual al del avión original.

![CP-VUELO-09 paso 4: el mapa de asientos no cambió](imagenes-testing/cp-vuelo-09-paso4-asientos-sin-cambio.png)

### 🐞 CP-VUELO-10: no se valida el formato del número de vuelo

- **Situación:** se ingresó `@@##!!` como número de vuelo, con el resto de datos válidos.
- **Esperado:** advertencia de formato inválido y rechazo del registro.
- **Obtenido:** el sistema insertó el vuelo y mostró «Vuelo guardado correctamente».
- **Causa probable:** `VueloControlador` no valida el patrón del número de vuelo (por ejemplo, dos letras seguidas de dígitos, como `AV-101`).

![CP-VUELO-10: el sistema acepta el número de vuelo @@##!!](imagenes-testing/cp-vuelo-10-numero-invalido-aceptado.png)

---

## 4. Pruebas unitarias – Módulo Usuario

- **Clase probada:** `UsuarioControlador`
- **Clase de pruebas:** `UsuarioControladorTest`
- **Framework:** JUnit 5 (Jupiter) con pruebas parametrizadas
- **Resultado final:** `Tests run: 29, Failures: 0, Errors: 0, Skipped: 0` · **BUILD SUCCESS** ✅

Se dividen en dos partes:

1. **Validaciones previas a la base de datos:** el controlador rechaza datos inválidos (nombre, rol o contraseña vacíos) antes de tocar MySQL, por lo que no necesitan conexión.
2. **Pruebas con un DAO falso (`DaoFalso`):** simulan la base de datos para verificar la regla de negocio *«siempre debe haber al menos un administrador activo»* y que el controlador llame correctamente al DAO.

### Preparación

```java
class UsuarioControladorTest {

    private final UsuarioControlador controlador = new UsuarioControlador();

    private Usuario usuario(String nombre, String clave, String rol) {
        return new Usuario(1, nombre, clave, rol, "Activo");
    }
}
```

`DaoFalso` extiende `UsuarioDAO` y sobrescribe sus métodos para no usar MySQL: cuenta cuántas veces se ejecutó cada operación y permite configurar el escenario (si el usuario es administrador activo, cuántos otros administradores existen y si se simula una falla de conexión). El método `preparar()` (`@BeforeEach`) crea un DAO y un controlador nuevos antes de cada prueba.

### Detalle de las 29 pruebas

| # | Prueba | Qué verifica |
|---|---|---|
| 1–3 | `guardarRechazaNombreVacio` | Nombre `null`, vacío o solo espacios lanza `IllegalArgumentException` con «nombre de usuario» |
| 4–6 | `guardarRechazaRolVacio` | Rol `null`, vacío o solo espacios lanza `IllegalArgumentException` con «rol» |
| 7–9 | `guardarRechazaContrasenaVacia` | Contraseña `null`, vacía o solo espacios lanza `IllegalArgumentException` con «contraseña» |
| 10 | `actualizarRechazaNombreVacio` | Actualizar con nombre en blanco se rechaza |
| 11 | `actualizarRechazaRolNulo` | Actualizar con rol `null` se rechaza |
| 12 | `actualizarExigeContrasenaSoloSiSeQuiereCambiar` | Con `cambiarContrasena = true`, una contraseña vacía se rechaza |
| 13 | `eliminarUltimoAdministradorActivoSeRechaza` | No se puede eliminar al último administrador activo (`IllegalStateException`) |
| 14 | `eliminarAdministradorActivoSiHayOtrosSePermite` | Se permite eliminar a un administrador si hay otros activos |
| 15 | `eliminarUsuarioQueNoEsAdminActivoSePermite` | Un usuario que no es administrador activo se elimina sin restricciones |
| 16 | `eliminarPropagaErrorDeBaseDeDatos` | Una falla de la base de datos se propaga y no se elimina nada |
| 17 | `quitarRolAdminAlUltimoAdministradorSeRechaza` | No se puede quitar el rol de administrador al último administrador activo |
| 18 | `inactivarAlUltimoAdministradorSeRechaza` | No se puede inactivar al último administrador activo |
| 19 | `quitarRolAdminSiHayOtrosAdministradoresSePermite` | Se permite quitar el rol si existen otros administradores activos |
| 20 | `seguirSiendoAdminActivoNoConsultaLaProteccion` | Si sigue siendo administrador activo no se consulta la protección |
| 21 | `rolAdministradorSeReconoceSinImportarMayusculasNiEspacios` | El rol `" administrador "` y el estado `"ACTIVO"` se reconocen sin importar mayúsculas ni espacios |
| 22 | `estadoNuloSeTrataComoNoActivoYConsultaLaProteccion` | Un estado `null` se trata como «no activo» y sí consulta la protección |
| 23 | `actualizarUsuarioNormalNoBloqueaNada` | Actualizar un empleado inactivo no tiene bloqueos |
| 24 | `actualizarSinCambiarContrasenaPermiteContrasenaNula` | Con `cambiarContrasena = false` la contraseña puede ser `null` |
| 25 | `actualizarConCambioDeContrasenaLoIndicaAlDao` | Con `cambiarContrasena = true` se le indica al DAO actualizar la contraseña |
| 26 | `guardarUsuarioValidoLlamaAlDao` | Un usuario válido se inserta exactamente una vez |
| 27 | `guardarUsuarioInvalidoNoLlegaAlDao` | Con datos vacíos el DAO nunca recibe la inserción |
| 28 | `guardarValidaPrimeroElNombreLuegoElRolYLuegoLaContrasena` | Orden de validación: nombre, rol y contraseña |
| 29 | `listarPasaElFiltroAlDao` | El filtro de búsqueda se pasa tal cual al DAO |

### Ejemplo: protección del último administrador

```java
@Test
void eliminarUltimoAdministradorActivoSeRechaza() {
    dao.esAdminActivo = true;
    dao.otrosAdminsActivos = 0;
    IllegalStateException e = assertThrows(IllegalStateException.class,
            () -> conDao.eliminarUsuario(1));
    assertTrue(e.getMessage().contains("al menos un administrador activo"));
    assertEquals(0, dao.eliminados);
}
```

### Cómo ejecutarlas en NetBeans

1. Clic derecho sobre `UsuarioControladorTest`.
2. **Test File**.
3. Verificar en la ventana de resultados: **All 29 tests passed**.

### Evidencia de la ejecución

Resultado de Maven: 29 pruebas ejecutadas, 0 fallos, 0 errores y **BUILD SUCCESS**. Es la misma evidencia para las 29 pruebas, porque se ejecutan juntas en `UsuarioControladorTest`.

![Resultado de Maven: 29 pruebas, 0 fallos, BUILD SUCCESS](imagenes-testing/pruebas-unitarias-maven.png)

Resultado en la ventana de pruebas de NetBeans: **Tests passed: 100,00 %**.

![NetBeans: All 29 tests passed](imagenes-testing/pruebas-unitarias-netbeans.png)

---

## 5. Resumen de resultados

| Tipo de prueba | Total | Aprobadas | Falladas |
|---|---|---|---|
| Funcionales (Gestión de Vuelos) | 10 | 8 | 2 |
| Unitarias (Módulo Usuario) | 29 | 29 | 0 |

### Pendientes

- Corregir CP-VUELO-09: regenerar los asientos al cambiar el avión de un vuelo.
- Corregir CP-VUELO-10: validar el formato del número de vuelo antes de guardar.
- Repetir ambos casos de prueba tras la corrección (pruebas de regresión).

---

## Autor de las pruebas

Programador Kevin Carvajal · TodoCode Academy
