package modelo;

import java.sql.Date;

public class Pasajero {

    // Identificador único del pasajero en la base de datos
    private int idPasajero;
    // Nombre completo y apellidos del pasajero
    private String nombreCompleto;
    // Tipo de documento de identidad del pasajero (ej. CC, Pasaporte, CE)
    private String tipoDocumento;
    // Número del documento de identidad del pasajero
    private String numeroDocumento;
    // Fecha de nacimiento del pasajero
    private Date fechaNacimiento;
    // Número de teléfono de contacto del pasajero
    private String telefono;
    // Dirección de correo electrónico de contacto del pasajero
    private String correo;

    // Constructor vacío por defecto para la creación de objetos sin inicializar atributos
    public Pasajero() {
    }

    // Método para obtener el ID del pasajero
    public int getIdPasajero() {
        return idPasajero;
    }

    // Método para establecer o modificar el ID del pasajero
    public void setIdPasajero(int idPasajero) {
        this.idPasajero = idPasajero;
    }

    // Método para obtener el nombre completo del pasajero
    public String getNombreCompleto() {
        return nombreCompleto;
    }

    // Método para establecer o modificar el nombre completo del pasajero
    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    // Método para obtener el tipo de documento del pasajero
    public String getTipoDocumento() {
        return tipoDocumento;
    }

    // Método para establecer o modificar el tipo de documento del pasajero
    public void setTipoDocumento(String tipoDocumento) {
        this.tipoDocumento = tipoDocumento;
    }

    // Método para obtener el número de documento del pasajero
    public String getNumeroDocumento() {
        return numeroDocumento;
    }

    // Método para establecer o modificar el número de documento del pasajero
    public void setNumeroDocumento(String numeroDocumento) {
        this.numeroDocumento = numeroDocumento;
    }

    // Método para obtener la fecha de nacimiento del pasajero
    public Date getFechaNacimiento() {
        return fechaNacimiento;
    }

    // Método para establecer o modificar la fecha de nacimiento del pasajero
    public void setFechaNacimiento(Date fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    // Método para obtener el teléfono del pasajero
    public String getTelefono() {
        return telefono;
    }

    // Método para establecer o modificar el teléfono del pasajero
    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    // Método para obtener el correo electrónico del pasajero
    public String getCorreo() {
        return correo;
    }

    // Método para establecer o modificar el correo electrónico del pasajero
    public void setCorreo(String correo) {
        this.correo = correo;
    }
}
