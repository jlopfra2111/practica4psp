package controlador;

/**
 * Excepción propia de la capa de acceso a datos.
 * Envuelve las SQLException (y otros fallos) con un mensaje entendible
 * para mostrarlo al usuario en un JOptionPane.
 *
 * @author Jesús López Franco
 */
public class DAOException extends Exception {

    public DAOException(String mensaje) {
        super(mensaje);
    }

    public DAOException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
