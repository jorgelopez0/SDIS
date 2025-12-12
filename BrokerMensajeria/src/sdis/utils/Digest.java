package sdis.utils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Clase utilitaria para generar hashes a partir de cadenas de texto
 * usando algoritmos como SHA-256, SHA-1 o MD5.
 */
public class Digest {

    /** Objeto interno de Java para realizar la transformación hash  */
    private final MessageDigest md;

    /**
     * Constructor que inicializa el digest con el algoritmo especificado.
     *
     * @param algoritmo Nombre del algoritmo (ej. "SHA-256", "MD5")
     * @throws RuntimeException si el algoritmo no está disponible en el entorno
     */
    public Digest(String algoritmo) {
        try {
            this.md = MessageDigest.getInstance(algoritmo);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Digest: No disponible: " + algoritmo, e);
        }
    }

    /**
     * Genera un hash en formato hexadecimal a partir de la cadena de entrada.
     *
     * @param input Texto a procesar
     * @return Cadena hash en formato hexadecimal
     */
    public String generarHash(String input) {
        md.update(input.getBytes());                // Actualiza el digest con los bytes de entrada
        byte[] digest = md.digest();               // Calcula el hash

        StringBuilder hexString = new StringBuilder();
        for (byte b : digest) {
            hexString.append(String.format("%02x", b)); // Cada byte -> dos dígitos hex
        }
        return hexString.toString();
    }
}
