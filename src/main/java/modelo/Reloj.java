package modelo;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reloj unico del sistema.
 *
 * Todas las comparaciones de fecha/hora (vuelo ya salio, vuelo ya llego, avion
 * libre, tarifa por cercania) usan este reloj en vez del reloj del servidor
 * MySQL o del computador. Asi todo el sistema trabaja con la misma hora aunque
 * la base de datos este en otra zona horaria.
 *
 * Las horas de los vuelos se escriben como hora LOCAL de Colombia.
 */
public final class Reloj {

    // Zona horaria estándar fijada para todo el sistema (Hora Local de Colombia - America/Bogota)
    public static final ZoneId ZONA = ZoneId.of("America/Bogota");

    // Formateador de fecha y hora estándar para estructurar cadenas compatibles con MySQL (yyyy-MM-dd HH:mm:ss)
    private static final DateTimeFormatter SQL
            = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // Constructor privado para evitar la instanciación de esta clase de utilidad estática
    private Reloj() {
    }

    // Método estático para obtener la fecha y hora actual exacta bajo la zona horaria del sistema
    public static LocalDateTime ahora() {
        return LocalDateTime.now(ZONA);
    }

    // Método estático para obtener la fecha actual (solo fecha) bajo la zona horaria del sistema
    public static LocalDate hoy() {
        return LocalDate.now(ZONA);
    }

    /**
     * Formato que entiende MySQL para comparar contra columnas DATETIME.
     */
    // Método estático para convertir un objeto LocalDateTime a una cadena de texto formateada para bases de datos MySQL
    public static String texto(LocalDateTime momento) {
        return momento.format(SQL);
    }

    // Método estático para obtener la fecha y hora actual del sistema formateada en texto SQL
    public static String ahoraTexto() {
        return texto(ahora());
    }

    // Patrón de expresiones regulares para identificar y validar múltiples formatos de hora de entrada (24h, 12h con sufijos am/pm)
    private static final Pattern HORA = Pattern.compile(
            "^(\\d{1,2})(?::(\\d{2}))?(?::\\d{2})?(am|pm|a|p)?$");

    /**
     * Lee una hora escrita de varias formas y devuelve null si no es valida:
     * 21:00, 9:00, 09:00:00, 9:00pm, 9:00 PM, 9:00 p.m., 9pm, 12:30 a. m.
     */
    // Método estático para analizar, interpretar y validar una cadena de hora flexible, retornando un objeto LocalTime o null si el formato es incorrecto
    public static LocalTime parseHora(String texto) {
        if (texto == null) {
            return null;
        }
        // Limpia el texto, lo pasa a minúsculas, elimina los puntos (ej. a.m. -> am) y quita los espacios en blanco
        String t = texto.trim().toLowerCase().replace(".", "").replace(" ", "");
        Matcher m = HORA.matcher(t);
        if (!m.matches()) {
            return null;
        }
        int hora = Integer.parseInt(m.group(1));
        int minuto = m.group(2) == null ? 0 : Integer.parseInt(m.group(2));
        String sufijo = m.group(3);
        if (minuto > 59) {
            return null;
        }
        // Valida y ajusta la hora en formato de 12 horas (AM/PM) a formato de 24 horas si se especifica el sufijo
        if (sufijo != null) {
            if (hora < 1 || hora > 12) {
                return null;
            }
            hora = hora % 12 + (sufijo.startsWith("p") ? 12 : 0);
        } else if (hora > 23) {
            return null;
        }
        return LocalTime.of(hora, minuto);
    }

    /**
     * Hora en el formato en que se guarda en la base: HH:MM (24 horas).
     */
    // Método estático para formatear un objeto LocalTime al estándar de almacenamiento en base de datos de 24 horas (HH:MM)
    public static String formatoHora(LocalTime hora) {
        return String.format("%02d:%02d", hora.getHour(), hora.getMinute());
    }
}
