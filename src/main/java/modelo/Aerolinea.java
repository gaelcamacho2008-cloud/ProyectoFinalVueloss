package modelo;

public class Aerolinea {

    // Identificador único de la aerolínea en la base de datos
    private int idAerolinea;
    // Nombre comercial o denominación de la aerolínea
    private String nombreAerolinea;
    // País de origen o procedencia de la aerolínea
    private String paisOrigen;

    // Constructor vacío por defecto para instanciar la clase sin inicializar atributos
    public Aerolinea() {
    }

    // Constructor sobrecargado para inicializar el objeto con el ID y el nombre de la aerolínea
    public Aerolinea(int idAerolinea, String nombreAerolinea) {
        this.idAerolinea = idAerolinea;
        this.nombreAerolinea = nombreAerolinea;
    }

    // Constructor completo para inicializar todos los atributos de la aerolínea (ID, nombre y país de origen)
    public Aerolinea(int idAerolinea, String nombreAerolinea, String paisOrigen) {
        this.idAerolinea = idAerolinea;
        this.nombreAerolinea = nombreAerolinea;
        this.paisOrigen = paisOrigen;
    }

    // Método para obtener el ID de la aerolínea
    public int getIdAerolinea() {
        return idAerolinea;
    }

    // Método para establecer o modificar el ID de la aerolínea
    public void setIdAerolinea(int idAerolinea) {
        this.idAerolinea = idAerolinea;
    }

    // Método para obtener el nombre de la aerolínea
    public String getNombreAerolinea() {
        return nombreAerolinea;
    }

    // Método para establecer o modificar el nombre de la aerolínea
    public void setNombreAerolinea(String nombreAerolinea) {
        this.nombreAerolinea = nombreAerolinea;
    }

    // Método para obtener el país de origen de la aerolínea
    public String getPaisOrigen() {
        return paisOrigen;
    }

    // Método para establecer o modificar el país de origen de la aerolínea
    public void setPaisOrigen(String paisOrigen) {
        this.paisOrigen = paisOrigen;
    }

    // Sobrescritura del método toString para retornar una representación formateada (ID - Nombre), útil para componentes visuales o listas desplegables
    @Override
    public String toString() {
        return idAerolinea + " - " + nombreAerolinea;
    }
}
