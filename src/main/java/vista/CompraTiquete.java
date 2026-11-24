package vista;

import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import modelo.EquipajePasajero;
import modelo.Vuelo;

/**
 * Clase que gestiona los datos que viajan entre las diferentes pantallas
 * durante el flujo de compra de un tiquete (información del vuelo, pasajero,
 * selección de asiento, equipaje, cálculo de tarifas dinámicas y control de
 * liberación de asientos).
 */
public class CompraTiquete {

    // Identificador único del vuelo seleccionado
    public int idVuelo;

    // Identificador único del pasajero que realiza la compra
    public int idPasajero;

    // Nombre completo del pasajero
    public String nombrePasajero = "";

    // Número de documento de identificación del pasajero
    public String documento = "";

    // Identificador del asiento físico en la tabla de asientos
    public int idAsiento;

    // Identificador del asiento vinculado a ese vuelo específico en la tabla de asientos por vuelo
    public int idAsientoVuelo;

    // Código o número asignado al asiento (ej. "12A")
    public String numeroAsiento = "";

    // Clase seleccionada para el asiento (por defecto "Economica")
    public String claseAsiento = "Economica";

    // Lista de elementos de equipaje añadidos por el pasajero para este viaje
    public List<EquipajePasajero> equipajes = new ArrayList<>();

    // Bandera que indica si el proceso de pago finalizó exitosamente (el asiento ya pertenece a una reserva confirmada)
    public boolean pagado = false;

    // Bandera interna para evitar liberar el mismo asiento en más de una ocasión
    private boolean asientoLiberado = false;

    /**
     * Si el pasajero abandona el proceso de compra (haciendo clic en VOLVER o
     * cerrando la ventana) antes de realizar el pago, el asiento que había
     * apartado se libera automáticamente. Esto evita que un asiento quede
     * marcado como "fantasma" u ocupado de manera incorrecta.
     */
    public void liberarAsientoSiNoPagado() {
        // Si ya fue pagado, ya fue liberado previamente, o los identificadores no son válidos, se detiene la ejecución
        if (pagado || asientoLiberado || idAsiento <= 0 || idVuelo <= 0) {
            return;
        }
        try {
            // Invoca al controlador para liberar el asiento físico asociado al vuelo
            new controlador.AsientoVueloControlador().liberarAsiento(idVuelo, idAsiento);
            asientoLiberado = true;
        } catch (Exception ignorar) {
            // Si ocurre algún fallo, el asiento podrá ser liberado posteriormente mediante scripts de mantenimiento
        }
    }

    /**
     * Calcula el costo total acumulado del equipaje adicional seleccionado por
     * el pasajero.
     *
     * @return Costo total por concepto de equipaje.
     */
    public double costoEquipaje() {
        double t = 0;
        // Recorre cada elemento de equipaje acumulando su costo adicional correspondiente
        for (EquipajePasajero e : equipajes) {
            t += e.getCostoAdicional();
        }
        return t;
    }

    /**
     * Define el precio base del tiquete según la clase del asiento seleccionada
     * (sin aplicar ajustes por anticipación de compra).
     *
     * @return Precio base correspondiente a la clase.
     */
    public double precioBase() {
        if ("Primera".equalsIgnoreCase(claseAsiento)) {
            return 450000;
        }
        if ("Segunda".equalsIgnoreCase(claseAsiento)) {
            return 300000;
        }
        return 180000;
    }

    /**
     * Retorna el precio base del tiquete sin requerir el objeto vuelo (método
     * conservado por compatibilidad).
     *
     * @return Precio base del tiquete.
     */
    public double precioTiquete() {
        return precioBase();
    }

    /**
     * Calcula la cantidad de días que faltan entre la fecha actual y la salida
     * del vuelo (0 indica que el vuelo está programado para el día de hoy).
     *
     * @param vuelo Objeto que contiene la información del vuelo.
     * @return Número de días restantes para la salida.
     */
    public static long diasParaSalida(Vuelo vuelo) {
        // Valida que el objeto vuelo y su fecha de salida no sean nulos
        if (vuelo == null || vuelo.getFechaSalida() == null) {
            return Long.MAX_VALUE;
        }
        LocalDate salida = vuelo.getFechaSalida().toLocalDate();
        // Calcula la diferencia en días entre la fecha actual del sistema y la fecha de salida programada
        return Math.max(0, ChronoUnit.DAYS.between(modelo.Reloj.hoy(), salida));
    }

    /**
     * Determina el multiplicador de la tarifa según la cercanía de la fecha de
     * salida: entre más próximo esté el vuelo, mayor será el incremento en el
     * precio del tiquete.
     *
     * - 0 días (hoy) -> +50 % - 1 a 3 días -> +30 % - 4 a 7 días -> +15 % - 8 a
     * 14 días -> Tarifa base - 15 o más días -> -10 % (incentivo por compra
     * anticipada)
     *
     * @param dias Cantidad de días restantes para el vuelo.
     * @return Factor multiplicador de la tarifa.
     */
    public static double factorPorAnticipacion(long dias) {
        if (dias <= 0) {
            return 1.50;
        }
        if (dias <= 3) {
            return 1.30;
        }
        if (dias <= 7) {
            return 1.15;
        }
        if (dias <= 14) {
            return 1.00;
        }
        return 0.90;
    }

    /**
     * Calcula el precio final del tiquete multiplicando el precio base de la
     * clase por el factor correspondiente a la anticipación de la compra,
     * redondeando el resultado a miles.
     *
     * @param vuelo Objeto vuelo para evaluar la fecha de salida.
     * @return Precio final calculado del tiquete.
     */
    public double precioTiquete(Vuelo vuelo) {
        double factor = factorPorAnticipacion(diasParaSalida(vuelo));
        // Redondea el valor final a múltiplos de mil para mantener montos limpios y legibles
        return Math.round(precioBase() * factor / 1000.0) * 1000.0;
    }

    /**
     * Genera un texto explicativo detallando el ajuste de tarifa aplicado (útil
     * para mostrar de forma clara la información al pasajero).
     *
     * @param vuelo Objeto vuelo evaluado.
     * @return Descripción textual del ajuste tarifario.
     */
    public String descripcionTarifa(Vuelo vuelo) {
        long dias = diasParaSalida(vuelo);
        double factor = factorPorAnticipacion(dias);
        int pct = (int) Math.round((factor - 1.0) * 100);

        // Define el mensaje complementario según los días faltantes
        String cuando = dias == 0 ? "el vuelo sale hoy"
                : "faltan " + dias + (dias == 1 ? " día" : " días") + " para el vuelo";

        // Retorna la descripción formateada evaluando si hubo incremento, descuento o tarifa base
        if (pct > 0) {
            return "Tarifa +" + pct + "% (" + cuando + ")";
        }
        if (pct < 0) {
            return "Tarifa " + pct + "% por compra anticipada (" + cuando + ")";
        }
        return "Tarifa base (" + cuando + ")";
    }
}
