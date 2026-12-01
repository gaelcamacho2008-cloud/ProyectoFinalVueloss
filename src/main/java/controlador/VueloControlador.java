package controlador;

import java.sql.Date;
import java.sql.SQLException;
import java.text.Normalizer;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import modelo.Auditoria;
import modelo.DuracionRuta;
import modelo.Reloj;
import modelo.Ruta;
import modelo.Vuelo;
import modelo.dao.AvionDAO;
import modelo.dao.RutaDAO;
import modelo.dao.VueloDAO;
import controlador.VueloControlador;

public class VueloControlador {

    // Instancia del DAO para gestionar las operaciones y consultas de vuelos en la base de datos
    private final VueloDAO vueloDAO = new VueloDAO();

    // Instancia del DAO para gestionar la información de los aviones asociados
    private final AvionDAO avionDAO = new AvionDAO();

    // Instancia del DAO para gestionar las rutas de los vuelos
    private final RutaDAO rutaDAO = new RutaDAO();

    /**
     * Minutos minimos entre que un avion aterriza y vuelve a despegar.
     */
    public static final int MINUTOS_ENTRE_VUELOS = 45;

    /**
     * Cuanto puede durar el vuelo por encima de la duracion de la ruta
     * (retrasos, espera).
     */
    public static final int MARGEN_MAX_SOBRE_DURACION = 180;

    /**
     * Minutos antes de la salida en que se cierra la venta de tiquetes (0 =
     * hasta la salida).
     */
    public static final int MINUTOS_CIERRE_VENTA = 0;

    private static final DateTimeFormatter FMT_MOMENTO = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    // Método para listar todos los vuelos aplicando un filtro de búsqueda textual
    public List<Vuelo> listar(String filtro) throws SQLException {
        long inicio = System.nanoTime();
        List<Vuelo> lista = vueloDAO.listar(filtro);
        Auditoria.tiempo("Listar vuelos (" + lista.size() + " registros)", inicio);
        return lista;
    }

    // Método para buscar y retornar un vuelo en específico utilizando su ID
    public Vuelo obtener(int idVuelo) throws SQLException {
        return vueloDAO.obtenerPorId(idVuelo);
    }

    // Método para listar los vuelos disponibles según origen, destino y fecha de salida
    public List<Vuelo> listarVuelosDisponibles(String origen, String destino, Date fechaSalida) throws SQLException {
        return vueloDAO.listarDisponibles(origen, destino, fechaSalida);
    }

    // Método para obtener una lista con todas las ciudades disponibles en los vuelos
    public List<String> listarCiudades() throws SQLException {
        return vueloDAO.listarCiudades();
    }

    // Método para listar los aviones en formato de mapa para componentes desplegables (combos)
    public Map<Integer, String> listarAvionesParaCombo() throws SQLException {
        return avionDAO.listarParaCombo();
    }

    // Método para listar las rutas en formato de mapa para componentes desplegables (combos)
    public Map<Integer, String> listarRutasParaCombo() throws SQLException {
        return rutaDAO.listarParaCombo();
    }

    // Método para crear un nuevo vuelo validando primero sus datos y reglas de negocio
    public int crear(String numeroVuelo, String tipoVuelo, int idRuta,
            Date fechaSalida, String horaSalida, Date fechaLlegada, String horaLlegada,
            String estado, int idAvion) throws SQLException {

        Vuelo v = construirYValidar(0, numeroVuelo, tipoVuelo, idRuta,
                fechaSalida, horaSalida, fechaLlegada, horaLlegada, estado, idAvion);

        int id = vueloDAO.insertar(v);
        Auditoria.info("Vuelo creado: id=" + id + ", número=" + numeroVuelo);
        return id;
    }

    // Método para actualizar un vuelo existente tras validar toda su información y restricciones
    public void actualizar(int idVuelo, String numeroVuelo, String tipoVuelo, int idRuta,
            Date fechaSalida, String horaSalida, Date fechaLlegada, String horaLlegada,
            String estado, int idAvion) throws SQLException {

        Vuelo v = construirYValidar(idVuelo, numeroVuelo, tipoVuelo, idRuta,
                fechaSalida, horaSalida, fechaLlegada, horaLlegada, estado, idAvion);

        vueloDAO.actualizar(v);
        Auditoria.info("Vuelo actualizado: id=" + idVuelo + ", número=" + numeroVuelo);
    }

    // Método para eliminar un vuelo de la base de datos haciendo uso de su ID
    public void eliminar(int idVuelo) throws SQLException {
        vueloDAO.eliminar(idVuelo);
        Auditoria.info("Vuelo eliminado: id=" + idVuelo);
    }

    // Método privado auxiliar que valida rigurosamente todas las reglas de negocio, disponibilidad del avión y coherencia de fechas/horarios de un vuelo
    private Vuelo construirYValidar(int idVuelo, String numeroVuelo, String tipoVuelo, int idRuta,
            Date fechaSalida, String horaSalida, Date fechaLlegada, String horaLlegada,
            String estado, int idAvion) throws SQLException {

        // Pone al dia los estados (Finalizado / En vuelo) con el reloj del sistema.
        vueloDAO.actualizarEstados();

        if (numeroVuelo == null || numeroVuelo.trim().isEmpty()) {
            throw new IllegalArgumentException("Ingrese el número de vuelo.");
        }

        if (tipoVuelo == null || tipoVuelo.trim().isEmpty()) {
            throw new IllegalArgumentException("Seleccione el tipo de vuelo.");
        }

        if (idRuta <= 0) {
            throw new IllegalArgumentException("Seleccione la ruta del vuelo.");
        }

        if (fechaSalida == null) {
            throw new IllegalArgumentException("Ingrese la fecha de salida (AAAA-MM-DD).");
        }

        if (horaSalida == null || horaSalida.trim().isEmpty()) {
            throw new IllegalArgumentException("Ingrese la hora de salida (HH:MM).");
        }

        if (fechaLlegada == null) {
            throw new IllegalArgumentException("Ingrese la fecha de llegada (AAAA-MM-DD).");
        }

        if (horaLlegada == null || horaLlegada.trim().isEmpty()) {
            throw new IllegalArgumentException("Ingrese la hora de llegada (HH:MM).");
        }

        if (estado == null || estado.trim().isEmpty()) {
            throw new IllegalArgumentException("Seleccione el estado del vuelo.");
        }

        if (idAvion <= 0) {
            throw new IllegalArgumentException("Seleccione un avión para el vuelo.");
        }

        validarAnio(fechaSalida, "salida");
        validarAnio(fechaLlegada, "llegada");

        String hSalida = normalizarHora(horaSalida, "salida");
        String hLlegada = normalizarHora(horaLlegada, "llegada");

        LocalDateTime salida = armarMomento(fechaSalida, hSalida);
        LocalDateTime llegada = armarMomento(fechaLlegada, hLlegada);

        if (!llegada.isAfter(salida)) {
            throw new IllegalArgumentException(
                    "La hora de llegada debe ser posterior a la hora de salida.");
        }

        long minutosVuelo = Duration.between(salida, llegada).toMinutes();
        if (minutosVuelo > 24 * 60) {
            throw new IllegalArgumentException(
                    "Un vuelo no puede durar más de 24 horas (este dura "
                    + DuracionRuta.formato((int) Math.min(minutosVuelo, Integer.MAX_VALUE)) + ").");
        }

        // ===== La duracion del vuelo debe ser coherente con la de la ruta =====
        Ruta ruta = rutaDAO.obtenerPorId(idRuta);
        if (ruta == null) {
            throw new IllegalArgumentException("La ruta seleccionada ya no existe.");
        }

        int minutosRuta = DuracionRuta.minutos(ruta.getDuracion());
        if (minutosRuta > 0) {
            String nombreRuta = ruta.getOrigen() + " - " + ruta.getDestino();

            if (minutosVuelo < minutosRuta) {
                throw new IllegalArgumentException(
                        "La ruta " + nombreRuta + " dura " + DuracionRuta.formato(minutosRuta)
                        + ", pero entre la salida y la llegada solo hay "
                        + DuracionRuta.formato((int) minutosVuelo) + ".\n"
                        + "La llegada debe ser como mínimo el "
                        + salida.plusMinutes(minutosRuta).format(FMT_MOMENTO) + ".");
            }

            if (minutosVuelo > minutosRuta + MARGEN_MAX_SOBRE_DURACION) {
                throw new IllegalArgumentException(
                        "La ruta " + nombreRuta + " dura " + DuracionRuta.formato(minutosRuta)
                        + ", pero entre la salida y la llegada hay "
                        + DuracionRuta.formato((int) minutosVuelo) + ".\n"
                        + "La llegada no puede pasar del "
                        + salida.plusMinutes(minutosRuta + MARGEN_MAX_SOBRE_DURACION).format(FMT_MOMENTO) + ".");
            }
        }

        // ===== El estado debe ser coherente con la fecha y hora actuales =====
        String est = estado.trim();
        boolean cancelado = "Cancelado".equalsIgnoreCase(est);
        boolean finalizado = "Finalizado".equalsIgnoreCase(est);

        LocalDateTime ahora = Reloj.ahora();
        String segunReloj = ahora.isBefore(salida) ? "Programado"
                : (ahora.isBefore(llegada) ? "En vuelo" : "Finalizado");
        String horaActual = ahora.format(FMT_MOMENTO) + " (hora de Colombia)";

        if (!cancelado) {
            if (idVuelo <= 0 && !"Programado".equals(segunReloj)) {
                throw new IllegalArgumentException(
                        "No se puede programar un vuelo cuya salida ya pasó.\n"
                        + "Salida indicada: " + salida.format(FMT_MOMENTO) + "\n"
                        + "Ahora son: " + horaActual + ".");
            }

            if (!est.equalsIgnoreCase(segunReloj)) {
                throw new IllegalArgumentException(
                        "El estado \"" + est + "\" no coincide con la fecha y hora del vuelo.\n"
                        + "Salida " + salida.format(FMT_MOMENTO) + " - llegada " + llegada.format(FMT_MOMENTO) + "\n"
                        + "Ahora son: " + horaActual + ", así que el vuelo está \"" + segunReloj + "\".");
            }
        }

        // ===== Disponibilidad y ubicacion del avion =====
        if (!cancelado && !finalizado) {
            validarAvionDisponible(idAvion, ruta, salida, llegada, idVuelo);
        }

        Vuelo v = new Vuelo();
        v.setIdVuelo(idVuelo);
        v.setNumeroVuelo(numeroVuelo.trim());
        v.setTipoVuelo(tipoVuelo.trim());
        v.setIdRuta(idRuta);
        v.setFechaSalida(fechaSalida);
        v.setHoraSalida(hSalida);
        v.setFechaLlegada(fechaLlegada);
        v.setHoraLlegada(hLlegada);
        v.setEstado(est);
        v.setIdAvion(idAvion);

        return v;
    }

    /**
     * El avion debe: (1) no tener un vuelo que se cruce, (2) tener al menos
     * MINUTOS_ENTRE_VUELOS entre vuelos, (3) estar en la ciudad de origen del
     * vuelo (donde aterrizo su vuelo anterior) y (4) poder llegar a donde sale
     * su siguiente vuelo programado.
     */
    // Método privado para validar que el avión esté libre, se encuentre en la ubicación correcta y no tenga cruces de horarios
    private void validarAvionDisponible(int idAvion, Ruta ruta, LocalDateTime salida,
            LocalDateTime llegada, int idVuelo) throws SQLException {

        Object[] cruce = vueloDAO.vueloEnConflicto(idAvion, salida, llegada, idVuelo);
        if (cruce != null) {
            throw new IllegalArgumentException(
                    "El avión seleccionado ya tiene un vuelo en ese horario:\n"
                    + descripcion(cruce) + "\n"
                    + "Quedará libre cuando aterrice (" + cruce[4] + ").");
        }

        Object[] sinMargen = vueloDAO.vueloEnConflicto(idAvion,
                salida.minusMinutes(MINUTOS_ENTRE_VUELOS),
                llegada.plusMinutes(MINUTOS_ENTRE_VUELOS), idVuelo);
        if (sinMargen != null) {
            throw new IllegalArgumentException(
                    "Entre dos vuelos del mismo avión deben pasar al menos "
                    + MINUTOS_ENTRE_VUELOS + " minutos (desembarque y preparación).\n"
                    + "Muy cerca de:\n" + descripcion(sinMargen));
        }

        Object[] anterior = vueloDAO.vueloAnterior(idAvion, salida, idVuelo);
        if (anterior != null && !mismaCiudad(anterior[1], ruta.getOrigen())) {
            throw new IllegalArgumentException(
                    "El avión estará en " + anterior[1] + " (aterriza del vuelo " + anterior[0]
                    + " el " + anterior[2] + "), pero este vuelo sale de " + ruta.getOrigen() + ".\n"
                    + "Elija otro avión o programe antes un vuelo que lo lleve a " + ruta.getOrigen() + ".");
        }

        Object[] siguiente = vueloDAO.vueloSiguiente(idAvion, llegada, idVuelo);
        if (siguiente != null && !mismaCiudad(siguiente[1], ruta.getDestino())) {
            throw new IllegalArgumentException(
                    "Este vuelo termina en " + ruta.getDestino() + ", pero el vuelo " + siguiente[0]
                    + " del mismo avión sale de " + siguiente[1] + " el " + siguiente[2] + ".\n"
                    + "Elija otro avión o ajuste esos vuelos.");
        }
    }

    // Método privado auxiliar para generar una descripción textual resumida de un vuelo en conflicto
    private String descripcion(Object[] vuelo) {
        return "Vuelo " + vuelo[0] + " (" + vuelo[1] + " - " + vuelo[2] + "), "
                + vuelo[3] + " a " + vuelo[4];
    }

    /**
     * Compara ciudades sin tildes ni mayusculas; si falta un dato no se puede
     * comparar.
     */
    // Método privado para comparar dos ciudades ignorando tildes y mayúsculas/minúsculas
    private boolean mismaCiudad(Object a, Object b) {
        if (a == null || b == null) {
            return true;
        }
        return normalizarTexto(a.toString()).equals(normalizarTexto(b.toString()));
    }

    // Método privado para normalizar texto eliminando tildes y pasando a minúsculas
    private String normalizarTexto(String t) {
        return Normalizer.normalize(t.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase();
    }

    // Método privado para validar que el año de una fecha se encuentre en un rango lógico permitido (2000 - 2100)
    private void validarAnio(Date fecha, String etiqueta) {
        int anio = fecha.toLocalDate().getYear();
        if (anio < 2000 || anio > 2100) {
            throw new IllegalArgumentException(
                    "La fecha de " + etiqueta + " tiene un año inválido (" + anio
                    + "). Use el formato AAAA-MM-DD, por ejemplo 2026-10-25.");
        }
    }

    /**
     * Acepta 8:30, 08:30, 9:00pm, 9 PM... y la guarda siempre como HH:MM (24
     * horas).
     */
    // Método privado para convertir y normalizar formatos flexibles de hora a un formato estándar de 24 horas (HH:MM)
    private String normalizarHora(String hora, String etiqueta) {
        LocalTime t = Reloj.parseHora(hora);
        if (t == null) {
            throw new IllegalArgumentException(
                    "Hora de " + etiqueta + " inválida ('" + hora + "'). "
                    + "Use HH:MM, por ejemplo 08:30, 14:05 o 9:00 pm.");
        }
        return Reloj.formatoHora(t);
    }

    // Método privado para combinar una fecha y una hora normalizada en un objeto LocalDateTime
    private LocalDateTime armarMomento(Date fecha, String horaNormalizada) {
        return fecha.toLocalDate().atTime(LocalTime.parse(horaNormalizada));
    }

    /**
     * Comprueba que se puedan vender tiquetes del vuelo: que no este cancelado
     * ni finalizado, y que no haya salido todavia.
     *
     * @throws IllegalArgumentException con el motivo, listo para mostrar
     */
    // Método público para verificar si la venta de tiquetes para un vuelo específico se encuentra abierta y disponible
    public void verificarVentaAbierta(int idVuelo) throws SQLException {

        vueloDAO.actualizarEstados();

        Vuelo v = vueloDAO.obtenerPorId(idVuelo);
        if (v == null) {
            throw new IllegalArgumentException("El vuelo seleccionado ya no existe.");
        }

        String estado = v.getEstado() == null ? "" : v.getEstado().trim();

        if ("Cancelado".equalsIgnoreCase(estado)) {
            throw new IllegalArgumentException(
                    "El vuelo " + v.getNumeroVuelo() + " fue cancelado: no se pueden vender tiquetes.");
        }

        if ("Finalizado".equalsIgnoreCase(estado)) {
            throw new IllegalArgumentException(
                    "El vuelo " + v.getNumeroVuelo() + " ya finalizó: no se pueden vender tiquetes.");
        }

        if (v.getFechaSalida() != null && v.getHoraSalida() != null) {
            LocalDateTime salida;
            try {
                salida = armarMomento(v.getFechaSalida(), normalizarHora(v.getHoraSalida(), "salida"));
            } catch (IllegalArgumentException ex) {
                return; // dato antiguo con formato raro: no se puede comparar
            }

            if (!Reloj.ahora().isBefore(salida.minusMinutes(MINUTOS_CIERRE_VENTA))) {
                throw new IllegalArgumentException(
                        "El vuelo " + v.getNumeroVuelo() + " ya salió ("
                        + salida.format(FMT_MOMENTO) + "): la venta de tiquetes está cerrada.");
            }
        }
    }

    // Método para obtener una lista de los aviones que se encuentran actualmente ocupados o asignados en vuelos activos
    public java.util.List<Object[]> avionesOcupados() throws SQLException {
        return vueloDAO.listarAvionesOcupados();
    }
}
