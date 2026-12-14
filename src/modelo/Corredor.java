package modelo;

/**
 * MODELO (POJO) de la tabla A: corredor.
 * Solo atributos, constructores y get/set. Sin código de base de datos.
 *
 * @author Jesús López Franco
 */
public class Corredor {

    private int numero;          // corNumero (PK)
    private String usuario;      // corUsuario
    private String contrasena;   // corContrasena (salt:hash)
    private String nombre;       // corNombre
    private String foto;         // corFoto (nombre del fichero en fotos/)
    private float kmTotales;     // corKmTotales (campo calculado)

    public Corredor() {
    }

    public Corredor(int numero, String usuario, String contrasena, String nombre,
            String foto, float kmTotales) {
        this.numero = numero;
        this.usuario = usuario;
        this.contrasena = contrasena;
        this.nombre = nombre;
        this.foto = foto;
        this.kmTotales = kmTotales;
    }

    public int getNumero() {
        return numero;
    }

    public void setNumero(int numero) {
        this.numero = numero;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getFoto() {
        return foto;
    }

    public void setFoto(String foto) {
        this.foto = foto;
    }

    public float getKmTotales() {
        return kmTotales;
    }

    public void setKmTotales(float kmTotales) {
        this.kmTotales = kmTotales;
    }
}
