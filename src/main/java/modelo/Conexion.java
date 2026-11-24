package modelo;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexion {

    // URL de conexión JDBC para conectar con la base de datos MySQL local llamada "gestion_vuelos" en el puerto 3306
    private static final String RUTA = "jdbc:mysql://localhost:3306/gestion_vuelos";
    // Nombre de usuario para la autenticación en el servidor de base de datos
    private static final String USER = "root";
    // Contraseña de acceso para el usuario de la base de datos
    private static final String PASS = "123456789@";

    // Constructor privado para evitar la instanciación de esta clase de utilidad (patrón Singleton/Clase de utilidad estática)
    private Conexion() {
    }

    // Método estático para establecer y retornar una nueva conexión activa con la base de datos utilizando JDBC
    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(RUTA, USER, PASS);
    }
}
