package modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import modelo.Conexion;
import modelo.Pasajero;

public class PasajeroDAO {

    // Método para listar y filtrar los pasajeros según un texto de búsqueda que coincide parcialmente con el nombre completo o el número de documento
    public List<Pasajero> listar(String filtro) throws SQLException {

        List<Pasajero> lista = new ArrayList<>();

        // Sentencia SQL para consultar los datos del pasajero aplicando filtros con comodines (LIKE) sobre el nombre o el documento, ordenados por ID
        String sql = "SELECT idpasajero, nombre_completo, tipo_documento, numero_documento, "
                + "fecha_nacimiento, telefono, correo FROM pasajero "
                + "WHERE nombre_completo LIKE ? OR numero_documento LIKE ? "
                + "ORDER BY idpasajero";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + filtro + "%");
            ps.setString(2, "%" + filtro + "%");

            try (ResultSet rs = ps.executeQuery()) {
                // Recorre los resultados obtenidos y los añade a la lista mapeados como objetos Pasajero
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }

        return lista;
    }

    // Método para buscar y retornar un pasajero específico a partir de su número de documento de identidad
    public Pasajero buscarPorNumeroDocumento(String numeroDocumento) throws SQLException {

        // Sentencia SQL para filtrar y obtener el pasajero que coincida exactamente con el número de documento proporcionado
        String sql = "SELECT idpasajero, nombre_completo, tipo_documento, numero_documento, "
                + "fecha_nacimiento, telefono, correo FROM pasajero "
                + "WHERE numero_documento = ?";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, numeroDocumento);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);
                }
                return null;
            }
        }
    }

    // Método para listar todos los pasajeros de forma resumida (ID y nombre completo), útil para componentes gráficos desplegables (ComboBox)
    public List<Pasajero> listarParaCombo() throws SQLException {

        List<Pasajero> lista = new ArrayList<>();
        // Sentencia SQL para consultar el identificador y el nombre completo de los pasajeros ordenados alfabéticamente por nombre
        String sql = "SELECT idpasajero, nombre_completo FROM pasajero ORDER BY nombre_completo";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Pasajero p = new Pasajero();
                p.setIdPasajero(rs.getInt("idpasajero"));
                p.setNombreCompleto(rs.getString("nombre_completo"));
                lista.add(p);
            }
        }

        return lista;
    }

    // Método para insertar un nuevo pasajero en la base de datos sin retornar su ID generado
    public void insertar(Pasajero p) throws SQLException {

        // Sentencia SQL para registrar los datos personales y de contacto de un nuevo pasajero
        String sql = "INSERT INTO pasajero "
                + "(nombre_completo, tipo_documento, numero_documento, fecha_nacimiento, telefono, correo) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            aplicarParametros(ps, p);
            ps.executeUpdate();
        }
    }

    // Método para insertar un nuevo pasajero en la base de datos y retornar inmediatamente la clave primaria generada automáticamente
    public int insertarYObtenerId(Pasajero p) throws SQLException {
        // Sentencia SQL para insertar los datos del pasajero solicitando el retorno de las claves generadas
        String sql = "INSERT INTO pasajero "
                + "(nombre_completo, tipo_documento, numero_documento, fecha_nacimiento, telefono, correo) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        int idGenerado = -1;

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {

            aplicarParametros(ps, p);
            ps.executeUpdate();

            // Recupera la clave primaria generada para el nuevo pasajero
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    idGenerado = rs.getInt(1); // Obtiene el ID generado
                }
            }
        }
        return idGenerado;
    }

    // Método para actualizar los datos personales, de identificación y de contacto de un pasajero existente
    public void actualizar(Pasajero p) throws SQLException {

        // Sentencia SQL para modificar la información del pasajero basándose en su ID
        String sql = "UPDATE pasajero SET nombre_completo = ?, tipo_documento = ?, "
                + "numero_documento = ?, fecha_nacimiento = ?, telefono = ?, correo = ? "
                + "WHERE idpasajero = ?";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            aplicarParametros(ps, p);
            ps.setInt(7, p.getIdPasajero());
            ps.executeUpdate();
        }
    }

    // Método para eliminar un pasajero de la base de datos según su ID único
    public void eliminar(int idPasajero) throws SQLException {

        // Sentencia SQL para borrar el registro del pasajero por su identificador
        String sql = "DELETE FROM pasajero WHERE idpasajero = ?";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idPasajero);
            ps.executeUpdate();
        }
    }

    // Método auxiliar privado para asignar los parámetros al PreparedStatement, validando si la fecha de nacimiento es nula para enviar un tipo SQL adecuado
    private void aplicarParametros(PreparedStatement ps, Pasajero p) throws SQLException {
        ps.setString(1, p.getNombreCompleto());
        ps.setString(2, p.getTipoDocumento());
        ps.setString(3, p.getNumeroDocumento());
        if (p.getFechaNacimiento() != null) {
            ps.setDate(4, p.getFechaNacimiento());
        } else {
            ps.setNull(4, Types.DATE);
        }
        ps.setString(5, p.getTelefono());
        ps.setString(6, p.getCorreo());
    }

    // Método auxiliar privado para mapear los resultados de un ResultSet a una instancia de la clase Pasajero
    private Pasajero mapear(ResultSet rs) throws SQLException {
        Pasajero p = new Pasajero();
        p.setIdPasajero(rs.getInt("idpasajero"));
        p.setNombreCompleto(rs.getString("nombre_completo"));
        p.setTipoDocumento(rs.getString("tipo_documento"));
        p.setNumeroDocumento(rs.getString("numero_documento"));
        p.setFechaNacimiento(rs.getDate("fecha_nacimiento"));
        p.setTelefono(rs.getString("telefono"));
        p.setCorreo(rs.getString("correo"));
        return p;
    }
}
