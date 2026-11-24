package modelo;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Modifier;
import static org.junit.jupiter.api.Assertions.*;

class DuracionRutaTest {

    @ParameterizedTest(name = "\"{0}\" = {1} min")
    @CsvSource(delimiter = '|', value = {
        "1:30 | 90",
        "01:30 | 90",
        "1h 30m | 90",
        "1h30 | 90",
        "1 h 30 min | 90",
        "2h | 120",
        "2 horas | 120",
        "45m | 45",
        "45 min | 45",
        "90 minutos | 90",
        "1.5h | 90",
        "1,5 horas | 90",
        "1 hora 20 minutos | 80",
        "1 hora y 20 minutos | 80",
        "2H 15M | 135",
        "24:00 | 1440"
    })
    void interpretaFormatosValidos(String texto, int esperado) {
        assertEquals(esperado, DuracionRuta.minutos(texto));
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc", "0:00", "0 min", "25h", "1h 75m", "1:75", "hola 30m", "--"})
    void devuelveMenosUnoSiEsInvalido(String texto) {
        assertEquals(-1, DuracionRuta.minutos(texto));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void devuelveMenosUnoSiNuloOVacio(String texto) {
        assertEquals(-1, DuracionRuta.minutos(texto));
    }

    @Test
    void formatoLegible() {
        assertEquals("1 h 30 min", DuracionRuta.formato(90));
        assertEquals("2 h", DuracionRuta.formato(120));
        assertEquals("45 min", DuracionRuta.formato(45));
    }

    @Test
    void formatoYMinutosSonInversos() {
        for (int m : new int[]{1, 59, 60, 61, 90, 125, 1440}) {
            assertEquals(m, DuracionRuta.minutos(DuracionRuta.formato(m)),
                    "ida y vuelta fallo para " + m);
        }
    }

    @ParameterizedTest(name = "\"{0}\" = {1} min")
    @CsvSource(delimiter = '|', value = {
        "1:30:00 | 90", "1:00 | 60", "0:01 | 1", "3 h | 180", "0.5h | 30",
        "1.25 h | 75", "1 hora | 60", "1hr 15mins | 75", "30 minutos | 30",
        "1 minuto | 1", "1m | 1", "24h | 1440", "1h 59m | 119",
        "2 horas con 30 minutos | 150", "2h 30 | 150"
    })
    void interpretaMasFormatosValidos(String texto, int esperado) {
        assertEquals(esperado, DuracionRuta.minutos(texto));
    }

    @ParameterizedTest
    @ValueSource(strings = {"30", "1:5", "1:60", "100:00", "-30m", "24:01", "1441 min",
        "1h 100", "1h30x", "ab 1h", "3 dias", "h", "m"})
    void devuelveMenosUnoConMasEntradasInvalidas(String texto) {
        assertEquals(-1, DuracionRuta.minutos(texto));
    }

    @Test
    void ignoraEspaciosYMayusculas() {
        assertEquals(120, DuracionRuta.minutos("   2H   "));
        assertEquals(135, DuracionRuta.minutos("2 HORAS 15 MINUTOS"));
    }

    @Test
    void comaYPuntoDecimalDanElMismoResultado() {
        assertEquals(DuracionRuta.minutos("1.5h"), DuracionRuta.minutos("1,5h"));
    }

    @Test
    void limitesDelRangoPermitido() {
        assertEquals(1, DuracionRuta.minutos("1 min"));
        assertEquals(1440, DuracionRuta.minutos("24 h"));
        assertEquals(-1, DuracionRuta.minutos("0h"));
        assertEquals(-1, DuracionRuta.minutos("24h 1m"));
    }

    @Test
    void formatoCasosBorde() {
        assertEquals("1 min", DuracionRuta.formato(1));
        assertEquals("1 h", DuracionRuta.formato(60));
        assertEquals("1 h 1 min", DuracionRuta.formato(61));
        assertEquals("24 h", DuracionRuta.formato(1440));
    }

    @Test
    void mensajeDeFormatosNoEstaVacio() {
        assertNotNull(DuracionRuta.FORMATOS);
        assertFalse(DuracionRuta.FORMATOS.trim().isEmpty());
    }

    @Test
    void esClaseUtilitariaNoInstanciable() throws Exception {
        assertTrue(Modifier.isFinal(DuracionRuta.class.getModifiers()));
        assertTrue(Modifier.isPrivate(DuracionRuta.class.getDeclaredConstructor().getModifiers()));
    }
}
