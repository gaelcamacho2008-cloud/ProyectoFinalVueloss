package modelo;

public class Equipaje {

    // Identificador único del registro de equipaje en la base de datos
    private int idEquipaje;
    // Nombre del pasajero al que pertenece o está vinculado el equipaje
    private String nombrePasajero;
    // Peso del equipaje en kilogramos
    private double peso;
    // Tipo o categoría del equipaje (ej. Maleta de mano, Equipaje de bodega)
    private String tipoEquipaje;
    // Costo adicional generado por exceso de peso u otras tarifas de equipaje
    private double costoAdicional;
    // Estado operativo actual del equipaje (ej. Registrado, Facturado, Entregado)
    private String estadoEquipaje;
    // Identificador del pasajero asociado; puede ser null si el equipaje está registrado sin un pasajero vinculado
    private Integer idPasajero; // puede ser null (equipaje sin pasajero asociado)

    // Constructor vacío por defecto para la creación de objetos sin inicializar atributos
    public Equipaje() {
    }

    // Método para obtener el ID del equipaje
    public int getIdEquipaje() {
        return idEquipaje;
    }

    // Método para establecer o modificar el ID del equipaje
    public void setIdEquipaje(int idEquipaje) {
        this.idEquipaje = idEquipaje;
    }

    // Método para obtener el nombre del pasajero del equipaje
    public String getNombrePasajero() {
        return nombrePasajero;
    }

    // Método para establecer o modificar el nombre del pasajero del equipaje
    public void setNombrePasajero(String nombrePasajero) {
        this.nombrePasajero = nombrePasajero;
    }

    // Método para obtener el peso del equipaje
    public double getPeso() {
        return peso;
    }

    // Método para establecer o modificar el peso del equipaje
    public void setPeso(double peso) {
        this.peso = peso;
    }

    // Método para obtener el tipo de equipaje
    public String getTipoEquipaje() {
        return tipoEquipaje;
    }

    // Método para establecer o modificar el tipo de equipaje
    public void setTipoEquipaje(String tipoEquipaje) {
        this.tipoEquipaje = tipoEquipaje;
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

    // Método para obtener el ID del pasajero vinculado
    public Integer getIdPasajero() {
        return idPasajero;
    }

    // Método para establecer o modificar el ID del pasajero vinculado
    public void setIdPasajero(Integer idPasajero) {
        this.idPasajero = idPasajero;
    }
}
