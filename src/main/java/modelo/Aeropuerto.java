package modelo;

public class Aeropuerto {

    // Identificador único del aeropuerto en la base de datos[cite: 2]
    private int idAeropuerto;
    // Código IATA asignado al aeropuerto (ej. BOG, FLA)[cite: 2]
    private String iata;
    // Nombre oficial o comercial del aeropuerto[cite: 2]
    private String nombre;

    // Constructor vacío por defecto para la creación de objetos sin inicializar atributos[cite: 2]
    public Aeropuerto() {
    }

    // Método para obtener el ID del aeropuerto[cite: 2]
    public int getIdAeropuerto() {
        return idAeropuerto;
    }

    // Método para establecer o modificar el ID del aeropuerto[cite: 2]
    public void setIdAeropuerto(int idAeropuerto) {
        this.idAeropuerto = idAeropuerto;
    }

    // Método para obtener el código IATA del aeropuerto[cite: 2]
    public String getIata() {
        return iata;
    }

    // Método para establecer o modificar el código IATA del aeropuerto[cite: 2]
    public void setIata(String iata) {
        this.iata = iata;
    }

    // Método para obtener el nombre del aeropuerto[cite: 2]
    public String getNombre() {
        return nombre;
    }

    // Método para establecer o modificar el nombre del aeropuerto[cite: 2]
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    // Sobrescritura del método toString para devolver una cadena formateada con el nombre y el código IATA entre paréntesis (ej. Aeropuerto Gustavo Artunduaga (FLA)), útil para interfaces de usuario[cite: 2]
    @Override
    public String toString() {
        return nombre + " (" + iata + ")";
    }
}
