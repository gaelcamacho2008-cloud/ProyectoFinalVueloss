package modelo;

import java.time.LocalDateTime;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Modifier;
import static org.junit.jupiter.api.Assertions.*;

class RelojTest {

    @ParameterizedTest(name = "\"{0}\" -> {1}:{2}")
    @CsvSource({
        "21:00, 21, 0",
        "9:00, 9, 0",
        "09:00:00, 9, 0",
        "9:00pm, 21, 0",
        "9:00 PM, 21, 0",
        "9:00 p.m., 21, 0",
        "9pm, 21, 0",
        "12:30 a. m., 0, 30",
        "12:00pm, 12, 0",
        "12am, 0, 0",
        "23:59, 23, 59",
        "0:00, 0, 0"
    })
    @DisplayName("parseHora acepta varios formatos validos")
    void parseHoraFormatosValidos(String texto, int hora, int minuto) {
        assertEquals(LocalTime.of(hora, minuto), Reloj.parseHora(texto));
    }

    @ParameterizedTest
    @ValueSource(strings = {"24:00", "25:00", "10:60", "13pm", "0pm", "abc", "9:5", "9:00xm", "-1:00"})
    @DisplayName("parseHora devuelve null con horas invalidas")
    void parseHoraInvalidas(String texto) {
        assertNull(Reloj.parseHora(texto));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    @DisplayName("parseHora devuelve null con null o vacio")
    void parseHoraNulaOVacia(String texto) {
        assertNull(Reloj.parseHora(texto));
    }

    @Test
    void formatoHoraRellenaConCeros() {
        assertEquals("09:05", Reloj.formatoHora(LocalTime.of(9, 5)));
        assertEquals("00:00", Reloj.formatoHora(LocalTime.MIDNIGHT));
        assertEquals("23:59", Reloj.formatoHora(LocalTime.of(23, 59)));
    }

    @Test
    void textoUsaFormatoMySQL() {
        assertEquals("2026-10-21 08:05:09",
                Reloj.texto(LocalDateTime.of(2026, 10, 21, 8, 5, 9)));
    }

    @Test
    void ahoraTextoTieneFormatoValido() {
        assertTrue(Reloj.ahoraTexto().matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}"));
    }

    @Test
    void zonaEsBogota() {
        assertEquals("America/Bogota", Reloj.ZONA.getId());
    }

    @Test
    void ahoraYHoyCoinciden() {
        // Si se ejecuta justo a medianoche podria fallar; es muy poco probable
        assertEquals(Reloj.hoy(), Reloj.ahora().toLocalDate());
    }

    @ParameterizedTest(name = "\"{0}\" -> {1}:{2}")
    @CsvSource({
        "00:00, 0, 0",
        "07:05:30, 7, 5",
        "12:59pm, 12, 59",
        "1:05 AM, 1, 5",
        "11:59 p.m., 23, 59",
        "9a, 9, 0",
        "9p, 21, 0",
        "12 pm, 12, 0",
        "12:00 AM, 0, 0"
    })
    void parseHoraMasFormatosValidos(String texto, int hora, int minuto) {
        assertEquals(LocalTime.of(hora, minuto), Reloj.parseHora(texto));
    }

    @ParameterizedTest
    @ValueSource(strings = {"12:60", "0am", "13am", "9:00:", "12:5", "1:2:3", "9 30",
        "100:00", "pm", "9:00pmam", "12:00:60x"})
    void parseHoraMasInvalidas(String texto) {
        assertNull(Reloj.parseHora(texto));
    }

    @Test
    void parseHoraIgnoraEspaciosExternos() {
        assertEquals(LocalTime.of(21, 0), Reloj.parseHora("  9:00 pm  "));
    }

    @Test
    void parseHoraDescartaLosSegundos() {
        assertEquals(LocalTime.of(7, 5), Reloj.parseHora("07:05:59"));
    }

    @Test
    void formatoHoraMasCasos() {
        assertEquals("00:05", Reloj.formatoHora(LocalTime.of(0, 5)));
        assertEquals("12:00", Reloj.formatoHora(LocalTime.NOON));
        assertEquals("09:05", Reloj.formatoHora(LocalTime.of(9, 5, 59)));
    }

    @Test
    void formatoHoraYParseHoraSonInversos() {
        for (LocalTime h : new LocalTime[]{LocalTime.MIDNIGHT, LocalTime.of(9, 5),
            LocalTime.NOON, LocalTime.of(23, 59)}) {
            assertEquals(h, Reloj.parseHora(Reloj.formatoHora(h)));
        }
    }

    @Test
    void textoMasCasos() {
        assertEquals("2026-01-02 03:04:05", Reloj.texto(LocalDateTime.of(2026, 1, 2, 3, 4, 5)));
        assertEquals("2026-12-31 00:00:00", Reloj.texto(LocalDateTime.of(2026, 12, 31, 0, 0, 0)));
    }

    @Test
    void ahoraEstaEntreDosLecturasDeLaZonaBogota() {
        LocalDateTime antes = LocalDateTime.now(Reloj.ZONA);
        LocalDateTime r = Reloj.ahora();
        LocalDateTime despues = LocalDateTime.now(Reloj.ZONA);
        assertFalse(r.isBefore(antes));
        assertFalse(r.isAfter(despues));
    }

    @Test
    void esClaseUtilitariaNoInstanciable() throws Exception {
        assertTrue(Modifier.isFinal(Reloj.class.getModifiers()));
        assertTrue(Modifier.isPrivate(Reloj.class.getDeclaredConstructor().getModifiers()));
    }
}
