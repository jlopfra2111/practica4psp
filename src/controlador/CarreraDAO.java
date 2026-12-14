package controlador;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collection;
import modelo.Carrera;

/**
 * DAO de la tabla B (carrera) para el Resumen, con Statement simple.
 * Devuelve todas las carreras de un corredor en una Collection.
 *
 * @author Jesús López Franco
 */
public class CarreraDAO {

    /**
     * @param corNumero número del corredor validado
     * @return sus carreras ordenadas por fecha
     */
    public Collection<Carrera> listarPorCorredor(int corNumero) throws DAOException {
        // corNumero es un int: no hay riesgo de inyección SQL al concatenarlo
        String sql = "SELECT carNumero, carNombre, carDistancia, carFecha, carTiempo, corNumero "
                + "FROM carrera WHERE corNumero = " + corNumero + " ORDER BY carFecha";
        Collection<Carrera> carreras = new ArrayList<>();
        try (Statement st = ConexionBD.getStatementResumen();
                ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                carreras.add(new Carrera(
                        rs.getInt("carNumero"),
                        rs.getString("carNombre"),
                        rs.getFloat("carDistancia"),
                        rs.getDate("carFecha").toLocalDate(),
                        rs.getInt("carTiempo"),
                        rs.getInt("corNumero")));
            }
            return carreras;
        } catch (SQLException e) {
            throw new DAOException("Error al leer las carreras.", e);
        }
    }
}
