package modelo;

public class Avion {

    // Identificador único del avión en la base de datos
    private int idAvion;
    // Modelo o tipo de aeronave (ej. Boeing 737, Airbus A320)
    private String modelo;
    // Capacidad total de pasajeros o asientos que posee el avión
    private int capacidadTotal;
    // Estado operativo actual del avión (ej. Activo, En Mantenimiento, Inactivo)
    private String estado;
    // Identificador de la aerolínea a la que pertenece o está asignado el avión
    private int idAerolinea;

    // Constructor vacío por defecto para la creación de objetos sin inicializar atributos
    public Avion() {
    }

    // Método para obtener el ID del avión
    public int getIdAvion() {
        return idAvion;
    }

    // Método para establecer o modificar el ID del avión
    public void setIdAvion(int idAvion) {
        this.idAvion = idAvion;
    }

    // Método para obtener el modelo del avión
    public String getModelo() {
        return modelo;
    }

    // Método para establecer o modificar el modelo del avión
    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    // Método para obtener la capacidad total de asientos del avión
    public int getCapacidadTotal() {
        return capacidadTotal;
    }

    // Método para establecer o modificar la capacidad total de asientos del avión
    public void setCapacidadTotal(int capacidadTotal) {
        this.capacidadTotal = capacidadTotal;
    }

    // Método para obtener el estado actual del avión
    public String getEstado() {
        return estado;
    }

    // Método para establecer o modificar el estado actual del avión
    public void setEstado(String estado) {
        this.estado = estado;
    }

    // Método para obtener el ID de la aerolínea propietaria o asociada
    public int getIdAerolinea() {
        return idAerolinea;
    }

    // Método para establecer o modificar el ID de la aerolínea asociada
    public void setIdAerolinea(int idAerolinea) {
        this.idAerolinea = idAerolinea;
    }
}
