package modelo;

/**
 * Representa una seccion de la cabina de un avion: un bloque de filas que
 * comparten la misma clase (Primera, Segunda, Economica...) y la misma
 * distribucion de asientos (ej. "AC", "AB-CD", "ABC-DEF").
 *
 * Se usa tanto para crear un avion nuevo (CrearAvion) como para reconstruir la
 * configuracion de uno ya guardado.
 */
public class SeccionCabina {

    // Nombre de la clase de servicio o categoría de los asientos en esta sección (ej. Económica, Ejecutiva)
    private String nombreClase;
    // Número total de filas que componen esta sección dentro de la cabina
    private int filas;
    // Patrón de distribución de los asientos por fila, utilizando guiones para indicar los pasillos (ej. "ABC-DEF")
    private String distribucion;

    // Constructor vacío por defecto para la creación de objetos sin inicializar atributos
    public SeccionCabina() {
    }

    // Constructor sobrecargado para inicializar todos los atributos principales de la sección de cabina (clase, filas y distribución)
    public SeccionCabina(String nombreClase, int filas, String distribucion) {
        this.nombreClase = nombreClase;
        this.filas = filas;
        this.distribucion = distribucion;
    }

    // Método para obtener el nombre de la clase de la sección
    public String getNombreClase() {
        return nombreClase;
    }

    // Método para establecer o modificar el nombre de la clase de la sección
    public void setNombreClase(String nombreClase) {
        this.nombreClase = nombreClase;
    }

    // Método para obtener el número de filas de la sección
    public int getFilas() {
        return filas;
    }

    // Método para establecer o modificar el número de filas de la sección
    public void setFilas(int filas) {
        this.filas = filas;
    }

    // Método para obtener la distribución de asientos de la sección
    public String getDistribucion() {
        return distribucion;
    }

    // Método para establecer o modificar la distribución de asientos de la sección
    public void setDistribucion(String distribucion) {
        this.distribucion = distribucion;
    }

    /**
     * Cuantos asientos (no pasillos) tiene una sola fila de esta seccion.
     */
    // Método para calcular la cantidad real de asientos por fila, omitiendo los caracteres de guion que representan los pasillos
    public int asientosPorFila() {
        int cantidad = 0;
        for (int i = 0; i < distribucion.length(); i++) {
            if (distribucion.charAt(i) != '-') {
                cantidad++;
            }
        }
        return cantidad;
    }

    /**
     * Total de asientos de la seccion completa (filas x asientos por fila).
     */
    // Método para calcular el número total de asientos que conforman toda la sección multiplicando las filas por los asientos de cada fila
    public int totalAsientos() {
        return filas * asientosPorFila();
    }
}
