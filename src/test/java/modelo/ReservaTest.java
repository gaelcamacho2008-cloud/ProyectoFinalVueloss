package modelo;

import java.sql.Date;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import static org.junit.jupiter.api.Assertions.*;

class ReservaTest {

    @Test
    void toStringMuestraIdEstadoYPasajero() {
        Reserva r = new Reserva();
        r.setIdReserva(12);
        r.setEstadoReserva("Activa");
        r.setNombrePasajero("Ana Perez");
        assertEquals("12 - Activa (Ana Perez)", r.toString());
    }

    @Test
    void asientoPuedeSerNullEnReservasAntiguas() {
        Reserva r = new Reserva();
        assertNull(r.getIdAsientoVuelo());
        assertNull(r.getNumeroAsiento());
    }

    @Test
    void asientoSeGuardaYSePuedeQuitar() {
        Reserva r = new Reserva();
        r.setIdAsientoVuelo(15);
        r.setNumeroAsiento("12A");
        assertEquals(15, r.getIdAsientoVuelo());
        assertEquals("12A", r.getNumeroAsiento());
        r.setIdAsientoVuelo(null);
        assertNull(r.getIdAsientoVuelo());
    }

    @Test
    void settersYGettersGuardanLosDatos() {
        Reserva r = new Reserva();
        Date fecha = Date.valueOf("2026-10-21");
        r.setFechaReserva(fecha);
        r.setIdPasajero(1);
        r.setIdTiquete(2);
        r.setIdEquipaje(3);
        r.setNumeroDocumento("1020304050");
        r.setNumeroVuelo("AV-123");
        r.setOrigenRuta("Bogota");
        r.setDestinoRuta("Cali");
        assertEquals(fecha, r.getFechaReserva());
        assertEquals(1, r.getIdPasajero());
        assertEquals(2, r.getIdTiquete());
        assertEquals(3, r.getIdEquipaje());
        assertEquals("1020304050", r.getNumeroDocumento());
        assertEquals("AV-123", r.getNumeroVuelo());
        assertEquals("Bogota", r.getOrigenRuta());
        assertEquals("Cali", r.getDestinoRuta());
    }

    @Test
    void reservaNuevaTieneValoresPorDefecto() {
        Reserva r = new Reserva();
        assertEquals(0, r.getIdReserva());
        assertEquals(0, r.getIdPasajero());
        assertEquals(0, r.getIdTiquete());
        assertEquals(0, r.getIdEquipaje());
        assertNull(r.getFechaReserva());
        assertNull(r.getEstadoReserva());
        assertNull(r.getNombrePasajero());
        assertEquals("0 - null (null)", r.toString());
    }

    @ParameterizedTest(name = "estado \"{0}\"")
    @ValueSource(strings = {"Activa", "Cancelada", "Pendiente", "Finalizada"})
    void toStringMuestraCualquierEstado(String estado) {
        Reserva r = new Reserva();
        r.setIdReserva(3);
        r.setEstadoReserva(estado);
        r.setNombrePasajero("Luis Gomez");
        assertEquals("3 - " + estado + " (Luis Gomez)", r.toString());
    }

    @Test
    void datosDelVueloSeGuardan() {
        Reserva r = new Reserva();
        Date salida = Date.valueOf("2026-11-05");
        r.setFechaSalida(salida);
        r.setHoraSalida("08:15");
        r.setModeloAvion("A320");
        assertEquals(salida, r.getFechaSalida());
        assertEquals("08:15", r.getHoraSalida());
        assertEquals("A320", r.getModeloAvion());
    }

    @Test
    void estadoSePuedeCambiar() {
        Reserva r = new Reserva();
        r.setEstadoReserva("Activa");
        r.setEstadoReserva("Cancelada");
        assertEquals("Cancelada", r.getEstadoReserva());
    }

    @Test
    void numeroDeAsientoSePuedeQuitar() {
        Reserva r = new Reserva();
        r.setNumeroAsiento("3C");
        r.setNumeroAsiento(null);
        assertNull(r.getNumeroAsiento());
    }
}
