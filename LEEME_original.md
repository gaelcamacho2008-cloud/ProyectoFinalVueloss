# ProyectoFinal_Vuelos_mvc — CORREGIDO

Proyecto NetBeans completo, listo para abrir o para ejecutar directo con
el .jar. Incluye todo lo corregido hasta ahora.

## Cómo abrirlo en NetBeans

1. Descomprime el ZIP.
2. NetBeans -> File -> Open Project -> carpeta `ProyectoFinal_Vuelos_mvc`.
3. Clic derecho -> **Clean and Build**.
4. Clic derecho -> **Run**.

## Cómo correrlo sin NetBeans

```
java -jar ProyectoFinal_Vuelos_ejecutable.jar
```

Necesitas Java instalado y tu MySQL corriendo. Antes de usarlo, ejecuta
`arreglar_equipaje.sql` sobre la base `gestion_vuelos`.

---

## Novedad de esta versión: Primera / Segunda / Económica

Pantalla: **Administrador -> Crear avión** (`vista/CrearAvion.java`).

Ahora, al crear un avión nuevo, puedes armar hasta 3 clases de cabina:

| Clase      | Checkbox     | Tamaño del asiento | Uso típico          |
|------------|--------------|---------------------|----------------------|
| Primera    | opcional     | grande (dorado)      | pocos asientos       |
| Segunda    | opcional     | mediano (azul)        | más que primera      |
| Económica  | siempre incluida | pequeño (verde)  | muchos asientos       |

Cada clase tiene su propio campo de **Filas** y **Distribución**
(las letras son asientos, el guion `-` es el pasillo). Por ejemplo:

- Primera: 3 filas, `A-B` → 6 asientos grandes.
- Segunda: 5 filas, `AB-CD` → 20 asientos medianos.
- Económica: 20 filas, `ABC-DEF` → 120 asientos pequeños.

La numeración de filas es continua entre clases (Primera ocupa las
filas 1-3, Segunda 4-8, Económica 9-28...), así que los números de
asiento nunca se repiten dentro del mismo avión.

Al presionar **VER CONFIGURACIÓN** se dibuja la cabina completa con los
3 bloques, cada uno con su color y tamaño. **GUARDAR AVIÓN** valida cada
clase por separado y guarda todo (avión + asientos + configuración) en
una sola transacción — si algo falla, no queda nada a medias.

Si seleccionas un avión ya guardado en el combo de la izquierda, sus
clases se cargan automáticamente en los 3 bloques (los aviones viejos,
creados antes de este cambio, se muestran completos en el bloque de
Económica, con el checkbox de Primera/Segunda sin marcar).

### Importante sobre "Gestión de Aviones"

El botón **Administrador -> Gestión de Aviones** abre una pantalla
distinta (`vista/GestionAviones.java`) que **no se tocó** en esta
actualización. Esa pantalla:

- Sí permite **crear** aviones, pero solo con una clase (Económica),
  sin las 3 clases nuevas.
- **No tiene edición ni eliminación** de aviones — nunca la tuvo, en
  ningún punto del proyecto original. Solo es crear + ver.

Si quieres que esa pantalla también soporte las 3 clases, o que se le
agregue edición/eliminación real de aviones, dímelo y lo hago en la
próxima entrega (esa pantalla tiene un archivo `.form` de NetBeans, así
que el cambio toma un poco más de cuidado).

---

## Corrección: error "Truncated incorrect time value: '9:00pm'"

Al abrir Gestión de Vuelos salía *"Error al cargar vuelos: Data truncation:
Truncated incorrect time value: '9:00pm'"*. Pasaba cuando un vuelo antiguo tenía
la hora guardada como texto en formato 12 horas (`9:00pm`) y MySQL no la podía
interpretar al actualizar los estados.

Ahora la actualización de estados lee las horas en Java (`Reloj.parseHora`), que
entiende `21:00`, `9:00`, `9:00pm`, `9:00 PM`, `9:00 p.m.` y `9pm`, y **convierte
automáticamente** las horas antiguas al formato `HH:MM` en la base de datos. Al
escribir una hora en el formulario también se acepta `9:00 pm` y se guarda como `21:00`.

---

## Novedad: un pasajero solo puede ocupar un asiento por vuelo

Regla: un pasajero **no puede tener dos asientos en el mismo vuelo** y un
asiento **solo lo puede tener un pasajero**. Una reserva Cancelada/Anulada no
cuenta (ya no ocupa asiento). Se valida en `ReservaControlador`:

| Dónde | Qué hace |
|-------|----------|
| Buscar vuelo (pasajero) | Al elegir el vuelo, si el pasajero ya tiene reserva activa en él, se avisa con el número de reserva y de asiento y no se continúa. |
| Selección de asiento | Se revisa otra vez justo antes de apartar el asiento. |
| Pago | Se revisa otra vez antes de cobrar y antes de crear la reserva. |
| Crear / editar reserva | `ReservaControlador.crear/actualizar` (y `ConsultaReservaControlador`) rechazan una segunda reserva del mismo pasajero en el vuelo, un asiento ya asignado a otro pasajero y un asiento que no es del vuelo del tiquete. |
| Asiento "fantasma" | Si el pasajero elige asiento y abandona la compra (VOLVER o cerrar la ventana antes de pagar), el asiento se libera. Antes quedaba Ocupado sin dueño. |

**Opcional:** `un_asiento_por_pasajero.sql` trae consultas para encontrar
duplicados que ya existan, triggers que aplican la misma regla dentro de MySQL
y la consulta para liberar asientos fantasma antiguos.

Archivos nuevos o modificados: `ReservaDAO`, `ReservaControlador`,
`ConsultaReservaControlador`, `CompraTiquete`, `BuscarVuelo_Pasajero`,
`SeleccionarAsiento`, `SeleccionarEquipaje_Pasajero`, `Pago`,
`un_asiento_por_pasajero.sql` y el `.jar` ejecutable.

---

## Novedad: validaciones de fecha y hora de los vuelos

Todo se valida en `VueloControlador` (pantalla **Administrador -> Gestión de
Vuelos**) y las horas se comparan con el reloj de Colombia (`modelo/Reloj.java`),
no con el del servidor MySQL ni el del computador.

| Validación | Qué hace |
|------------|----------|
| Formato de hora | Solo `HH:MM` de 24 horas (`8:30` se guarda como `08:30`). Año entre 2000 y 2100; las fechas imposibles como `2026-13-45` se rechazan. |
| Salida en el pasado | No se puede crear un vuelo cuya salida ya pasó. |
| Estado coherente | El estado debe coincidir con la hora: antes de la salida = Programado, entre salida y llegada = En vuelo, después de la llegada = Finalizado. Cancelado se respeta siempre. |
| Cambio de estado automático | Programado pasa a En vuelo en la hora de salida; En vuelo/Programado pasan a Finalizado en la hora de llegada (el avión queda libre). |
| Duración vs ruta | El vuelo no puede durar menos que la duración de la ruta ni más de esa duración + 3 horas (`MARGEN_MAX_SOBRE_DURACION`). Máximo 24 horas. La duración de la ruta se escribe como `1:30`, `1h 30m`, `2h`, `45 min`, `1.5 horas` (`modelo/DuracionRuta.java`). |
| Avión ocupado | El avión no puede tener otro vuelo que se cruce. |
| Tiempo entre vuelos | Mínimo 45 minutos entre que un avión aterriza y vuelve a despegar (`MINUTOS_ENTRE_VUELOS`). |
| Ubicación del avión | El avión debe estar en la ciudad de origen: el vuelo anterior del avión tiene que haber aterrizado ahí, y el siguiente vuelo programado debe salir de donde este termina. |
| Venta de tiquetes | La búsqueda solo muestra vuelos Programados que aún no han salido. Al elegir el vuelo y justo antes de pagar se revalida (salió, finalizó o se canceló mientras la ventana estaba abierta). La venta cierra a la hora de salida (`MINUTOS_CIERRE_VENTA`). |
| Rutas | Al crear/editar una ruta, la duración debe ser un tiempo válido (ver formatos arriba). |

**Opcional:** `actualizar_estados_vuelos.sql` crea un evento de MySQL que
actualiza los estados cada minuto aunque la aplicación esté cerrada.

Archivos nuevos o modificados en esta entrega:
- `src/modelo/Reloj.java` (nuevo)
- `src/modelo/DuracionRuta.java` (nuevo)
- `src/modelo/dao/VueloDAO.java`
- `src/controlador/VueloControlador.java`
- `src/controlador/RutaControlador.java`
- `src/vista/GestionVuelos.java` (fechas estrictas)
- `src/vista/BuscarVuelo_Pasajero.java`
- `src/vista/Pago.java`
- `src/vista/CompraTiquete.java`
- `actualizar_estados_vuelos.sql` (nuevo)
- `ProyectoFinal_Vuelos_ejecutable.jar` (reconstruido con estos cambios)

---

## Todo lo corregido hasta ahora (resumen completo)

1. **Error "Unknown column v.fkid_avion_vuelo"**: corregido en `VueloDAO.java`.
2. **Consulta de aerolíneas del pasajero** (solo lectura), con los
   aviones de cada aerolínea: `vista/ConsultarAerolineas_Pasajero.java`.
3. **Tabla `equipaje`** con columnas faltantes: `arreglar_equipaje.sql`.
4. **Primera / Segunda / Económica** en Crear Avión (esta entrega).

Archivos nuevos o modificados en total:
- `src/modelo/dao/VueloDAO.java`
- `src/modelo/dao/AvionDAO.java`
- `src/modelo/SeccionCabina.java` (nuevo)
- `src/controlador/AerolineaControlador.java`
- `src/controlador/AvionControlador.java`
- `src/vista/BuscarVuelo_Pasajero.java`
- `src/vista/ConsultarAerolineas_Pasajero.java` (nuevo)
- `src/vista/CrearAvion.java` (reescrito)
- `nbproject/project.properties` (rutas de librerías corregidas)
