package controlador;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import modelo.Corredor;

/**
 * DAO de la tabla A (corredor) con PreparedStatement simple.
 * Valida el login y lee/actualiza objetos Corredor.
 *
 * @author Jesús López Franco
 */
public class CorredorDAO {

    private static final String SQL_POR_USUARIO
            = "SELECT * FROM corredor WHERE corUsuario = ?";
    private static final String SQL_POR_NUMERO
            = "SELECT * FROM corredor WHERE corNumero = ?";
    private static final String SQL_SUMA
            = "SELECT COALESCE(SUM(carDistancia), 0) FROM carrera WHERE corNumero = ?";
    private static final String SQL_ACTUALIZAR_KM
            = "UPDATE corredor SET corKmTotales = ? WHERE corNumero = ?";
    private static final String SQL_ACTUALIZAR
            = "UPDATE corredor SET corNombre = ?, corFoto = ?, corKmTotales = ? WHERE corNumero = ?";

    /**
     * Valida usuario y contraseña.
     *
     * @return el corredor si son correctos, o null si no lo son
     */
    public Corredor validar(String usuario, String contrasena) throws DAOException {
        Connection con = ConexionBD.getConexion();
        try (PreparedStatement ps = con.prepareStatement(SQL_POR_USUARIO)) {
            ps.setString(1, usuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Corredor c = leer(rs);
                    if (Hash.comprobar(contrasena, c.getContrasena())) {
                        return c;
                    }
                }
                return null;
            }
        } catch (SQLException e) {
            throw new DAOException("Error al validar el usuario.", e);
        }
    }

    /** Lee un corredor por su número (null si no existe). */
    public Corredor leer(int numero) throws DAOException {
        Connection con = ConexionBD.getConexion();
        try (PreparedStatement ps = con.prepareStatement(SQL_POR_NUMERO)) {
            ps.setInt(1, numero);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? leer(rs) : null;
            }
        } catch (SQLException e) {
            throw new DAOException("Error al leer el corredor " + numero + ".", e);
        }
    }

    /** Actualiza nombre, foto y km totales de un corredor. */
    public void actualizar(Corredor c) throws DAOException {
        Connection con = ConexionBD.getConexion();
        try (PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {
            ps.setString(1, c.getNombre());
            ps.setString(2, c.getFoto());
            ps.setFloat(3, c.getKmTotales());
            ps.setInt(4, c.getNumero());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Error al actualizar el corredor.", e);
        }
    }

    /**
     * Recalcula el campo calculado corKmTotales (suma de carrera.carDistancia)
     * y lo guarda en la BD.
     *
     * @return el nuevo total de km
     */
    public float calcularKmTotales(int corNumero) throws DAOException {
        Connection con = ConexionBD.getConexion();
        try (PreparedStatement suma = con.prepareStatement(SQL_SUMA);
                PreparedStatement upd = con.prepareStatement(SQL_ACTUALIZAR_KM)) {
            float total;
            suma.setInt(1, corNumero);
            try (ResultSet rs = suma.executeQuery()) {
                rs.next();
                total = rs.getFloat(1);
            }
            upd.setFloat(1, total);
            upd.setInt(2, corNumero);
            upd.executeUpdate();
            return total;
        } catch (SQLException e) {
            throw new DAOException("Error al calcular los km totales.", e);
        }
    }

    /** Pasa la fila actual del ResultSet a un objeto Corredor. */
    private Corredor leer(ResultSet rs) throws SQLException {
        return new Corredor(
                rs.getInt("corNumero"),
                rs.getString("corUsuario"),
                rs.getString("corContrasena"),
                rs.getString("corNombre"),
                rs.getString("corFoto"),
                rs.getFloat("corKmTotales"));
    }
}
