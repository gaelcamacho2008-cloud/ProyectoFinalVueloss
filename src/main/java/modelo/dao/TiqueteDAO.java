package modelo.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import modelo.Conexion;
import modelo.Tiquete;

public class TiqueteDAO {

    // Método para listar y filtrar los tiquetes registrados aplicando un filtro de búsqueda parcial sobre el número de tiquete o el número de vuelo
    public List<Tiquete> listar(String filtro) throws SQLException {

        List<Tiquete> lista = new ArrayList<>();

        // Sentencia SQL para consultar los datos del tiquete junto con información relacionada del vuelo y la ruta mediante uniones (INNER JOIN)
        String sql = "SELECT t.idtiquete, t.numero_tiquete, t.total_pagar, t.metodo_pago, "
                + "t.fkid_vuelo, v.numero_vuelo, r.origen, r.destino "
                + "FROM tiquete t "
                + "INNER JOIN vuelo v ON t.fkid_vuelo = v.idvuelo "
                + "INNER JOIN ruta r ON v.fkid_ruta = r.idruta "
                + "WHERE t.numero_tiquete LIKE ? OR v.numero_vuelo LIKE ? "
                + "ORDER BY t.idtiquete";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            String comodin = "%" + filtro + "%";
            ps.setString(1, comodin);
            ps.setString(2, comodin);

            try (ResultSet rs = ps.executeQuery()) {
                // Recorre los resultados obtenidos y los añade a la lista mapeados como objetos Tiquete
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }

        return lista;
    }

    // Método para buscar y retornar un tiquete específico a partir de su ID único, incluyendo datos del vuelo y la ruta
    public Tiquete obtenerPorId(int idTiquete) throws SQLException {

        // Sentencia SQL para consultar los detalles del tiquete filtrando por su identificador único
        String sql = "SELECT t.idtiquete, t.numero_tiquete, t.total_pagar, t.metodo_pago, "
                + "t.fkid_vuelo, v.numero_vuelo, r.origen, r.destino "
                + "FROM tiquete t "
                + "INNER JOIN vuelo v ON t.fkid_vuelo = v.idvuelo "
                + "INNER JOIN ruta r ON v.fkid_ruta = r.idruta "
                + "WHERE t.idtiquete = ?";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idTiquete);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);
                }
                return null;
            }
        }
    }

    // Método para insertar un nuevo tiquete en la base de datos y retornar el ID generado automáticamente
    public int insertar(Tiquete t) throws SQLException {

        // Sentencia SQL para registrar los datos del tiquete (número, total a pagar, método de pago y vuelo asociado)
        String sql = "INSERT INTO tiquete (numero_tiquete, total_pagar, metodo_pago, fkid_vuelo) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection con = Conexion.obtenerConexion()) {
            return insertar(con, t);
        }
    }

    // Inserta un tiquete usando una conexión ya abierta (para participar en una transacción del llamador)
    public int insertar(Connection con, Tiquete t) throws SQLException {

        String sql = "INSERT INTO tiquete (numero_tiquete, total_pagar, metodo_pago, fkid_vuelo) "
                + "VALUES (?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            aplicarParametros(ps, t);
            ps.executeUpdate();

            // Recupera la clave primaria generada para el nuevo tiquete
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
                throw new SQLException("No se pudo obtener el ID del tiquete creado.");
            }
        }
    }

    // Método para actualizar los datos de un tiquete existente en la base de datos
    public void actualizar(Tiquete t) throws SQLException {

        // Sentencia SQL para modificar la información del tiquete basándose en su ID
        String sql = "UPDATE tiquete SET numero_tiquete = ?, total_pagar = ?, "
                + "metodo_pago = ?, fkid_vuelo = ? WHERE idtiquete = ?";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            aplicarParametros(ps, t);
            ps.setInt(5, t.getIdTiquete());
            ps.executeUpdate();
        }
    }

    // Método para eliminar un tiquete de la base de datos según su ID único
    public void eliminar(int idTiquete) throws SQLException {

        // Sentencia SQL para borrar el registro del tiquete por su identificador
        String sql = "DELETE FROM tiquete WHERE idtiquete = ?";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idTiquete);
            ps.executeUpdate();
        }
    }

    // Método auxiliar privado para asignar los parámetros al PreparedStatement, evaluando si el total a pagar es nulo para enviar un tipo SQL adecuado
    private void aplicarParametros(PreparedStatement ps, Tiquete t) throws SQLException {
        ps.setString(1, t.getNumeroTiquete());

        if (t.getTotalPagar() != null) {
            ps.setBigDecimal(2, t.getTotalPagar());
        } else {
            ps.setNull(2, Types.DECIMAL);
        }

        ps.setString(3, t.getMetodoPago());
        ps.setInt(4, t.getIdVuelo());
    }

    // Método auxiliar privado para mapear los resultados de un ResultSet a una instancia de la clase Tiquete
    private Tiquete mapear(ResultSet rs) throws SQLException {
        Tiquete t = new Tiquete();
        t.setIdTiquete(rs.getInt("idtiquete"));
        t.setNumeroTiquete(rs.getString("numero_tiquete"));
        BigDecimal total = rs.getBigDecimal("total_pagar");
        t.setTotalPagar(total != null ? total : BigDecimal.ZERO);
        t.setMetodoPago(rs.getString("metodo_pago"));
        t.setIdVuelo(rs.getInt("fkid_vuelo"));
        t.setNumeroVuelo(rs.getString("numero_vuelo"));
        t.setOrigenRuta(rs.getString("origen"));
        t.setDestinoRuta(rs.getString("destino"));
        return t;
    }
}
