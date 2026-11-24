package modelo;

import java.sql.Date;

public class Reserva {

    // Identificador único de la reserva en la base de datos
    private int idReserva;
    // Fecha en la cual se efectuó o registró la reserva
    private Date fechaReserva;
    // Estado actual de la reserva (ej. Activa, Cancelada, Confirmada)
    private String estadoReserva;

    // Identificador del pasajero que realiza la reserva
    private int idPasajero;
    // Identificador del tiquete asociado a la reserva
    private int idTiquete;
    // Identificador del equipaje registrado para la reserva
    private int idEquipaje;
    // Identificador del asiento asignado en el vuelo; puede ser null en reservas antiguas o cuando aún no se ha elegido asiento
    private Integer idAsientoVuelo;   // puede ser null en reservas antiguas

    // Datos "de paso" (join) para mostrar directamente en ConsultarReservas,
    // igual que Tiquete trae numeroVuelo/origenRuta/destinoRuta.
    // Nombre completo del pasajero (obtenido mediante consulta relacional)
    private String nombrePasajero;
    // Número de documento de identificación del pasajero
    private String numeroDocumento;

    // Número del vuelo asociado a la reserva
    private String numeroVuelo;
    // Fecha programada de salida del vuelo
    private Date fechaSalida;
    // Hora programada de salida del vuelo
    private String horaSalida;
    // Ciudad o aeropuerto de origen de la ruta del vuelo
    private String origenRuta;
    // Ciudad o aeropuerto de destino de la ruta del vuelo
    private String destinoRuta;
    // Modelo de la aeronave asignada al vuelo
    private String modeloAvion;
    // Número o código del asiento seleccionado (proveniente de asiento_vuelo -> asiento); será null si no se ha asignado ningún asiento
    private String numeroAsiento;   // viene de asiento_vuelo -> asiento; null si no hay asiento asignado

    // Constructor vacío por defecto para la creación de objetos sin inicializar atributos
    public Reserva() {
    }

    // Método para obtener el ID de la reserva
    public int getIdReserva() {
        return idReserva;
    }

    // Método para establecer o modificar el ID de la reserva
    public void setIdReserva(int idReserva) {
        this.idReserva = idReserva;
    }

    // Método para obtener la fecha de la reserva
    public Date getFechaReserva() {
        return fechaReserva;
    }

    // Método para establecer o modificar la fecha de la reserva
    public void setFechaReserva(Date fechaReserva) {
        this.fechaReserva = fechaReserva;
    }

    // Método para obtener el estado actual de la reserva
    public String getEstadoReserva() {
        return estadoReserva;
    }

    // Método para establecer o modificar el estado actual de la reserva
    public void setEstadoReserva(String estadoReserva) {
        this.estadoReserva = estadoReserva;
    }

    // Método para obtener el ID del pasajero vinculado
    public int getIdPasajero() {
        return idPasajero;
    }

    // Método para establecer o modificar el ID del pasajero vinculado
    public void setIdPasajero(int idPasajero) {
        this.idPasajero = idPasajero;
    }

    // Método para obtener el ID del tiquete vinculado
    public int getIdTiquete() {
        return idTiquete;
    }

    // Método para establecer o modificar el ID del tiquete vinculado
    public void setIdTiquete(int idTiquete) {
        this.idTiquete = idTiquete;
    }

    // Método para obtener el ID del equipaje vinculado
    public int getIdEquipaje() {
        return idEquipaje;
    }

    // Método para establecer o modificar el ID del equipaje vinculado
    public void setIdEquipaje(int idEquipaje) {
        this.idEquipaje = idEquipaje;
    }

    // Método para obtener el ID del asiento de vuelo asignado
    public Integer getIdAsientoVuelo() {
        return idAsientoVuelo;
    }

    // Método para establecer o modificar el ID del asiento de vuelo asignado
    public void setIdAsientoVuelo(Integer idAsientoVuelo) {
        this.idAsientoVuelo = idAsientoVuelo;
    }

    // Método para obtener el número de asiento asignado
    public String getNumeroAsiento() {
        return numeroAsiento;
    }

    // Método para establecer o modificar el número de asiento asignado
    public void setNumeroAsiento(String numeroAsiento) {
        this.numeroAsiento = numeroAsiento;
    }

    // Método para obtener el nombre del pasajero
    public String getNombrePasajero() {
        return nombrePasajero;
    }

    // Método para establecer o modificar el nombre del pasajero
    public void setNombrePasajero(String nombrePasajero) {
        this.nombrePasajero = nombrePasajero;
    }

    // Método para obtener el número de documento del pasajero
    public String getNumeroDocumento() {
        return numeroDocumento;
    }

    // Método para establecer o modificar el número de documento del pasajero
    public void setNumeroDocumento(String numeroDocumento) {
        this.numeroDocumento = numeroDocumento;
    }

    // Método para obtener el número de vuelo asociado
    public String getNumeroVuelo() {
        return numeroVuelo;
    }

    // Método para establecer o modificar el número de vuelo asociado
    public void setNumeroVuelo(String numeroVuelo) {
        this.numeroVuelo = numeroVuelo;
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

    // Método para establecer o modificar la ciudad de destino de la ruta
    public void setDestinoRuta(String destinoRuta) {
        this.destinoRuta = destinoRuta;
    }

    // Método para obtener el modelo del avión asignado al vuelo
    public String getModeloAvion() {
        return modeloAvion;
    }

    // Método para establecer o modificar el modelo del avión asignado al vuelo
    public void setModeloAvion(String modeloAvion) {
        this.modeloAvion = modeloAvion;
    }

    // Sobrescritura del método toString para retornar una representación formateada (ID - Estado (Nombre del pasajero)), útil para interfaces gráficas y tablas
    @Override
    public String toString() {
        return idReserva + " - " + estadoReserva + " (" + nombrePasajero + ")";
    }
}
