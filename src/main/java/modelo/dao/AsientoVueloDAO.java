package modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import modelo.AsientoVuelo;
import modelo.Conexion;

public class AsientoVueloDAO {

    // Genera una fila en asiento_vuelo por cada asiento fisico del avion
    // asignado al vuelo, en estado 'Disponible'. Usa INSERT IGNORE porque
    // asiento_vuelo tiene UNIQUE(fkid_vuelo, fkid_asiento): si el metodo
    // se llama dos veces para el mismo vuelo (por ejemplo al reintentar
    // tras un error), no falla ni duplica asientos.
    // Método para crear y registrar en la base de datos todos los asientos disponibles asociados a un vuelo específico según la aeronave asignada
    public void crearAsientosVuelo(int idVuelo, int idAvion) throws SQLException {

        // Sentencia SQL que inserta de forma segura (ignorando duplicados gracias a la restricción única) los asientos base del avión con estado 'Disponible' para el vuelo
        String sql = "INSERT IGNORE INTO asiento_vuelo (fkid_vuelo, fkid_asiento, estado) "
                + "SELECT ?, a.idasiento, 'Disponible' "
                + "FROM asiento a "
                + "WHERE a.fkid_avion_asiento = ?";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idVuelo);
            ps.setInt(2, idAvion);

            ps.executeUpdate();
        }
    }

    // Consultar los asientos de un vuelo (estado propio de ese vuelo,
    // no del avion), ordenados segun la configuracion de cabina.
    // Método para listar todos los asientos de un vuelo ordenados según la configuración física de la cabina (filas, columnas y pasillos)
    public List<AsientoVuelo> listarPorVuelo(int idVuelo) throws SQLException {

        List<AsientoVuelo> lista = new ArrayList<>();

        // Se trae tambien fila/columna/clase (de configuracion_asiento y
        // asiento) para que la vista pueda dibujar la cabina real del
        // avion, no solo una lista plana de numeros de asiento.
        // Sentencia SQL con uniones (JOIN) para obtener el estado del asiento en el vuelo, sus datos físicos base y su ubicación en la cabina
        String sql = "SELECT av.idasiento_vuelo, av.fkid_vuelo, av.fkid_asiento, "
                + "a.numero_asiento, a.clase_asiento, av.estado, "
                + "ca.fila, ca.columna "
                + "FROM asiento_vuelo av "
                + "INNER JOIN asiento a ON a.idasiento = av.fkid_asiento "
                + "LEFT JOIN configuracion_asiento ca ON ca.fkid_asiento_conf = a.idasiento "
                + "WHERE av.fkid_vuelo = ? "
                + "ORDER BY ca.fila, ca.columna, a.idasiento";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idVuelo);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    AsientoVuelo asiento = new AsientoVuelo();

                    // Mapea los resultados de la consulta relacional a las propiedades del objeto AsientoVuelo
                    asiento.setIdAsientoVuelo(rs.getInt("idasiento_vuelo"));
                    asiento.setIdVuelo(rs.getInt("fkid_vuelo"));
                    asiento.setIdAsiento(rs.getInt("fkid_asiento"));
                    asiento.setNumeroAsiento(rs.getString("numero_asiento"));
                    asiento.setEstado(rs.getString("estado"));
                    asiento.setClaseAsiento(rs.getString("clase_asiento"));
                    asiento.setFila(rs.getInt("fila"));
                    asiento.setColumna(rs.getInt("columna"));

                    lista.add(asiento);
                }
            }
        }

        return lista;
    }

    // Verificar disponibilidad de un asiento en un vuelo especifico
    // Método para verificar mediante una consulta si un asiento en particular se encuentra disponible para un vuelo específico
    public boolean estaDisponible(int idVuelo, int idAsiento) throws SQLException {

        // Sentencia SQL para consultar el estado actual del asiento en el vuelo indicado
        String sql = "SELECT estado FROM asiento_vuelo "
                + "WHERE fkid_vuelo = ? AND fkid_asiento = ?";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idVuelo);
            ps.setInt(2, idAsiento);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getString("estado")
                            .equalsIgnoreCase("Disponible");
                }
            }
        }

        return false;
    }

    // Ocupar un asiento para un vuelo especifico (no afecta otros vuelos
    // del mismo avion). Devuelve false si ya estaba ocupado (carrera con
    // otro pasajero) o si no existe esa fila (asientos no generados aun).
    // Método para cambiar el estado de un asiento a 'Ocupado' previniendo condiciones de carrera con otros pasajeros concurrentes
    public boolean ocuparAsiento(int idVuelo, int idAsiento) throws SQLException {

        // Sentencia SQL de actualización condicionada que solo efectúa el cambio si el asiento sigue en estado 'Disponible'
        String sql = "UPDATE asiento_vuelo "
                + "SET estado = 'Ocupado' "
                + "WHERE fkid_vuelo = ? AND fkid_asiento = ? "
                + "AND estado = 'Disponible'";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idVuelo);
            ps.setInt(2, idAsiento);

            // Retorna true si la actualización afectó al menos una fila (es decir, el asiento pudo ser reservado exitosamente)
            return ps.executeUpdate() > 0;
        }
    }

    // Nombre del pasajero que tiene reservado un asiento de un vuelo
    // (reserva activa: no Cancelada ni Anulada). Devuelve null si el
    // asiento esta marcado Ocupado pero todavia no tiene reserva (por
    // ejemplo, alguien lo eligio y aun no termina de pagar).
    // Método para consultar los datos del pasajero (nombre, tipo y número de documento) que tiene asociado un asiento en una reserva activa
    public String[] obtenerPasajeroDeAsiento(int idAsientoVuelo) throws SQLException {

        // Sentencia SQL para unir la reserva y el pasajero filtrando por el ID del asiento de vuelo y excluyendo reservas canceladas o anuladas
        String sql = "SELECT p.nombre_completo, p.tipo_documento, p.numero_documento "
                + "FROM reserva r "
                + "INNER JOIN pasajero p ON r.fkid_pasajero = p.idpasajero "
                + "WHERE r.fkid_asiento_vuelo = ? "
                + "AND LOWER(r.estado_reserva) NOT LIKE 'cancel%' "
                + "AND LOWER(r.estado_reserva) NOT LIKE 'anul%' "
                + "ORDER BY r.idreserva DESC LIMIT 1";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idAsientoVuelo);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                // Retorna un arreglo con el nombre completo, el tipo de documento y el número de documento del pasajero
                return new String[]{
                    rs.getString("nombre_completo"),
                    rs.getString("tipo_documento"),
                    rs.getString("numero_documento")
                };
            }
        }
    }

    // Libera un asiento (si el pasajero cancela antes de pagar).
    // Método para liberar un asiento asignado a un vuelo, cambiando su estado nuevamente a 'Disponible'
    public void liberarAsiento(int idVuelo, int idAsiento) throws SQLException {
        // Sentencia SQL para actualizar el estado del asiento a 'Disponible' según el vuelo y el asiento físico
        String sql = "UPDATE asiento_vuelo SET estado = 'Disponible' "
                + "WHERE fkid_vuelo = ? AND fkid_asiento = ?";
        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idVuelo);
            ps.setInt(2, idAsiento);
            ps.executeUpdate();
        }
    }
}
