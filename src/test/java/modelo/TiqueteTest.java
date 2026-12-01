package modelo;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import controlador.TiqueteControlador;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import static org.junit.jupiter.api.Assertions.*;

class TiqueteTest {

    @Test
    void toStringMuestraIdNumeroYVuelo() {
        Tiquete t = new Tiquete();
        t.setIdTiquete(5);
        t.setNumeroTiquete("TQ-0005");
        t.setNumeroVuelo("AV-123");
        assertEquals("5 - TQ-0005 (Vuelo AV-123)", t.toString());
    }

    @Test
    void totalPagarConservaLaPrecision() {
        Tiquete t = new Tiquete();
        t.setTotalPagar(new BigDecimal("350000.50"));
        assertEquals(0, new BigDecimal("350000.50").compareTo(t.getTotalPagar()));
    }

    // ---------- Modelo ----------

    @Test
    void tiqueteNuevoTieneValoresPorDefecto() {
        Tiquete t = new Tiquete();
        assertEquals(0, t.getIdTiquete());
        assertEquals(0, t.getIdVuelo());
        assertNull(t.getNumeroTiquete());
        assertNull(t.getTotalPagar());
        assertNull(t.getMetodoPago());
        assertEquals("0 - null (Vuelo null)", t.toString());
    }

    @Test
    void settersYGettersGuardanLosDatos() {
        Tiquete t = new Tiquete();
        t.setMetodoPago("Tarjeta");
        t.setIdVuelo(9);
        t.setOrigenRuta("Bogota");
        t.setDestinoRuta("Cali");
        assertEquals("Tarjeta", t.getMetodoPago());
        assertEquals(9, t.getIdVuelo());
        assertEquals("Bogota", t.getOrigenRuta());
        assertEquals("Cali", t.getDestinoRuta());
    }

    @Test
    void totalPagarCeroSeConserva() {
        Tiquete t = new Tiquete();
        t.setTotalPagar(BigDecimal.ZERO);
        assertEquals(0, t.getTotalPagar().signum());
    }

    // ---------- Validaciones de TiqueteControlador (antes de tocar la BD) ----------

    private final TiqueteControlador controlador = new TiqueteControlador();

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void guardarRechazaNumeroVacio(String numero) {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> controlador.guardarTiquete(0, numero, new BigDecimal("100"), "Tarjeta", 1));
        assertTrue(e.getMessage().contains("número de tiquete"));
    }

    @Test
    void guardarRechazaTotalNulo() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> controlador.guardarTiquete(0, "TQ-1", null, "Tarjeta", 1));
        assertTrue(e.getMessage().contains("total a pagar"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"-1", "-0.01", "-350000"})
    void guardarRechazaTotalNegativo(String total) {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> controlador.guardarTiquete(0, "TQ-1", new BigDecimal(total), "Tarjeta", 1));
        assertTrue(e.getMessage().contains("total a pagar"));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, -50})
    void guardarRechazaVueloNoSeleccionado(int idVuelo) {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> controlador.guardarTiquete(0, "TQ-1", new BigDecimal("100"), "Tarjeta", idVuelo));
        assertTrue(e.getMessage().contains("vuelo"));
    }

    @Test
    void guardarValidaPrimeroElNumeroYLuegoElTotal() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> controlador.guardarTiquete(0, "", null, "Tarjeta", 0));
        assertTrue(e.getMessage().contains("número de tiquete"));
    }

    @Test
    void actualizarRechazaTiqueteNulo() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> controlador.actualizarTiquete(null));
        assertTrue(e.getMessage().contains("editar"));
    }

    @Test
    void actualizarRechazaTiqueteSinId() {
        assertThrows(IllegalArgumentException.class,
                () -> controlador.actualizarTiquete(new Tiquete()));
    }

    @Test
    void actualizarValidaLosCamposDelTiquete() {
        Tiquete t = new Tiquete();
        t.setIdTiquete(5);
        t.setTotalPagar(new BigDecimal("100"));
        t.setIdVuelo(1);
        // sin numero de tiquete
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> controlador.actualizarTiquete(t));
        assertTrue(e.getMessage().contains("número de tiquete"));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, -3})
    void eliminarRechazaIdInvalido(int id) {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> controlador.eliminarTiquete(id));
        assertTrue(e.getMessage().contains("eliminar"));
    }
}
