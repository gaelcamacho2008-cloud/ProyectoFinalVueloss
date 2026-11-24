package modelo;

import java.sql.Date;

public class Vuelo {

    // Identificador único del vuelo en la base de datos
    private int idVuelo;
    // Número o código de identificación asignado al vuelo (ej. AV-123)
    private String numeroVuelo;
    // Tipo de vuelo (ej. Nacional, Internacional)
    private String tipoVuelo;
    // Fecha programada para la salida del vuelo
    private Date fechaSalida;
    // Hora programada para la salida del vuelo (formato HH:MM)
    private String horaSalida;
    // Fecha programada para la llegada del vuelo
    private Date fechaLlegada;
    // Hora programada para la llegada del vuelo (formato HH:MM)
    private String horaLlegada;
    // Estado operativo actual del vuelo (ej. Programado, En vuelo, Finalizado, Cancelado)
    private String estado;
    // Identificador de la ruta asociada a este vuelo
    private int idRuta;
    // Identificador del avión asignado a este vuelo
    private int idAvion;

    // Ciudad o aeropuerto de origen de la ruta asociada (campo complementario para visualización)
    private String origenRuta;
    // Ciudad o aeropuerto de destino de la ruta asociada (campo complementario para visualización)
    private String destinoRuta;

    // Modelo del avión asignado al vuelo (campo complementario para visualización)
    private String modeloAvion;

    // Constructor vacío por defecto para la creación de objetos sin inicializar atributos
    public Vuelo() {
    }

    // Método para obtener el ID del vuelo
    public int getIdVuelo() {
        return idVuelo;
    }

    // Método para establecer o modificar el ID del vuelo
    public void setIdVuelo(int idVuelo) {
        this.idVuelo = idVuelo;
    }

    // Método para obtener el número de vuelo
    public String getNumeroVuelo() {
        return numeroVuelo;
    }

    // Método para establecer o modificar el número de vuelo
    public void setNumeroVuelo(String numeroVuelo) {
        this.numeroVuelo = numeroVuelo;
    }

    // Método para obtener el tipo de vuelo
    public String getTipoVuelo() {
        return tipoVuelo;
    }

    // Método para establecer o modificar el tipo de vuelo
    public void setTipoVuelo(String tipoVuelo) {
        this.tipoVuelo = tipoVuelo;
    }

    // Método para obtener la fecha de salida del vuelo
    public Date getFechaSalida() {
        return fechaSalida;
    }

    // Método para establecer o modificar la fecha de salida del vuelo
    public void setFechaSalida(Date fechaSalida) {
        this.fechaSalida = fechaSalida;
    }

    // Método para obtener la hora de salida del vuelo
    public String getHoraSalida() {
        return horaSalida;
    }

    // Método para establecer o modificar la hora de salida del vuelo
    public void setHoraSalida(String horaSalida) {
        this.horaSalida = horaSalida;
    }

    // Método para obtener la fecha de llegada del vuelo
    public Date getFechaLlegada() {
        return fechaLlegada;
    }

    // Método para establecer o modificar la fecha de llegada del vuelo
    public void setFechaLlegada(Date fechaLlegada) {
        this.fechaLlegada = fechaLlegada;
    }

    // Método para obtener la hora de llegada del vuelo
    public String getHoraLlegada() {
        return horaLlegada;
    }

    // Método para establecer o modificar la hora de llegada del vuelo
    public void setHoraLlegada(String horaLlegada) {
        this.horaLlegada = horaLlegada;
    }

    // Método para obtener el estado actual del vuelo
    public String getEstado() {
        return estado;
    }

    // Método para establecer o modificar el estado actual del vuelo
    public void setEstado(String estado) {
        this.estado = estado;
    }

    // Método para obtener el ID de la ruta asociada
    public int getIdRuta() {
        return idRuta;
    }

    // Método para establecer o modificar el ID de la ruta asociada
    public void setIdRuta(int idRuta) {
        this.idRuta = idRuta;
    }

    // Método para obtener el ID del avión asignado
    public int getIdAvion() {
        return idAvion;
    }

    // Método para establecer o modificar el ID del avión asignado
    public void setIdAvion(int idAvion) {
        this.idAvion = idAvion;
    }

    // Método para obtener la ciudad de origen de la ruta
    public String getOrigenRuta() {
        return origenRuta;
    }

    // Método para establecer o modificar la ciudad de origen de la ruta
    public void setOrigenRuta(String origenRuta) {
        this.origenRuta = origenRuta;
    }

    // Método para obtener la ciudad de destino de la ruta
    public String getDestinoRuta() {
        return destinoRuta;
    }

    // Método para obtener el modelo del avión asignado
    public String getModeloAvion() {
        return modeloAvion;
    }

    // Método para establecer o modificar el modelo del avión asignado
    public void setModeloAvion(String modeloAvion) {
        this.modeloAvion = modeloAvion;
    }

    // Método para establecer o modificar la ciudad de destino de la ruta
    public void setDestinoRuta(String destinoRuta) {
        this.destinoRuta = destinoRuta;
    }

    // Sobrescritura del método toString para retornar una representación formateada del vuelo (ID - Número (Origen -> Destino)), útil para interfaces gráficas y listas desplegables
    @Override
    public String toString() {
        return idVuelo + " - " + numeroVuelo + " (" + origenRuta + " -> " + destinoRuta + ")";
    }
}
