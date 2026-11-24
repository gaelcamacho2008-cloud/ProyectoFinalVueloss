package modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import modelo.Conexion;
import modelo.EquipajePasajero;

public class EquipajePasajeroDAO {

    // Método para listar y filtrar los registros de equipaje de pasajeros según el nombre (búsqueda parcial utilizando LIKE)
    public List<EquipajePasajero> listar(String filtro) throws SQLException {

        List<EquipajePasajero> lista = new ArrayList<>();

        // Sentencia SQL para consultar todos los campos de la tabla equipaje filtrando por el nombre del pasajero y ordenando por su ID
        String sql = "SELECT idequipaje, nombre_pasajero, peso, tipo_equipaje, costo_adicional, "
                + "estado_equipaje, fkid_pasajero_equipaje "
                + "FROM equipaje WHERE nombre_pasajero LIKE ? ORDER BY idequipaje";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + filtro + "%");

            try (ResultSet rs = ps.executeQuery()) {
                // Recorre cada registro obtenido y lo mapea a la lista mediante el método auxiliar
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }

        return lista;
    }

    /**
     * Equipaje seleccionado por un pasajero especifico.
     */
    // Método para listar todo el equipaje registrado que pertenece a un pasajero específico a partir de su ID
    public List<EquipajePasajero> listarPorPasajero(int idPasajero) throws SQLException {

        List<EquipajePasajero> lista = new ArrayList<>();

        // Sentencia SQL para filtrar los registros de equipaje por la clave foránea del pasajero
        String sql = "SELECT idequipaje, nombre_pasajero, peso, tipo_equipaje, costo_adicional, "
                + "estado_equipaje, fkid_pasajero_equipaje "
                + "FROM equipaje WHERE fkid_pasajero_equipaje = ? ORDER BY idequipaje";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idPasajero);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }

        return lista;
    }

    // Método para insertar un nuevo registro de equipaje de pasajero en la base de datos y recuperar su ID generado
    public void insertar(EquipajePasajero e) throws SQLException {

        // Sentencia SQL para insertar todos los atributos del equipaje y su relación con el pasajero
        String sql = "INSERT INTO equipaje "
                + "(nombre_pasajero, peso, tipo_equipaje, costo_adicional, estado_equipaje, fkid_pasajero_equipaje) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            aplicarParametros(ps, e);
            ps.executeUpdate();

            // Recupera la clave primaria generada automáticamente y la asigna al objeto
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    e.setIdEquipajePasajero(keys.getInt(1));
                }
            }
        }
    }

    // Método para actualizar los datos de un registro de equipaje existente en la base de datos
    public void actualizar(EquipajePasajero e) throws SQLException {

        // Sentencia SQL para modificar los atributos del equipaje basándose en su ID
        String sql = "UPDATE equipaje SET nombre_pasajero = ?, peso = ?, tipo_equipaje = ?, "
                + "costo_adicional = ?, estado_equipaje = ? WHERE idequipaje = ?";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, e.getNombrePasajero());
            ps.setDouble(2, e.getPeso());
            ps.setString(3, e.getTipoEquipaje());
            ps.setDouble(4, e.getCostoAdicional());
            ps.setString(5, e.getEstadoEquipaje());
            ps.setInt(6, e.getIdEquipajePasajero());
            ps.executeUpdate();
        }
    }

    // Método para eliminar un registro de equipaje de la base de datos según su ID
    public void eliminar(int idEquipaje) throws SQLException {

        // Sentencia SQL para borrar el registro del equipaje por su identificador único
        String sql = "DELETE FROM equipaje WHERE idequipaje = ?";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idEquipaje);
            ps.executeUpdate();
        }
    }

    // Método auxiliar privado para mapear los resultados de un ResultSet a una instancia de EquipajePasajero
    private EquipajePasajero mapear(ResultSet rs) throws SQLException {
        EquipajePasajero e = new EquipajePasajero();
        e.setIdEquipajePasajero(rs.getInt("idequipaje"));
        e.setNombrePasajero(rs.getString("nombre_pasajero"));
        e.setPeso(rs.getDouble("peso"));
        e.setTipoEquipaje(rs.getString("tipo_equipaje"));
        e.setCostoAdicional(rs.getDouble("costo_adicional"));
        e.setEstadoEquipaje(rs.getString("estado_equipaje"));
        int idPas = rs.getInt("fkid_pasajero_equipaje");
        e.setIdPasajero(rs.wasNull() ? 0 : idPas);
        return e;
    }

    // Método auxiliar privado para asignar los parámetros al PreparedStatement, evaluando si el ID del pasajero es válido o nulo
    private void aplicarParametros(PreparedStatement ps, EquipajePasajero e) throws SQLException {
        ps.setString(1, e.getNombrePasajero());
        ps.setDouble(2, e.getPeso());
        ps.setString(3, e.getTipoEquipaje());
        ps.setDouble(4, e.getCostoAdicional());
        ps.setString(5, e.getEstadoEquipaje());
        if (e.getIdPasajero() > 0) {
            ps.setInt(6, e.getIdPasajero());
        } else {
            ps.setNull(6, Types.INTEGER);
        }
    }
}
