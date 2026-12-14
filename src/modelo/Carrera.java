package modelo;

import java.time.LocalDate;

/**
 * MODELO (POJO) de la tabla B: carrera.
 * Solo atributos, constructores y get/set. Sin código de base de datos.
 *
 * @author Jesús López Franco
 */
public class Carrera {

    private int numero;          // carNumero (PK)
    private String nombre;       // carNombre
    private float distancia;     // carDistancia (km) -> suma = corredor.corKmTotales
    private LocalDate fecha;     // carFecha (DATE)
    private int tiempo;          // carTiempo (minutos)
    private int corNumero;       // corNumero (FK -> corredor)

    public Carrera() {
    }

    public Carrera(int numero, String nombre, float distancia, LocalDate fecha,
            int tiempo, int corNumero) {
        this.numero = numero;
        this.nombre = nombre;
        this.distancia = distancia;
        this.fecha = fecha;
        this.tiempo = tiempo;
        this.corNumero = corNumero;
    }

    public int getNumero() {
        return numero;
    }

    public void setNumero(int numero) {
        this.numero = numero;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public float getDistancia() {
        return distancia;
    }

    public void setDistancia(float distancia) {
        this.distancia = distancia;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public int getTiempo() {
        return tiempo;
    }

    public void setTiempo(int tiempo) {
        this.tiempo = tiempo;
    }

    public int getCorNumero() {
        return corNumero;
    }

    public void setCorNumero(int corNumero) {
        this.corNumero = corNumero;
    }
}
