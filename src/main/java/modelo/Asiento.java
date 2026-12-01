package modelo;

public class Asiento {

    // Identificador único del asiento en la base de datos
    private int idAsiento;
    // Número o código asignado al asiento (ej. 12A, 1B)
    private String numeroAsiento;
    // Clase o categoría a la que pertenece el asiento (ej. Económica, Primera clase)
    private String claseAsiento;
    // Estado actual del asiento (ej. Disponible, Ocupado)
    private String estadoAsiento;
    // Identificador del avión al cual pertenece este asiento
    private int idAvion;

    // Constructor vacío por defecto para la creación de objetos sin inicializar atributos
    public Asiento() {
    }

    // Método para obtener el ID del asiento
    public int getIdAsiento() {
        return idAsiento;
    }

    // Método para establecer o modificar el ID del asiento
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

    // Método para obtener la clase del asiento
    public String getClaseAsiento() {
        return claseAsiento;
    }

    // Método para establecer o modificar la clase del asiento
    public void setClaseAsiento(String claseAsiento) {
        this.claseAsiento = claseAsiento;
    }

    // Método para obtener el estado actual del asiento
    public String getEstadoAsiento() {
        return estadoAsiento;
    }

    // Método para establecer o modificar el estado actual del asiento
    public void setEstadoAsiento(String estadoAsiento) {
        this.estadoAsiento = estadoAsiento;
    }

    // Método para obtener el ID del avión asociado al asiento
    public int getIdAvion() {
        return idAvion;
    }

    // Método para establecer o modificar el ID del avión asociado al asiento
    public void setIdAvion(int idAvion) {
        this.idAvion = idAvion;
    }
}
