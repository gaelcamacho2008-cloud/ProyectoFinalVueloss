package modelo;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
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

    @Test
    void totalPagarCeroSeConserva() {
        Tiquete t = new Tiquete();
        t.setTotalPagar(BigDecimal.ZERO);
        assertEquals(0, t.getTotalPagar().signum());
    }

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
}