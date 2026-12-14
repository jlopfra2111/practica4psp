package controlador;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.Locale;
import modelo.Carrera;
import modelo.Corredor;

/**
 * (Voluntario) Exporta el resumen de un corredor a un fichero CSV
 * separado por ";" (se abre directamente con Excel o LibreOffice en español).
 *
 * @author Jesús López Franco
 */
public final class ExportadorCSV {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private ExportadorCSV() {
    }

    public static void exportar(Path destino, Corredor corredor, Collection<Carrera> carreras)
            throws DAOException {
        try (PrintWriter out = new PrintWriter(Files.newBufferedWriter(destino, StandardCharsets.UTF_8))) {
            out.print('﻿');   // BOM para que Excel reconozca UTF-8 (tildes)
            out.println("Corredor;" + corredor.getNumero() + ";" + texto(corredor.getNombre()));
            out.println("Km totales;" + String.format(Locale.of("es", "ES"), "%.2f", corredor.getKmTotales()));
            out.println();
            out.println("Número;Carrera;Distancia (km);Fecha;Tiempo (min)");
            for (Carrera c : carreras) {
                out.println(c.getNumero() + ";"
                        + texto(c.getNombre()) + ";"
                        + String.format(Locale.of("es", "ES"), "%.2f", c.getDistancia()) + ";"
                        + c.getFecha().format(FECHA) + ";"
                        + c.getTiempo());
            }
        } catch (IOException e) {
            throw new DAOException("No se ha podido escribir el fichero " + destino, e);
        }
    }

    /** Pone el texto entre comillas por si lleva ";" o comillas. */
    private static String texto(String s) {
        return "\"" + (s == null ? "" : s.replace("\"", "\"\"")) + "\"";
    }
}
