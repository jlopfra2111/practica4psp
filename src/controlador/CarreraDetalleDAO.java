package controlador;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import modelo.Carrera;

/**
 * DAO del panel Detalle. Trabaja directamente sobre un ResultSet
 * desplazable, sensible y actualizable con las carreras del corredor validado.
 * <ul>
 * <li>Navegación: primero, anterior, siguiente y último.</li>
 * <li>Devuelve la carrera actual (la fila donde está el cursor).</li>
 * <li>Guardar: actualiza solo la fila actual (updateRow).</li>
 * <li>(Voluntario) Alta (insertRow) y baja (deleteRow).</li>
 * </ul>
 * Implementa AutoCloseable: el panel lo cierra al salir o al cambiar de panel.
 *
 * @author Jesús López Franco
 */
public class CarreraDetalleDAO implements AutoCloseable {

    /** Se seleccionan las columnas de una sola tabla y su PK: así el ResultSet es actualizable. */
    private static final String SQL
            = "SELECT carNumero, carNombre, carDistancia, carFecha, carTiempo, corNumero "
            + "FROM carrera WHERE corNumero = ? ORDER BY carFecha, carNumero";

    private final int corNumero;
    private PreparedStatement ps;
    private ResultSet rs;

    /**
     * Abre el ResultSet con las carreras del corredor y se coloca en la primera.
     */
    public CarreraDetalleDAO(int corNumero) throws DAOException {
        this.corNumero = corNumero;
        ps = ConexionBD.getStatementDetalle(SQL);
        abrir();
        primero();
    }

    private void abrir() throws DAOException {
        try {
            if (rs != null) {
                rs.close();
            }
            ps.setInt(1, corNumero);
            rs = ps.executeQuery();
        } catch (SQLException e) {
            throw new DAOException("Error al leer las carreras.", e);
        }
    }

    // ------------------------------------------------------------------
    // Navegación sobre el ResultSet
    // ------------------------------------------------------------------
    public boolean primero() throws DAOException {
        try {
            return rs.first();
        } catch (SQLException e) {
            throw new DAOException("No se puede ir a la primera carrera.", e);
        }
    }

    public boolean anterior() throws DAOException {
        try {
            if (!rs.isFirst()) {
                return rs.previous();
            }
            return false;
        } catch (SQLException e) {
            throw new DAOException("No se puede ir a la carrera anterior.", e);
        }
    }

    public boolean siguiente() throws DAOException {
        try {
            if (!rs.isLast()) {
                return rs.next();
            }
            return false;
        } catch (SQLException e) {
            throw new DAOException("No se puede ir a la carrera siguiente.", e);
        }
    }

    public boolean ultimo() throws DAOException {
        try {
            return rs.last();
        } catch (SQLException e) {
            throw new DAOException("No se puede ir a la última carrera.", e);
        }
    }

    public boolean esPrimero() throws DAOException {
        try {
            return estaVacio() || rs.isFirst();
        } catch (SQLException e) {
            throw new DAOException("Error con el cursor.", e);
        }
    }

    public boolean esUltimo() throws DAOException {
        try {
            return estaVacio() || rs.isLast();
        } catch (SQLException e) {
            throw new DAOException("Error con el cursor.", e);
        }
    }

    /** @return true si el corredor no tiene carreras. */
    public boolean estaVacio() throws DAOException {
        return getTotal() == 0;
    }

    /** @return número de la fila actual (1..total), 0 si no hay ninguna. */
    public int getPosicion() throws DAOException {
        try {
            return rs.getRow();
        } catch (SQLException e) {
            throw new DAOException("Error con el cursor.", e);
        }
    }

    /** @return número total de filas, sin perder la posición actual. */
    public int getTotal() throws DAOException {
        try {
            int fila = rs.getRow();
            int total = rs.last() ? rs.getRow() : 0;
            if (fila > 0) {
                rs.absolute(fila);
            } else {
                rs.beforeFirst();
            }
            return total;
        } catch (SQLException e) {
            throw new DAOException("Error al contar las carreras.", e);
        }
    }

    // ------------------------------------------------------------------
    // Fila actual
    // ------------------------------------------------------------------
    /**
     * @return la carrera sobre la que está el cursor, o null si no hay ninguna
     */
    public Carrera getActual() throws DAOException {
        try {
            if (rs.getRow() == 0) {
                return null;
            }
            rs.refreshRow();   // relee la fila de la BD por si ha cambiado
            return new Carrera(
                    rs.getInt("carNumero"),
                    rs.getString("carNombre"),
                    rs.getFloat("carDistancia"),
                    rs.getDate("carFecha").toLocalDate(),
                    rs.getInt("carTiempo"),
                    rs.getInt("corNumero"));
        } catch (SQLException e) {
            throw new DAOException("Error al leer la carrera actual.", e);
        }
    }

    /**
     * Guarda en la BD los cambios de la carrera visualizada (solo esa fila).
     * Se puede cambiar también la distancia, que es la base del campo
     * calculado corredor.corKmTotales.
     */
    public void guardar(Carrera c) throws DAOException {
        try {
            rs.updateString("carNombre", c.getNombre());
            rs.updateFloat("carDistancia", c.getDistancia());
            rs.updateDate("carFecha", Date.valueOf(c.getFecha()));
            rs.updateInt("carTiempo", c.getTiempo());
            rs.updateRow();
        } catch (SQLException e) {
            cancelarCambios();
            throw new DAOException("No se ha podido guardar la carrera.\n" + e.getMessage(), e);
        }
    }

    /**
     * (Voluntario) Inserta una carrera nueva para el corredor y se coloca en ella.
     */
    public void insertar(Carrera c) throws DAOException {
        int numero = siguienteNumero();
        try {
            rs.moveToInsertRow();
            rs.updateInt("carNumero", numero);
            rs.updateString("carNombre", c.getNombre());
            rs.updateFloat("carDistancia", c.getDistancia());
            rs.updateDate("carFecha", Date.valueOf(c.getFecha()));
            rs.updateInt("carTiempo", c.getTiempo());
            rs.updateInt("corNumero", corNumero);
            rs.insertRow();
            rs.moveToCurrentRow();
        } catch (SQLException e) {
            cancelarCambios();
            throw new DAOException("No se ha podido añadir la carrera.\n" + e.getMessage(), e);
        }
        // Se vuelve a abrir para que la nueva fila quede en su sitio (orden por fecha)
        abrir();
        irANumero(numero);
    }

    /**
     * (Voluntario) Borra la carrera actual. Queda seleccionada la de la misma
     * posición (o la última si se borró la última).
     */
    public void borrar() throws DAOException {
        try {
            int fila = rs.getRow();
            if (fila == 0) {
                return;
            }
            rs.deleteRow();
            abrir();
            int total = getTotal();
            if (total > 0) {
                rs.absolute(Math.min(fila, total));
            }
        } catch (SQLException e) {
            throw new DAOException("No se ha podido borrar la carrera.\n" + e.getMessage(), e);
        }
    }

    // ------------------------------------------------------------------
    // Auxiliares
    // ------------------------------------------------------------------
    private void cancelarCambios() {
        try {
            rs.cancelRowUpdates();
            rs.moveToCurrentRow();
        } catch (SQLException ignorada) {
            // no hay nada que cancelar
        }
    }

    /** Coloca el cursor en la carrera con ese número. */
    private void irANumero(int numero) throws DAOException {
        try {
            rs.beforeFirst();
            while (rs.next()) {
                if (rs.getInt("carNumero") == numero) {
                    return;
                }
            }
            rs.first();
        } catch (SQLException e) {
            throw new DAOException("Error con el cursor.", e);
        }
    }

    /** Siguiente carNumero libre (las carreras de todos los corredores comparten PK). */
    private int siguienteNumero() throws DAOException {
        try (var st = ConexionBD.getStatementResumen();
                ResultSet r = st.executeQuery("SELECT COALESCE(MAX(carNumero), 0) + 1 FROM carrera")) {
            r.next();
            return r.getInt(1);
        } catch (SQLException e) {
            throw new DAOException("Error al calcular el número de la carrera.", e);
        }
    }

    /** Cierra el ResultSet y el Statement (la conexión sigue abierta). */
    @Override
    public void close() throws DAOException {
        try (PreparedStatement p = ps; ResultSet r = rs) {
            // try-with-resources: cierra r y p aunque falle uno de ellos
        } catch (SQLException e) {
            throw new DAOException("Error al cerrar el detalle.", e);
        } finally {
            rs = null;
            ps = null;
        }
    }
}
