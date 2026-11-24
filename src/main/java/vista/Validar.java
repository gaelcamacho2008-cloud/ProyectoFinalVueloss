package vista; // Define el paquete al que pertenece esta clase (capa de vista/utilidades)

/**
 * Validaciones comunes: nada de campos vacios ni solo espacios en blanco.
 */
public final class Validar { // Declara una clase final (no heredable) y de tipo utilitario para validaciones de texto

    private Validar() { // Constructor privado para impedir que se instancie esta clase de utilidades
    }

    /**
     * true si es null, vacio o solo espacios/tabs.
     */
    public static boolean vacio(String s) {
        return s == null || s.trim().isEmpty(); // Retorna true si la cadena es nula, vacía o contiene solo espacios
    }

    /**
     * true si tiene algun espacio o tabulador (en medio, al inicio o al final).
     */
    public static boolean tieneEspacios(String s) {
        return s != null && s.matches("(?s).*\\s.*"); // Retorna true si la cadena no es nula y contiene espacios o tabuladores usando una expresión regular
    }

    /**
     * Quita espacios de los extremos y deja un solo espacio entre palabras.
     */
    public static String limpiar(String s) {
        return s == null ? "" : s.trim().replaceAll("\\s+", " "); // Elimina espacios sobrantes en los extremos y normaliza múltiples espacios internos a uno solo
    }

    /**
     * Solo letras (con tildes y ñ), espacios, punto, apostrofe y guion: no deja
     * escribir ni pegar numeros.
     */
    public static void soloLetras(javax.swing.text.JTextComponent... campos) {
        filtrar("[^\\p{L} .'\\-]", campos); // Aplica un filtro que restringe la entrada permitiendo únicamente letras, espacios, puntos, apóstrofes y guiones
    }

    /**
     * Solo letras y guion (por ejemplo la distribucion de asientos AB-CD).
     */
    public static void soloLetrasYGuion(javax.swing.text.JTextComponent... campos) {
        filtrar("[^\\p{L}\\-]", campos); // Aplica un filtro que permite exclusivamente letras y guiones
    }

    // Método privado auxiliar para aplicar filtros de texto en tiempo real a uno o varios componentes de texto
    private static void filtrar(final String prohibido, javax.swing.text.JTextComponent... campos) {
        for (javax.swing.text.JTextComponent c : campos) { // Recorre cada campo de texto recibido como parámetro
            if (!(c.getDocument() instanceof javax.swing.text.AbstractDocument)) {
                continue; // Si el documento del componente no soporta filtrado abstracto, pasa al siguiente
            }
            // Asigna un DocumentFilter al documento para interceptar y limpiar el texto antes de que se dibuje o inserte
            ((javax.swing.text.AbstractDocument) c.getDocument()).setDocumentFilter(
                    new javax.swing.text.DocumentFilter() {

                // Método interno que remueve los caracteres prohibidos y emite una alerta sonora si se bloquea alguno
                private String limpio(String s) {
                    if (s == null) {
                        return null;
                    }
                    String r = s.replaceAll(prohibido, ""); // Reemplaza los caracteres no permitidos por una cadena vacía
                    if (r.length() != s.length()) {
                        java.awt.Toolkit.getDefaultToolkit().beep(); // Emite un sonido de alerta (beep) si se intentó ingresar un carácter prohibido
                    }
                    return r;
                }

                @Override
                public void insertString(FilterBypass fb, int offset, String s,
                        javax.swing.text.AttributeSet a) throws javax.swing.text.BadLocationException {
                    super.insertString(fb, offset, limpio(s), a); // Intercepta la inserción de texto carácter por carácter
                }

                @Override
                public void replace(FilterBypass fb, int offset, int len, String s,
                        javax.swing.text.AttributeSet a) throws javax.swing.text.BadLocationException {
                    super.replace(fb, offset, len, limpio(s), a); // Intercepta el reemplazo o pegado masivo de texto en el campo
                }
            });
        }
    }
}
