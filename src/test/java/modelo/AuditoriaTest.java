package modelo;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Responsabilidad (quién hizo qué) y comportamiento temporal (cuánto tardó). */
class AuditoriaTest {

    private static final Path ARCHIVO = Paths.get("logs", "auditoria.0.log");

    private String leerRegistro() throws IOException {
        Assumptions.assumeTrue(Files.exists(ARCHIVO), "No se pudo crear el archivo de registro en este entorno");
        return new String(Files.readAllBytes(ARCHIVO), StandardCharsets.UTF_8);
    }

    @Test
    void registraQuienHizoLaAccion() throws IOException {
        Auditoria.establecerUsuario("usuario-prueba");
        Auditoria.info("Accion de prueba 123");
        assertTrue(leerRegistro().contains("usuario=usuario-prueba | Accion de prueba 123"));
    }

    @Test
    void unSaltoDeLineaNoPermiteFalsificarRegistros() throws IOException {
        Auditoria.establecerUsuario("usuario-prueba");
        Auditoria.info("accion-falsa\nINFO usuario=otro | Login correcto");
        String contenido = leerRegistro();
        assertTrue(contenido.contains("accion-falsa INFO usuario=otro | Login correcto"));
        assertFalse(contenido.contains("\nINFO usuario=otro | Login correcto"));
    }

    @Test
    void registraElTiempoDeRespuestaEnMilisegundos() throws IOException {
        Auditoria.establecerUsuario("usuario-prueba");
        Auditoria.tiempo("Operacion de prueba", System.nanoTime());
        String contenido = leerRegistro();
        assertTrue(contenido.contains("TIEMPO Operacion de prueba = "));
        assertTrue(contenido.contains(" ms"));
    }
}
