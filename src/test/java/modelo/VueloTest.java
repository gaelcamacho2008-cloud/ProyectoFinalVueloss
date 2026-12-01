package modelo;

import java.sql.Date;
import org.junit.jupiter.api.Test;
import controlador.VueloControlador;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;

class VueloTest {

    @Test
    void toStringMuestraIdNumeroYRuta() {
        Vuelo v = new Vuelo();
        v.setIdVuelo(7);
        v.setNumeroVuelo("AV-123");
        v.setOrigenRuta("Bogota");
        v.setDestinoRuta("Medellin");
        assertEquals("7 - AV-123 (Bogota -> Medellin)", v.toString());
    }

    @Test
    void settersYGettersGuardanLosDatos() {
        Vuelo v = new Vuelo();
        Date salida = Date.valueOf("2026-11-01");
        Date llegada = Date.valueOf("2026-11-02");
        v.setNumeroVuelo("LA-900");
        v.setTipoVuelo("Nacional");
        v.setFechaSalida(salida);
        v.setHoraSalida("21:00");
        v.setFechaLlegada(llegada);
        v.setHoraLlegada("23:30");
        v.setEstado("Programado");
        v.setIdRuta(3);
        v.setIdAvion(4);
        v.setModeloAvion("A320");

        assertEquals("LA-900", v.getNumeroVuelo());
        assertEquals("Nacional", v.getTipoVuelo());
        assertEquals(salida, v.getFechaSalida());
        assertEquals("21:00", v.getHoraSalida());
        assertEquals(llegada, v.getFechaLlegada());
        assertEquals("23:30", v.getHoraLlegada());
        assertEquals("Programado", v.getEstado());
        assertEquals(3, v.getIdRuta());
        assertEquals(4, v.getIdAvion());
        assertEquals("A320", v.getModeloAvion());
    }

    @Test
    void vueloNuevoTieneValoresPorDefecto() {
        Vuelo v = new Vuelo();
        assertEquals(0, v.getIdVuelo());
        assertNull(v.getNumeroVuelo());
        assertNull(v.getEstado());
    }

    @Test
    void toStringConValoresPorDefecto() {
        assertEquals("0 - null (null -> null)", new Vuelo().toString());
    }

    @ParameterizedTest(name = "{0} {1} {2}")
    @CsvSource({"1, AV-1, Bogota, Cali", "22, LA-900, Medellin, Cartagena", "333, XX-0, Cali, Bogota"})
    void toStringConDistintosVuelos(int id, String numero, String origen, String destino) {
        Vuelo v = new Vuelo();
        v.setIdVuelo(id);
        v.setNumeroVuelo(numero);
        v.setOrigenRuta(origen);
        v.setDestinoRuta(destino);
        assertEquals(id + " - " + numero + " (" + origen + " -> " + destino + ")", v.toString());
    }

    @Test
    void fechasYHorasNuevasSonNulas() {
        Vuelo v = new Vuelo();
        assertNull(v.getFechaSalida());
        assertNull(v.getFechaLlegada());
        assertNull(v.getHoraSalida());
        assertNull(v.getHoraLlegada());
        assertNull(v.getTipoVuelo());
        assertEquals(0, v.getIdRuta());
        assertEquals(0, v.getIdAvion());
    }

    @Test
    void fechaSePuedeQuitarConNull() {
        Vuelo v = new Vuelo();
        v.setFechaSalida(Date.valueOf("2026-11-01"));
        v.setFechaSalida(null);
        assertNull(v.getFechaSalida());
    }

    @Test
    void reglasDeNegocioDelControladorTienenLosValoresEsperados() {
        assertEquals(45, VueloControlador.MINUTOS_ENTRE_VUELOS);
        assertEquals(180, VueloControlador.MARGEN_MAX_SOBRE_DURACION);
        assertEquals(0, VueloControlador.MINUTOS_CIERRE_VENTA);
    }
}
