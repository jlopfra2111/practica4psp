package controlador;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * Gestiona la única conexión con la base de datos (clase estática).
 * <ul>
 * <li>Abre y cierra la conexión con el usuario administrador de forma
 * automática y transparente para el usuario de la aplicación.</li>
 * <li>Proporciona los Statement para el panel Detalle (sensible y
 * actualizable) y para el Resumen (simple).</li>
 * <li>(Voluntario) Lee los parámetros de conexión de db.properties.</li>
 * </ul>
 *
 * @author Jesús López Franco
 */
public final class ConexionBD {

    /** Fichero con los datos de conexión (no se sube a git). */
    private static final String FICHERO = "db.properties";

    private static Connection conexion;

    private ConexionBD() {
    }

    /**
     * Devuelve la conexión, abriéndola si hace falta.
     *
     * @throws DAOException si no se puede conectar
     */
    public static Connection getConexion() throws DAOException {
        try {
            if (conexion == null || conexion.isClosed()) {
                Properties p = leerPropiedades();
                conexion = DriverManager.getConnection(
                        p.getProperty("db.url"),
                        p.getProperty("db.usuario"),
                        p.getProperty("db.contrasena"));
            }
            return conexion;
        } catch (SQLException e) {
            throw new DAOException("No se puede conectar con la base de datos.\n"
                    + "¿Está arrancado el contenedor Docker?\n\n" + e.getMessage(), e);
        }
    }

    /** Cierra la conexión (al salir de la aplicación). */
    public static void cerrar() {
        if (conexion != null) {
            try {
                conexion.close();
            } catch (SQLException ignorada) {
                // al cerrar no hay nada más que hacer
            }
            conexion = null;
        }
    }

    /**
     * Statement para el panel Detalle: desplazable, sensible y actualizable.
     * Nota: PostgreSQL no admite TYPE_SCROLL_SENSITIVE y el driver lo
     * convierte en TYPE_SCROLL_INSENSITIVE (deja un SQLWarning). Para ver los
     * cambios de la fila actual se usa refreshRow().
     *
     * @param sql consulta con un parámetro (? = número de corredor)
     */
    public static PreparedStatement getStatementDetalle(String sql) throws DAOException {
        try {
            return getConexion().prepareStatement(sql,
                    ResultSet.TYPE_SCROLL_SENSITIVE,
                    ResultSet.CONCUR_UPDATABLE);
        } catch (SQLException e) {
            throw new DAOException("No se puede preparar la consulta del detalle.", e);
        }
    }

    /** Statement simple (solo hacia delante y de solo lectura) para el Resumen. */
    public static Statement getStatementResumen() throws DAOException {
        try {
            return getConexion().createStatement();
        } catch (SQLException e) {
            throw new DAOException("No se puede crear la consulta del resumen.", e);
        }
    }

    /**
     * Lee db.properties de la carpeta del proyecto. Si no existe, usa
     * db.properties.example (valores de ejemplo) para que la práctica
     * arranque igualmente.
     */
    private static Properties leerPropiedades() throws DAOException {
        Properties p = new Properties();
        Path ruta = Path.of(FICHERO);
        if (!Files.exists(ruta)) {
            ruta = Path.of(FICHERO + ".example");
        }
        if (Files.exists(ruta)) {
            try (InputStream in = new FileInputStream(ruta.toFile())) {
                p.load(in);
            } catch (IOException e) {
                throw new DAOException("No se puede leer " + ruta, e);
            }
        }
        // Valores por defecto si falta alguno
        p.putIfAbsent("db.url", "jdbc:postgresql://localhost:5432/club_running");
        p.putIfAbsent("db.usuario", "admin");
        p.putIfAbsent("db.contrasena", "admin1234");
        return p;
    }
}
