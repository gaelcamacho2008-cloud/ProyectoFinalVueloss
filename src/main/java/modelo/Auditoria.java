package modelo;

import java.io.IOException;
import java.util.logging.FileHandler;
import java.util.logging.Formatter;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

/**
 * Registro de auditoría (ISO/IEC 25010: Seguridad - Responsabilidad y
 * Eficiencia de desempeño - Comportamiento temporal).
 *
 * Deja en logs/auditoria.0.log quién hizo qué y cuándo, y cuánto tardaron las
 * operaciones principales. Nunca se deben registrar contraseñas.
 */
public final class Auditoria {

    private static final Logger LOG = Logger.getLogger("auditoria");
    private static volatile String usuarioActual = "sin-sesion";

    static {
        LOG.setUseParentHandlers(false);
        try {
            java.nio.file.Files.createDirectories(java.nio.file.Paths.get("logs"));
            // 5 archivos rotativos de hasta 1 MB cada uno (auditoria.0.log es el actual)
            FileHandler fh = new FileHandler("logs/auditoria.%g.log", 1_000_000, 5, true);
            fh.setEncoding("UTF-8");
            fh.setFormatter(new Formatter() {
                @Override
                public String format(LogRecord r) {
                    return String.format("%1$tF %1$tT %2$-7s %3$s%n",
                            new java.util.Date(r.getMillis()), r.getLevel().getName(), r.getMessage());
                }
            });
            LOG.addHandler(fh);
        } catch (IOException | SecurityException e) {
            LOG.setUseParentHandlers(true); // si no se puede escribir el archivo, usa la consola
        }
    }

    private Auditoria() {
    }

    /** Se llama al iniciar sesión para saber quién hace cada acción. */
    public static void establecerUsuario(String usuario) {
        usuarioActual = limpiar(usuario);
    }

    public static void info(String accion) {
        LOG.log(Level.INFO, "usuario=" + usuarioActual + " | " + limpiar(accion));
    }

    public static void alerta(String accion) {
        LOG.log(Level.WARNING, "usuario=" + usuarioActual + " | " + limpiar(accion));
    }

    /** Registra cuánto tardó una operación; inicioNanos se toma con System.nanoTime(). */
    public static void tiempo(String operacion, long inicioNanos) {
        long ms = (System.nanoTime() - inicioNanos) / 1_000_000;
        LOG.log(Level.INFO, "usuario=" + usuarioActual + " | TIEMPO " + limpiar(operacion) + " = " + ms + " ms");
    }

    /** Quita saltos de línea para que nadie pueda falsificar líneas del registro. */
    private static String limpiar(String texto) {
        return texto == null ? "" : texto.replaceAll("[\\r\\n]+", " ");
    }
}
