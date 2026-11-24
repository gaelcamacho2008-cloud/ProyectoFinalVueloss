# ProyectoFinal_Vuelos — versión Maven

Migración del proyecto NetBeans/Ant a Maven. La lógica del programa no cambió
(ver `LEEME_original.md` para el historial de funciones y correcciones).

## Requisitos
- JDK 17 o superior
- Maven 3.8+ (o el Maven integrado de NetBeans / IntelliJ / Eclipse)
- MySQL corriendo, base `gestion_vuelos` (scripts en `sql/`; empieza con `schema.sql`)

## Comandos

| Quiero…                         | Comando                          |
|---------------------------------|----------------------------------|
| Compilar                        | `mvn compile`                    |
| **Correr las pruebas (JUnit 5)**| `mvn test`                       |
| Una sola clase de prueba        | `mvn test -Dtest=RelojTest`      |
| Un solo método                  | `mvn test -Dtest=RelojTest#parseHoraInvalidas` |
| Generar los JAR                 | `mvn package`                    |
| Generar JAR sin correr pruebas  | `mvn package -DskipTests`        |
| Ejecutar la aplicación          | `mvn compile exec:java`          |
| Limpiar                         | `mvn clean`                      |

`mvn package` produce en `target/`:
- `ProyectoFinal_Vuelos-1.0.jar` → solo tu código
- `ProyectoFinal_Vuelos-1.0-ejecutable.jar` → con driver MySQL y jcalendar incluidos:

```
java -jar target/ProyectoFinal_Vuelos-1.0-ejecutable.jar
```

Los reportes de las pruebas quedan en `target/surefire-reports/`.

## Ejecutar desde NetBeans
`nbactions.xml` hace que **Run Project (F6)** abra `vista.MenuPrincipal`.
Sin ese archivo, NetBeans pasa `-Dexec.mainClass=${packageClassName}` y falla.

## Estructura

```
pom.xml
sql/                        scripts .sql
src/main/java/              controlador, modelo, vista (+ .form de NetBeans)
src/main/resources/images/  imágenes (se empaquetan en el JAR)
src/test/java/modelo/       pruebas JUnit 5
```

## Equivalencias con Ant

| Antes (Ant)                                    | Ahora (Maven)                          |
|------------------------------------------------|----------------------------------------|
| `lib/jcalendar-1.4.jar`                        | dependencia `com.toedter:jcalendar`    |
| `lib/mysql-connector-j-9.7.0.jar.zip`          | dependencia `com.mysql:mysql-connector-j` |
| `lib/junit-platform-console-standalone` + target `-do-test-run` | dependencia `junit-jupiter` + `maven-surefire-plugin` |
| `ProyectoFinal_Vuelos_ejecutable.jar` (a mano) | `maven-shade-plugin` (automático en `package`) |
| `build.xml`, `nbproject/`, `lib/`, `build/`    | ya no se necesitan                     |

## Cambio en el código
`vista/RecursosImagen.java`: la ruta de respaldo de las imágenes pasó de
`src/images/` a `src/main/resources/images/`. En ejecución normal (classpath/JAR)
no hay diferencia.
