package modelo;

public class Ruta {

    // Identificador único de la ruta en la base de datos
    private int idRuta;
    // Ciudad o aeropuerto de origen de la ruta
    private String origen;
    // Ciudad o aeropuerto de destino de la ruta
    private String destino;
    // Duración estimada del trayecto en formato de texto libre (ej. "1h 30m")
    private String duracion;
    // Identificador del aeropuerto asociado a la ruta
    private int idAeropuerto;

    // Nombre del aeropuerto asociado (campo complementario para visualización)
    private String nombreAeropuerto;

    // Constructor vacío por defecto para la creación de objetos sin inicializar atributos
    public Ruta() {
    }

    // Método para obtener el ID de la ruta
    public int getIdRuta() {
        return idRuta;
    }

    // Método para establecer o modificar el ID de la ruta
    public void setIdRuta(int idRuta) {
        this.idRuta = idRuta;
    }

    // Método para obtener el origen de la ruta
    public String getOrigen() {
        return origen;
    }

    // Método para establecer o modificar el origen de la ruta
    public void setOrigen(String origen) {
        this.origen = origen;
    }

    // Método para obtener el destino de la ruta
    public String getDestino() {
        return destino;
    }

    // Método para establecer o modificar el destino de la ruta
    public void setDestino(String destino) {
        this.destino = destino;
    }

    // Método para obtener la duración de la ruta
    public String getDuracion() {
        return duracion;
    }

    // Método para establecer o modificar la duración de la ruta
    public void setDuracion(String duracion) {
        this.duracion = duracion;
    }

    // Método para obtener el ID del aeropuerto asociado
    public int getIdAeropuerto() {
        return idAeropuerto;
    }

    // Método para establecer o modificar el ID del aeropuerto asociado
    public void setIdAeropuerto(int idAeropuerto) {
        this.idAeropuerto = idAeropuerto;
    }

    // Método para obtener el nombre del aeropuerto asociado
    public String getNombreAeropuerto() {
        return nombreAeropuerto;
    }

    // Método para establecer o modificar el nombre del aeropuerto asociado
    public void setNombreAeropuerto(String nombreAeropuerto) {
        this.nombreAeropuerto = nombreAeropuerto;
    }

    // Sobrescritura del método toString para retornar una representación formateada (ID - Origen -> Destino), útil para interfaces gráficas y listas desplegables
    @Override
    public String toString() {
        return idRuta + " - " + origen + " -> " + destino;
    }
}
