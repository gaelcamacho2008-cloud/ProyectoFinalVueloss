# ✈️ SkyTravel – Sistema de Gestión de Vuelos

Aplicación de escritorio en **Java (Swing)** para administrar una aerolínea: vuelos, aviones, rutas, pasajeros, reservas, tiquetes y equipaje. Usa una base de datos **MySQL** y sigue el patrón **MVC con DAO**.

Tiene dos tipos de uso:

- **Pasajero:** busca vuelos, elige asiento y equipaje, paga y consulta su reserva.
- **Administrador:** inicia sesión y gestiona toda la operación.

Proyecto desarrollado en **TodoCode Academy**.

---

## 📋 Funcionalidades

### Pasajero (menú principal)
- **Comprar tiquete:** buscar vuelo, registrar pasajero, seleccionar asiento y equipaje, y pagar.
- **Consultar reserva.**
- Consultar aerolíneas y sus aviones (solo lectura).

### Administrador (inicio de sesión)
- **Vuelos:** crear, editar, eliminar y buscar; ver asientos ocupados.
- **Aviones:** crear aviones con hasta 3 clases de cabina (Primera, Segunda y Económica), cada una con sus filas y distribución de asientos.
- **Aerolíneas, aeropuertos y rutas.**
- **Usuarios:** crear, editar, eliminar y listar con filtro.
- **Pasajeros, reservas y equipaje.**

### Reglas de negocio principales
- **Vuelos:**
  - Validación de formato de fecha (`AAAA-MM-DD`) y de hora (24 h).
  - La llegada debe ser posterior a la salida y la duración debe ser coherente con la ruta.
  - Un avión no puede tener dos vuelos que se crucen y necesita mínimo 45 minutos entre vuelos.
  - El avión debe estar en la ciudad de origen del vuelo.
  - El estado cambia solo (Programado → En vuelo → Finalizado) según la hora de Colombia.
  - Un vuelo con tiquetes o reservas no se puede eliminar.
- **Asientos:** un pasajero no puede tener dos asientos en el mismo vuelo y un asiento solo puede tenerlo un pasajero.
- **Usuarios:** siempre debe quedar al menos un administrador activo.

---

## 🛠️ Tecnologías

| Componente | Tecnología |
|---|---|
| Lenguaje | Java 17 |
| Interfaz gráfica | Swing (+ JCalendar 1.4 para fechas) |
| Base de datos | MySQL (base `gestion_vuelos`) |
| Driver | MySQL Connector/J 9.7.0 |
| Construcción | Maven |
| Pruebas | JUnit 5 (5.10.2) |
| IDE | Apache NetBeans |
| Arquitectura | MVC + DAO |

---

## 📁 Estructura del repositorio

```
ProyectoFinalVueloss/
├── pom.xml                     Configuración de Maven
├── nbactions.xml               Hace que Run (F6) abra vista.MenuPrincipal en NetBeans
├── sql/                        Scripts de la base de datos
├── docs/                       Documentación del proyecto
└── src/
    ├── main/
    │   ├── java/
    │   │   ├── controlador/    Lógica y validaciones
    │   │   ├── modelo/         Entidades, conexión y utilidades
    │   │   │   └── dao/        Acceso a datos (MySQL)
    │   │   └── vista/          Ventanas Swing
    │   └── resources/images/   Imágenes de la interfaz
    └── test/java/modelo/       Pruebas JUnit 5
```

---

## ⚙️ Requisitos

- **JDK 17** o superior.
- **Maven 3.8+** (o el Maven integrado de NetBeans).
- **MySQL Server** en ejecución en `localhost:3306`.
- **Git**, para clonar el repositorio.

---

## 🚀 Instalación y ejecución

### 1. Clonar el repositorio

```bash
git clone https://github.com/gaelcamacho2008-cloud/ProyectoFinalVueloss.git
cd ProyectoFinalVueloss
```

### 2. Crear la base de datos

Ejecuta los scripts de la carpeta `sql/` sobre tu servidor MySQL **en este orden**:

| Orden | Script | Para qué sirve |
|---|---|---|
| 1 | `schema.sql` | Crea la base `gestion_vuelos`, las tablas y un usuario administrador de ejemplo |
| 2 | `arreglar_equipaje.sql` | Completa las columnas de la tabla `equipaje` (se puede ejecutar varias veces) |
| 3 | `datos_prueba.sql` | *(Opcional)* Carga un vuelo de prueba Bogotá → Medellín con 46 asientos |
| 4 | `actualizar_estados_vuelos.sql` | *(Opcional)* Evento de MySQL que actualiza los estados de los vuelos cada minuto aunque la app esté cerrada |
| 5 | `un_asiento_por_pasajero.sql` | *(Opcional)* Refuerza dentro de MySQL la regla de un asiento por pasajero |

### 3. Configurar la conexión

La aplicación lee el usuario y la contraseña de MySQL desde **variables de entorno** (no van en el código):

| Variable | Descripción |
|---|---|
| `DB_USER` | Usuario de MySQL (por defecto `gestion_app`) |
| `DB_PASS` | Contraseña de ese usuario (obligatoria) |

Se recomienda crear un usuario limitado en MySQL en lugar de usar `root`:

```sql
CREATE USER 'gestion_app'@'localhost' IDENTIFIED BY 'tu_clave';
GRANT SELECT, INSERT, UPDATE, DELETE ON gestion_vuelos.* TO 'gestion_app'@'localhost';
```

En NetBeans puedes definirlas en **Project Properties > Actions > Run Project** agregando `Env.DB_USER=gestion_app` y `Env.DB_PASS=tu_clave`, o en las variables de entorno de tu sistema.

> ⚠️ No subas contraseñas reales al repositorio.

### 4. Ejecutar

**Con Maven:**

```bash
mvn compile exec:java
```

**Con el JAR ejecutable** (incluye el driver de MySQL y JCalendar):

```bash
mvn package
java -jar target/ProyectoFinal_Vuelos-1.0-ejecutable.jar
```

**Desde NetBeans:** **File > Open Project**, selecciona la carpeta del proyecto y pulsa **Run Project (F6)**.

### 5. Iniciar sesión como administrador

En el menú principal pulsa **Iniciar Sesión (Admin)**. El script `schema.sql` crea una cuenta de administrador de ejemplo llamada `admin`.

> **Seguridad:** antes de usar el proyecto, cambia la contraseña inicial definida en `sql/schema.sql` por una propia y segura. No publiques contraseñas reales ni reutilices credenciales de ejemplo. Las contraseñas se guardan como hash BCrypt (mínimo 8 caracteres al crear o cambiar una); la contraseña inicial se convierte a hash automáticamente en el primer inicio de sesión. Tras 5 intentos fallidos el botón de ingreso se bloquea 30 segundos.

---

## 🧪 Pruebas

El proyecto tiene pruebas unitarias con JUnit 5 y pruebas funcionales manuales.

```bash
mvn test                          # todas las pruebas
mvn test -Dtest=RelojTest         # una sola clase
```

Los reportes quedan en `target/surefire-reports/`.

| Clase de prueba | Qué cubre |
|---|---|
| `UsuarioControladorTest` | Validaciones de usuarios y protección del último administrador (29 pruebas) |
| `LoginTest` | Inicio de sesión |
| `RelojTest` | Manejo de horas y reloj de Colombia |
| `DuracionRutaTest` | Formatos de duración de rutas |
| `ReservaTest` | Reservas |
| `TiqueteTest` | Tiquetes |
| `SeccionCabinaTest` | Clases de cabina de los aviones |

Las pruebas funcionales de Gestión de Vuelos (10 casos) están en el documento de testing. En la versión 1.0 de ese documento se reportaron dos defectos:

- **CP-VUELO-09:** al cambiar el avión de un vuelo existente, el mapa de asientos no se regenera.
- **CP-VUELO-10:** el campo «Número de vuelo» no valida caracteres especiales.

---

## 🔐 Calidad y seguridad (ISO/IEC 25010)

- **Credenciales:** la clave de la base de datos se lee de la variable de entorno `DB_PASS` (y el usuario de `DB_USER`); no se guarda en el código.
- **Responsabilidad:** `modelo/Auditoria.java` registra en `logs/auditoria.0.log` quién hizo qué y cuándo (login, compras, altas, cambios y bajas de vuelos y usuarios).
- **Tiempo de respuesta:** el mismo registro anota cuántos milisegundos tardan el inicio de sesión, el listado de vuelos y la compra de tiquetes.
- La carpeta `logs/` no se sube a GitHub (está en `.gitignore`).

El detalle y las evidencias por característica están en [docs/calidad-ISO-25010.md](docs/calidad-ISO-25010.md).

---

## 📚 Documentación

- [Proceso de testing](docs/proceso-testing.md)
- [Evaluación de calidad ISO/IEC 25010](docs/calidad-ISO-25010.md)
- [Documento de testing (PDF)](docs/Documentacion_Testing_Vuelos_y_Usuario_TodoCode.pdf)
- [Cómo subir el proyecto a GitHub con NetBeans](docs/subir-a-github-con-netbeans.md)

---

## 👥 Autores

- **Gael Camacho** – [@gaelcamacho2008-cloud](https://github.com/gaelcamacho2008-cloud)
- **Kevin Carvajal**
