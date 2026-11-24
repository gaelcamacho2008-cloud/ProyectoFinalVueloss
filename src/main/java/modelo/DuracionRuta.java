package modelo;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Convierte el texto libre de duracion de una ruta a minutos.
 *
 * Formatos aceptados (sin importar mayusculas): 1:30 01:30 1h 30m 1h30 1 h 30
 * min 2h 2 horas 45m 45 min 90 minutos 1.5h 1,5 horas 1 hora 20 minutos
 */
public final class DuracionRuta {

    // Constante pública que proporciona ejemplos de formatos de duración válidos para mostrar al usuario
    public static final String FORMATOS
            = "Use por ejemplo: 1:30, 1h 30m, 2h, 45 min o 1.5 horas.";

    // Patrón de expresiones regulares para identificar formatos de hora estilo reloj (ej. HH:MM)
    private static final Pattern RELOJ
            = Pattern.compile("^(\\d{1,2}):([0-5]\\d)(?::[0-5]\\d)?$");
    // Patrón de expresiones regulares para identificar valores de horas expresados en texto (ej. 1.5h, 2 horas)
    private static final Pattern HORAS
            = Pattern.compile("(\\d+(?:\\.\\d+)?)\\s*(?:horas|hora|hrs|hr|h)(?![a-z])");
    // Patrón de expresiones regulares para identificar valores de minutos expresados en texto (ej. 30m, 45 min)
    private static final Pattern MINUTOS
            = Pattern.compile("(\\d+)\\s*(?:minutos|minuto|mins|min|m)(?![a-z])");

    // Constructor privado para evitar la instanciación de esta clase de utilidad estática
    private DuracionRuta() {
    }

    /**
     * @return minutos, o -1 si el texto no se puede interpretar.
     */
    // Método estático para convertir un texto libre de duración a su equivalente total en minutos, o -1 si es inválido
    public static int minutos(String texto) {
        if (texto == null) {
            return -1;
        }
        // Limpia el texto, lo pasa a minúsculas y reemplaza comas por puntos para unificar decimales
        String t = texto.trim().toLowerCase().replace(',', '.');
        if (t.isEmpty()) {
            return -1;
        }

        // Intenta hacer coincidir el texto con el formato de reloj (HH:MM)
        Matcher r = RELOJ.matcher(t);
        if (r.matches()) {
            return validar(Integer.parseInt(r.group(1)) * 60 + Integer.parseInt(r.group(2)));
        }

        double total = 0;
        boolean hayUnidad = false;

        // Busca y procesa las horas dentro del texto libre
        Matcher h = HORAS.matcher(t);
        if (h.find()) {
            total += Double.parseDouble(h.group(1)) * 60;
            hayUnidad = true;
            t = t.substring(0, h.start()) + " " + t.substring(h.end());
        }

        boolean hayHoras = hayUnidad;
        // Busca y procesa los minutos dentro del texto restante
        Matcher m = MINUTOS.matcher(t);
        if (m.find()) {
            if (hayHoras && Integer.parseInt(m.group(1)) > 59) {
                return -1;
            }
            total += Integer.parseInt(m.group(1));
            hayUnidad = true;
            t = t.substring(0, m.start()) + " " + t.substring(m.end());
        }

        // Si no se encontró ninguna unidad de tiempo válida, retorna -1
        if (!hayUnidad) {
            return -1;
        }

        // Lo que sobre solo puede ser conectores o minutos sueltos tras las horas ("1h30").
        String resto = t.replaceAll("\\b(y|con)\\b", " ").trim();
        if (!resto.isEmpty()) {
            if (resto.matches("\\d{1,2}")) {
                total += Integer.parseInt(resto);
            } else {
                return -1;
            }
        }

        return validar((int) Math.round(total));
    }

    // Método privado auxiliar para validar que el resultado en minutos esté dentro de un rango lógico permitido (entre 1 minuto y 24 horas)
    private static int validar(int minutos) {
        return (minutos > 0 && minutos <= 24 * 60) ? minutos : -1;
    }

    /**
     * Texto legible: 90 -> "1 h 30 min".
     */
    // Método estático para formatear una cantidad de minutos en un texto legible y amigable para el usuario (ej. "1 h 30 min")
    public static String formato(int minutos) {
        int h = minutos / 60, m = minutos % 60;
        if (h == 0) {
            return m + " min";
        }
        return m == 0 ? h + " h" : h + " h " + m + " min";
    }
}
