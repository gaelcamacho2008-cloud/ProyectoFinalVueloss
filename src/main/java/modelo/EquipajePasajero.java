package modelo;

public class EquipajePasajero {

    // Identificador único del registro de equipaje del pasajero en la base de datos
    private int idEquipajePasajero;
    // Identificador único del pasajero al que pertenece el equipaje
    private int idPasajero;
    // Nombre completo del pasajero (campo complementario obtenido mediante consulta relacional)
    private String nombrePasajero;
    // Tipo o categoría del equipaje (ej. Maleta de mano, Equipaje facturado)
    private String tipoEquipaje;
    // Peso del equipaje en kilogramos
    private double peso;
    // Costo adicional generado por exceso de peso u otros conceptos de equipaje
    private double costoAdicional;
    // Estado actual del equipaje (ej. Registrado, Facturado, Entregado)
    private String estadoEquipaje;

    // Constructor vacío por defecto para la creación de objetos sin inicializar atributos
    public EquipajePasajero() {
    }

    // Método para obtener el ID del equipaje del pasajero
    public int getIdEquipajePasajero() {
        return idEquipajePasajero;
    }

    // Método para establecer o modificar el ID del equipaje del pasajero
    public void setIdEquipajePasajero(int idEquipajePasajero) {
        this.idEquipajePasajero = idEquipajePasajero;
    }

    // Método para obtener el ID del pasajero vinculado
    public int getIdPasajero() {
        return idPasajero;
    }

    // Método para establecer o modificar el ID del pasajero vinculado
    public void setIdPasajero(int idPasajero) {
        this.idPasajero = idPasajero;
    }

    // Método para obtener el nombre del pasajero
    public String getNombrePasajero() {
        return nombrePasajero;
    }

    // Método para establecer o modificar el nombre del pasajero
    public void setNombrePasajero(String nombrePasajero) {
        this.nombrePasajero = nombrePasajero;
    }

    // Método para obtener el tipo de equipaje
    public String getTipoEquipaje() {
        return tipoEquipaje;
    }

    // Método para establecer o modificar el tipo de equipaje
    public void setTipoEquipaje(String tipoEquipaje) {
        this.tipoEquipaje = tipoEquipaje;
    }

    // Método para obtener el peso del equipaje
    public double getPeso() {
        return peso;
    }

    // Método para establecer o modificar el peso del equipaje
    public void setPeso(double peso) {
        this.peso = peso;
    }

    // Método para obtener el costo adicional del equipaje
    public double getCostoAdicional() {
        return costoAdicional;
    }

    // Método para establecer o modificar el costo adicional del equipaje
    public void setCostoAdicional(double costoAdicional) {
        this.costoAdicional = costoAdicional;
    }

    // Método para obtener el estado actual del equipaje
    public String getEstadoEquipaje() {
        return estadoEquipaje;
    }

    // Método para establecer o modificar el estado actual del equipaje
    public void setEstadoEquipaje(String estadoEquipaje) {
        this.estadoEquipaje = estadoEquipaje;
    }
}
