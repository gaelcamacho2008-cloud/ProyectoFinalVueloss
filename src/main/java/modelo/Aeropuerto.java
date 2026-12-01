package modelo;

public class Aeropuerto {

    // Identificador único del aeropuerto en la base de datos
    private int idAeropuerto;
    // Código IATA asignado al aeropuerto (ej. BOG, FLA)
    private String iata;
    // Nombre oficial o comercial del aeropuerto
    private String nombre;

    // Constructor vacío por defecto para la creación de objetos sin inicializar atributos
    public Aeropuerto() {
    }

    // Método para obtener el ID del aeropuerto
    public int getIdAeropuerto() {
        return idAeropuerto;
    }

    // Método para establecer o modificar el ID del aeropuerto
    public void setIdAeropuerto(int idAeropuerto) {
        this.idAeropuerto = idAeropuerto;
    }

    // Método para obtener el código IATA del aeropuerto
    public String getIata() {
        return iata;
    }

    // Método para establecer o modificar el código IATA del aeropuerto
    public void setIata(String iata) {
        this.iata = iata;
    }

    // Método para obtener el nombre del aeropuerto
    public String getNombre() {
        return nombre;
    }

    // Método para establecer o modificar el nombre del aeropuerto
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    // Sobrescritura del método toString para devolver una cadena formateada con el nombre y el código IATA entre paréntesis (ej. Aeropuerto Gustavo Artunduaga (FLA)), útil para interfaces de usuario
    @Override
    public String toString() {
        return nombre + " (" + iata + ")";
    }
}
