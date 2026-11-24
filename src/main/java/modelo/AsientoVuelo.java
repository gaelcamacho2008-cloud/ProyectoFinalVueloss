package modelo;

public class AsientoVuelo {

    // Identificador único de la asignación del asiento en el vuelo dentro de la base de datos
    private int idAsientoVuelo;
    // Identificador único del vuelo al que pertenece este asiento asociado
    private int idVuelo;
    // Identificador único del asiento físico base del avión
    private int idAsiento;
    // Número o código asignado al asiento (ej. 12A)
    private String numeroAsiento;
    // Estado actual del asiento en el contexto de este vuelo (ej. Disponible, Ocupado)
    private String estado;

    // Datos de la configuracion fisica del avion, para poder dibujar
    // la cabina real (filas/columnas/pasillos) en SeleccionarAsiento.
    // Número de fila física correspondiente dentro de la cabina del avión
    private int fila;
    // Número de columna o posición horizontal correspondiente en la distribución de la cabina
    private int columna;
    // Clase o categoría del asiento en el vuelo específico (ej. Económica, Primera)
    private String claseAsiento;

    // Constructor vacío por defecto para la creación de objetos sin inicializar atributos
    public AsientoVuelo() {
    }

    // Método para obtener el identificador del asiento de vuelo
    public int getIdAsientoVuelo() {
        return idAsientoVuelo;
    }

    // Método para establecer o modificar el identificador del asiento de vuelo
    public void setIdAsientoVuelo(int idAsientoVuelo) {
        this.idAsientoVuelo = idAsientoVuelo;
    }

    // Método para obtener el ID del vuelo asociado
    public int getIdVuelo() {
        return idVuelo;
    }

    // Método para establecer o modificar el ID del vuelo asociado
    public void setIdVuelo(int idVuelo) {
        this.idVuelo = idVuelo;
    }

    // Método para obtener el ID del asiento base
    public int getIdAsiento() {
        return idAsiento;
    }

    // Método para establecer o modificar el ID del asiento base
    public void setIdAsiento(int idAsiento) {
        this.idAsiento = idAsiento;
    }

    // Método para obtener el número de asiento
    public String getNumeroAsiento() {
        return numeroAsiento;
    }

    // Método para establecer o modificar el número de asiento
    public void setNumeroAsiento(String numeroAsiento) {
        this.numeroAsiento = numeroAsiento;
    }

    // Método para obtener el estado actual del asiento en el vuelo
    public String getEstado() {
        return estado;
    }

    // Método para establecer o modificar el estado actual del asiento en el vuelo
    public void setEstado(String estado) {
        this.estado = estado;
    }

    // Método para obtener la fila física del asiento
    public int getFila() {
        return fila;
    }

    // Método para establecer o modificar la fila física del asiento
    public void setFila(int fila) {
        this.fila = fila;
    }

    // Método para obtener la columna física del asiento
    public int getColumna() {
        return columna;
    }

    // Método para establecer o modificar la columna física del asiento
    public void setColumna(int columna) {
        this.columna = columna;
    }

    // Método para obtener la clase de asiento
    public String getClaseAsiento() {
        return claseAsiento;
    }

    // Método para establecer o modificar la clase de asiento
    public void setClaseAsiento(String claseAsiento) {
        this.claseAsiento = claseAsiento;
    }
}
