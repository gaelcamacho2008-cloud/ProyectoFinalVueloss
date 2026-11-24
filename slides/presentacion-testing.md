---
marp: true
theme: default
paginate: true
header: "SkyTravel · Proceso de testing"
footer: "TodoCode Academy"
style: |
  section { font-family: 'Segoe UI', Arial, sans-serif; }
  h1 { color: #1b3a5c; }
  h2 { color: #1b3a5c; }
  table { font-size: 0.75em; }
  section.portada { background: #1b3a5c; color: white; text-align: center; justify-content: center; }
  section.portada h1, section.portada h2 { color: white; }
---

<!-- _class: portada -->
<!-- _paginate: false -->
<!-- _header: "" -->
<!-- _footer: "" -->

# ✈️ SkyTravel
## Proceso de testing del sistema de gestión de vuelos

Módulos de **Gestión de Vuelos** y **Usuario**
TodoCode Academy · Versión 1.0

---

## ¿Qué se probó?

Aplicación de escritorio en **Java (Swing)** con base de datos **MySQL**.

- **Gestión de Vuelos:** crear, editar, eliminar y buscar vuelos.
- **Módulo Usuario:** crear, editar y eliminar usuarios con reglas de negocio.
- **Pruebas funcionales:** 10 casos manuales.
- **Pruebas unitarias:** 29 pruebas automatizadas con JUnit 5.

![w:1050](img/arquitectura.png)

---

## ¿Cómo fue el proceso?

![w:1100](img/flujo-pruebas.png)

Cada caso se documentó con: identificador, precondiciones, datos de entrada, pasos, resultado esperado, resultado obtenido, estado, fecha y responsable.

---

![bg right:42% fit](img/validacion-vuelo.png)

## Validaciones al guardar un vuelo

`VueloControlador` revisa cada regla antes de que `VueloDAO` toque la base de datos.

- Campos obligatorios
- Formato de fecha `AAAA-MM-DD` y hora
- Llegada posterior a la salida
- Duración coherente con la ruta
- Avión sin otro vuelo en ese horario

Si todo es válido, se guarda el vuelo y se **generan sus asientos**.

---

<style scoped>
table { font-size: 0.62em; }
</style>

## Resultados: pruebas funcionales de vuelos

| ID | Caso | Estado |
|---|---|---|
| CP-VUELO-01 | Crear un vuelo con datos válidos | ✅ Aprobado |
| CP-VUELO-02 | Editar un vuelo existente | ✅ Aprobado |
| CP-VUELO-03 | Eliminar un vuelo sin tiquetes ni reservas | ✅ Aprobado |
| CP-VUELO-04 | Buscar vuelos por filtro de texto | ✅ Aprobado |
| CP-VUELO-05 | Hora de llegada anterior a la salida | ✅ Aprobado |
| CP-VUELO-06 | Fecha de salida con formato inválido | ✅ Aprobado |
| CP-VUELO-07 | Avión con un vuelo que se cruza en el horario | ✅ Aprobado |
| CP-VUELO-08 | Eliminar un vuelo que ya tiene tiquetes | ✅ Aprobado |
| CP-VUELO-09 | Cambiar el avión al editar un vuelo | ❌ Reprobado |
| CP-VUELO-10 | Número de vuelo con caracteres inválidos | ❌ Reprobado |

---

## Defectos encontrados

### 🐞 CP-VUELO-09 · Asientos no se regeneran
Al cambiar el avión de un vuelo (A321 → A32333), el sistema confirma la edición pero el mapa de asientos **sigue mostrando el avión anterior**.

### 🐞 CP-VUELO-10 · Número de vuelo sin validar
Con `@@##!!` como número de vuelo, el sistema **guarda el vuelo** y muestra «Vuelo guardado correctamente».

**Siguiente paso:** corregir ambos y repetir las pruebas (regresión).

---

![bg right:42% fit](img/ultimo-administrador.png)

## Pruebas unitarias: módulo Usuario

**29 pruebas · 0 fallas · BUILD SUCCESS** ✅

- Validan nombre, rol y contraseña antes de llegar a la base de datos.
- Usan un **DAO falso** (`DaoFalso`): simula MySQL sin necesitar conexión.
- Verifican la regla clave: **siempre debe haber al menos un administrador activo**.

---

## Resumen

| Tipo de prueba | Total | Aprobadas | Falladas |
|---|---|---|---|
| Funcionales (Gestión de Vuelos) | 10 | 8 | 2 |
| Unitarias (Módulo Usuario) | 29 | 29 | 0 |

### Pendientes
1. Corregir CP-VUELO-09: regenerar los asientos al cambiar el avión.
2. Corregir CP-VUELO-10: validar el formato del número de vuelo.
3. Repetir ambos casos de prueba.
