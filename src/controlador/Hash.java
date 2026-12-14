package controlador;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.HexFormat;

/**
 * (Voluntario) Contraseñas con hash.
 * Se guarda "salt:hash", donde hash = SHA-256(salt + contraseña) en hexadecimal
 * y salt son 16 bytes aleatorios. Así dos usuarios con la misma contraseña
 * tienen hashes distintos y la contraseña nunca está en claro en la BD.
 *
 * @author Jesús López Franco
 */
public final class Hash {

    private Hash() {
    }

    /** Genera el valor "salt:hash" que se guarda en corredor.corContrasena. */
    public static String generar(String contrasena) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        String saltHex = HexFormat.of().formatHex(salt);
        return saltHex + ":" + sha256(saltHex + contrasena);
    }

    /** Comprueba una contraseña escrita contra el valor guardado. */
    public static boolean comprobar(String contrasena, String guardado) {
        if (guardado == null || !guardado.contains(":")) {
            return false;
        }
        String[] partes = guardado.split(":", 2);
        byte[] esperado = partes[1].getBytes(StandardCharsets.UTF_8);
        byte[] calculado = sha256(partes[0] + contrasena).getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(esperado, calculado);   // comparación en tiempo constante
    }

    private static String sha256(String texto) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(texto.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no disponible", e);
        }
    }
}
