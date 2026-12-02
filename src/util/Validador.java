
package util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.regex.Pattern;

public class Validador {

    private static final Pattern PATRON_CODIGO = Pattern.compile("^DOC-\\d{4}$");
    private static final Pattern PATRON_VERSION = Pattern.compile("^v\\d+\\.\\d+$");
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public static boolean esTextoValido(String texto) {
        return texto != null && !texto.trim().isEmpty();
    }

    public static boolean esCodigoValido(String codigo) {
        return esTextoValido(codigo) && PATRON_CODIGO.matcher(codigo.trim()).matches();
    }

    public static boolean esTituloValido(String titulo) {
        if (!esTextoValido(titulo)) {
            return false;
        }
        int longitud = titulo.trim().length();
        return longitud >= 5 && longitud <= 120;
    }

    public static boolean esVersionValida(String version) {
        return esTextoValido(version) && PATRON_VERSION.matcher(version.trim()).matches();
    }

    public static boolean esComentarioValido(String comentario) {
        return esTextoValido(comentario) && comentario.trim().length() >= 15;
    }

    public static boolean esFechaAprobacionValida(LocalDateTime fechaCreacion, LocalDateTime fechaAprobacion) {
        if (fechaCreacion == null || fechaAprobacion == null) {
            return false;
        }
        return !fechaAprobacion.isBefore(fechaCreacion);
    }

    public static String formatearFecha(LocalDateTime fecha) {
        if (fecha == null) {
            return "-";
        }
        return fecha.format(FORMATO_FECHA);
    }
}
