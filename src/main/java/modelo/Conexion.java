package modelo;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexion {

    // URL de conexión JDBC para conectar con la base de datos MySQL local llamada "gestion_vuelos" en el puerto 3306
    private static final String RUTA = "jdbc:mysql://localhost:3306/gestion_vuelos";
    // Usuario de la base de datos: se toma de la variable de entorno DB_USER (por defecto "gestion_app")
    private static final String USER = System.getenv().getOrDefault("DB_USER", "gestion_app");
    // Contraseña de la base de datos: se toma de la variable de entorno DB_PASS (no se guarda en el código)
    private static final String PASS = System.getenv("DB_PASS");

    // Constructor privado para evitar la instanciación de esta clase de utilidad (patrón Singleton/Clase de utilidad estática)
    private Conexion() {
    }

    // Método estático para establecer y retornar una nueva conexión activa con la base de datos utilizando JDBC
    public static Connection obtenerConexion() throws SQLException {
        if (PASS == null) {
            throw new SQLException("Falta la variable de entorno DB_PASS con la contraseña de la base de datos");
        }
        return DriverManager.getConnection(RUTA, USER, PASS);
    }
}
