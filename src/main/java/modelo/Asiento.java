package modelo;

public class Asiento {

    // Identificador único del asiento en la base de datos[cite: 2]
    private int idAsiento;
    // Número o código asignado al asiento (ej. 12A, 1B)[cite: 2]
    private String numeroAsiento;
    // Clase o categoría a la que pertenece el asiento (ej. Económica, Primera clase)[cite: 2]
    private String claseAsiento;
    // Estado actual del asiento (ej. Disponible, Ocupado)[cite: 2]
    private String estadoAsiento;
    // Identificador del avión al cual pertenece este asiento[cite: 2]
    private int idAvion;

    // Constructor vacío por defecto para la creación de objetos sin inicializar atributos[cite: 2]
    public Asiento() {
    }

    // Método para obtener el ID del asiento[cite: 2]
    public int getIdAsiento() {
        return idAsiento;
    }

    // Método para establecer o modificar el ID del asiento[cite: 2]
    public void setIdAsiento(int idAsiento) {
        this.idAsiento = idAsiento;
    }

    // Método para obtener el número de asiento[cite: 2]
    public String getNumeroAsiento() {
        return numeroAsiento;
    }

    // Método para establecer o modificar el número de asiento[cite: 2]
    public void setNumeroAsiento(String numeroAsiento) {
        this.numeroAsiento = numeroAsiento;
    }

    // Método para obtener la clase del asiento[cite: 2]
    public String getClaseAsiento() {
        return claseAsiento;
    }

    // Método para establecer o modificar la clase del asiento[cite: 2]
    public void setClaseAsiento(String claseAsiento) {
        this.claseAsiento = claseAsiento;
    }

    // Método para obtener el estado actual del asiento[cite: 2]
    public String getEstadoAsiento() {
        return estadoAsiento;
    }

    // Método para establecer o modificar el estado actual del asiento[cite: 2]
    public void setEstadoAsiento(String estadoAsiento) {
        this.estadoAsiento = estadoAsiento;
    }

    // Método para obtener el ID del avión asociado al asiento[cite: 2]
    public int getIdAvion() {
        return idAvion;
    }

    // Método para establecer o modificar el ID del avión asociado al asiento[cite: 2]
    public void setIdAvion(int idAvion) {
        this.idAvion = idAvion;
    }
}
