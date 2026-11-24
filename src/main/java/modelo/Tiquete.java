package modelo;

import java.math.BigDecimal;

public class Tiquete {

    // Identificador único del tiquete en la base de datos
    private int idTiquete;
    // Número o código único asignado al tiquete impreso o electrónico
    private String numeroTiquete;
    // Monto total monetario a pagar por el tiquete (utilizando BigDecimal para precisión financiera)
    private BigDecimal totalPagar;
    // Método de pago utilizado para adquirir el tiquete (ej. Efectivo, Tarjeta de crédito, Transferencia)
    private String metodoPago;
    // Identificador del vuelo asociado a este tiquete
    private int idVuelo;

    // Número de vuelo asociado (campo complementario para visualización o consultas)
    private String numeroVuelo;
    // Ciudad o aeropuerto de origen de la ruta del vuelo asociado (campo complementario)
    private String origenRuta;
    // Ciudad o aeropuerto de destino de la ruta del vuelo asociado (campo complementario)
    private String destinoRuta;

    // Constructor vacío por defecto para la creación de objetos sin inicializar atributos
    public Tiquete() {
    }

    // Método para obtener el ID del tiquete
    public int getIdTiquete() {
        return idTiquete;
    }

    // Método para establecer o modificar el ID del tiquete
    public void setIdTiquete(int idTiquete) {
        this.idTiquete = idTiquete;
    }

    // Método para obtener el número de tiquete
    public String getNumeroTiquete() {
        return numeroTiquete;
    }

    // Método para establecer o modificar el número de tiquete
    public void setNumeroTiquete(String numeroTiquete) {
        this.numeroTiquete = numeroTiquete;
    }

    // Método para obtener el total a pagar del tiquete
    public BigDecimal getTotalPagar() {
        return totalPagar;
    }

    // Método para establecer o modificar el total a pagar del tiquete
    public void setTotalPagar(BigDecimal totalPagar) {
        this.totalPagar = totalPagar;
    }

    // Método para obtener el método de pago del tiquete
    public String getMetodoPago() {
        return metodoPago;
    }

    // Método para establecer o modificar el método de pago del tiquete
    public void setMetodoPago(String metodoPago) {
        this.metodoPago = metodoPago;
    }

    // Método para obtener el ID del vuelo asociado
    public int getIdVuelo() {
        return idVuelo;
    }

    // Método para establecer o modificar el ID del vuelo asociado
    public void setIdVuelo(int idVuelo) {
        this.idVuelo = idVuelo;
    }

    // Método para obtener el número de vuelo asociado
    public String getNumeroVuelo() {
        return numeroVuelo;
    }

    // Método para establecer o modificar el número de vuelo asociado
    public void setNumeroVuelo(String numeroVuelo) {
        this.numeroVuelo = numeroVuelo;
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

    // Sobrescritura del método toString para retornar una representación formateada (ID - Número (Vuelo [número])), útil para interfaces de usuario y listas desplegables
    @Override
    public String toString() {
        return idTiquete + " - " + numeroTiquete + " (Vuelo " + numeroVuelo + ")";
    }
}
