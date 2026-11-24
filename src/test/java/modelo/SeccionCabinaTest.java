package modelo;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;

class SeccionCabinaTest {

    @Test
    void asientosPorFilaIgnoraPasillos() {
        assertEquals(2, new SeccionCabina("Primera", 3, "AC").asientosPorFila());
        assertEquals(4, new SeccionCabina("Segunda", 5, "AB-CD").asientosPorFila());
        assertEquals(6, new SeccionCabina("Economica", 10, "ABC-DEF").asientosPorFila());
    }

    @Test
    void totalAsientosEsFilasPorAsientos() {
        assertEquals(60, new SeccionCabina("Economica", 10, "ABC-DEF").totalAsientos());
        assertEquals(6, new SeccionCabina("Primera", 3, "AC").totalAsientos());
    }

    @Test
    void sinFilasNoHayAsientos() {
        assertEquals(0, new SeccionCabina("Vacia", 0, "ABC-DEF").totalAsientos());
    }

    @Test
    void constructorYSettersGuardanLosDatos() {
        SeccionCabina s = new SeccionCabina();
        s.setNombreClase("Ejecutiva");
        s.setFilas(4);
        s.setDistribucion("A-BC-D");
        assertEquals("Ejecutiva", s.getNombreClase());
        assertEquals(4, s.getFilas());
        assertEquals("A-BC-D", s.getDistribucion());
        assertEquals(16, s.totalAsientos());
    }

    @ParameterizedTest(name = "distribucion \"{0}\" = {1} asientos por fila")
    @CsvSource({"AC, 2", "AB-CD, 4", "ABC-DEF, 6", "A-BC-D, 4", "ABC-DEF-GHI, 9", "A, 1", "-, 0", "---, 0"})
    void asientosPorFilaSegunDistribucion(String distribucion, int esperado) {
        assertEquals(esperado, new SeccionCabina("X", 1, distribucion).asientosPorFila());
    }

    @ParameterizedTest(name = "{0} filas de \"{1}\" = {2} asientos")
    @CsvSource({"1, AC, 2", "30, ABC-DEF, 180", "0, AC, 0", "25, A-BC-D, 100"})
    void totalAsientosSegunFilasYDistribucion(int filas, String distribucion, int esperado) {
        assertEquals(esperado, new SeccionCabina("X", filas, distribucion).totalAsientos());
    }

    @Test
    void distribucionVaciaNoTieneAsientos() {
        SeccionCabina s = new SeccionCabina("Vacia", 5, "");
        assertEquals(0, s.asientosPorFila());
        assertEquals(0, s.totalAsientos());
    }

    @Test
    void constructorVacioDejaValoresPorDefecto() {
        SeccionCabina s = new SeccionCabina();
        assertNull(s.getNombreClase());
        assertNull(s.getDistribucion());
        assertEquals(0, s.getFilas());
    }

    @Test
    void constructorConParametrosGuardaLosDatos() {
        SeccionCabina s = new SeccionCabina("Primera", 3, "AC");
        assertEquals("Primera", s.getNombreClase());
        assertEquals(3, s.getFilas());
        assertEquals("AC", s.getDistribucion());
    }

    @Test
    void cambiarFilasODistribucionActualizaElTotal() {
        SeccionCabina s = new SeccionCabina("Economica", 10, "ABC-DEF");
        assertEquals(60, s.totalAsientos());
        s.setFilas(20);
        assertEquals(120, s.totalAsientos());
        s.setDistribucion("AB-CD");
        assertEquals(80, s.totalAsientos());
    }
}
