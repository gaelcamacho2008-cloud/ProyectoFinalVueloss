package vista;

import controlador.AerolineaControlador;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import modelo.Aerolinea;
import modelo.Avion;

/**
 * Ventana de consulta en **modo de solo lectura** orientada a los pasajeros.
 * Permite explorar las aerolíneas registradas en el sistema, visualizar su
 * información corporativa junto con su logotipo oficial, y consultar de forma
 * dinámica los aviones que cada aerolínea tiene vinculados a su flota.
 *
 * <p>
 * A diferencia del módulo de administración ({@code CrearAerolinea}), esta
 * vista omite cualquier mecanismo de escritura u operación transaccional
 * (guardar, editar, eliminar) y bloquea la edición directa en las tablas.</p>
 */
public class ConsultarAerolineas_Pasajero extends JFrame {

    private static final java.util.logging.Logger LOG = java.util.logging.Logger.getLogger(ConsultarAerolineas_Pasajero.class.getName());

    /**
     * Instancia del controlador para gestionar las consultas de aerolíneas y
     * flotas de aviones.
     */
    private final AerolineaControlador controlador = new AerolineaControlador();

    /**
     * Modelo de la tabla superior para listar las aerolíneas. Las celdas están
     * bloqueadas contra cualquier modificación manual por parte del usuario.
     */
    private final DefaultTableModel modeloAerolineas = new DefaultTableModel(
            new Object[]{"ID", "Aerolínea", "País de origen", "Aviones"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };

    /**
     * Modelo de la tabla inferior para listar los aviones vinculados a la
     * aerolínea seleccionada. Las celdas se configuran estrictamente en modo de
     * solo lectura.
     */
    private final DefaultTableModel modeloAviones = new DefaultTableModel(
            new Object[]{"ID avión", "Modelo", "Capacidad", "Estado"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };

    // Componentes gráficos y contenedores de la interfaz visual
    private JTable tblAerolineas;
    private JTable tblAviones;
    private JLabel lblLogo;
    private JLabel lblNombre;
    private JLabel lblPais;
    private JLabel lblTotalAviones;
    private JLabel lblTituloAviones;

    /**
     * Constructor principal de la clase {@code ConsultarAerolineas_Pasajero}.
     * Configura los parámetros de la ventana (título, dimensiones, cierre y
     * centrado), inicializa los componentes gráficos y ejecuta la carga inicial
     * de datos.
     */
    public ConsultarAerolineas_Pasajero() {
        setTitle("Consultar aerolíneas");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setResizable(false);

        initComponents();
        Estilo.simple(getContentPane());
        cargarAerolineas();
    }

    /**
     * Inicializa, distribuye y diseña todos los elementos visuales que componen
     * la interfaz, estructurándola mediante paneles con diferentes
     * administradores de esquema (Layouts):
     * <ul>
     * <li><b>Encabezado:</b> Contiene el título institucional y la marca de
     * agua corporativa.</li>
     * <li><b>Panel Superior:</b> Incluye el botón de retorno y una etiqueta de
     * guía para el pasajero.</li>
     * <li><b>Panel Central:</b> Agrupa la tabla de aerolíneas junto con una
     * ficha lateral de detalle (logotipo e información).</li>
     * <li><b>Panel Inferior:</b> Muestra la tabla detallada con la flota de
     * aviones correspondiente.</li>
     * </ul>
     */
    private void initComponents() {

        // ==========================================
        // 1. ENCABEZADO DE LA VENTANA
        // ==========================================
        JPanel pnlTitulo = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 10, 25));
        pnlTitulo.setBackground(new Color(27, 38, 59));

        JLabel lblTitulo = new JLabel("CONSULTAR AEROLINEAS");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitulo.setForeground(new Color(224, 225, 221));
        RecursosImagen.logoEnTitulo(lblTitulo, "Logomarca.jpeg", 55, 55);
        pnlTitulo.add(lblTitulo);

        // ==========================================
        // 2. CONTENEDOR PRINCIPAL DEL CUERPO
        // ==========================================
        JPanel pnlCuerpo = new JPanel(new BorderLayout(15, 15));
        pnlCuerpo.setBackground(new Color(224, 225, 221));
        pnlCuerpo.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        // --- Barra superior (Botón de navegación y texto orientativo) ---
        JPanel pnlSuperior = new JPanel(new BorderLayout());
        pnlSuperior.setOpaque(false);

        JButton btnVolver = new JButton("Volver");
        btnVolver.addActionListener(ev -> volver());
        pnlSuperior.add(btnVolver, BorderLayout.WEST);

        JLabel lblAyuda = new JLabel("Seleccione una aerolínea para ver los aviones que tiene a su nombre");
        lblAyuda.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        pnlSuperior.add(lblAyuda, BorderLayout.CENTER);

        pnlCuerpo.add(pnlSuperior, BorderLayout.NORTH);

        // --- Panel Central (Tabla de aerolíneas + Ficha detallada con logotipo) ---
        JPanel pnlCentro = new JPanel(new BorderLayout(15, 0));
        pnlCentro.setOpaque(false);

        // Configuración de la tabla de aerolíneas
        tblAerolineas = new JTable(modeloAerolineas);
        tblAerolineas.setRowHeight(22);
        tblAerolineas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblAerolineas.getTableHeader().setReorderingAllowed(false);

        JScrollPane scrollAerolineas = new JScrollPane(tblAerolineas);
        scrollAerolineas.setPreferredSize(new Dimension(700, 200));
        scrollAerolineas.setBorder(BorderFactory.createTitledBorder("Aerolíneas disponibles"));
        pnlCentro.add(scrollAerolineas, BorderLayout.CENTER);

        // Ficha informativa de la aerolínea (Logotipo y datos cuantitativos)
        JPanel pnlFicha = new JPanel();
        pnlFicha.setLayout(new BoxLayout(pnlFicha, BoxLayout.Y_AXIS));
        pnlFicha.setOpaque(false);
        pnlFicha.setBorder(BorderFactory.createTitledBorder("Información"));
        pnlFicha.setPreferredSize(new Dimension(300, 200));

        lblLogo = new JLabel("Seleccione una aerolínea", SwingConstants.CENTER);
        lblLogo.setBorder(BorderFactory.createLineBorder(new Color(27, 38, 59)));
        lblLogo.setPreferredSize(new Dimension(180, 120));
        lblLogo.setMaximumSize(new Dimension(300, 120));
        lblLogo.setAlignmentX(CENTER_ALIGNMENT);
        pnlFicha.add(lblLogo);

        // Panel interno con datos textuales distribuidos en rejilla
        JPanel pnlDatos = new JPanel(new GridLayout(3, 1, 0, 4));
        pnlDatos.setOpaque(false);

        lblNombre = new JLabel("Aerolínea: -");
        lblPais = new JLabel("País de origen: -");
        lblTotalAviones = new JLabel("Aviones registrados: -");

        pnlDatos.add(lblNombre);
        pnlDatos.add(lblPais);
        pnlDatos.add(lblTotalAviones);
        pnlFicha.add(pnlDatos);

        pnlCentro.add(pnlFicha, BorderLayout.EAST);
        pnlCuerpo.add(pnlCentro, BorderLayout.CENTER);

        // --- Panel Inferior (Tabla de la flota de aviones asociados) ---
        tblAviones = new JTable(modeloAviones);
        tblAviones.setRowHeight(22);
        tblAviones.getTableHeader().setReorderingAllowed(false);

        JScrollPane scrollAviones = new JScrollPane(tblAviones);
        scrollAviones.setPreferredSize(new Dimension(1000, 190));

        JPanel pnlAviones = new JPanel(new BorderLayout(0, 5));
        pnlAviones.setOpaque(false);

        lblTituloAviones = new JLabel("AVIONES DE LA AEROLINEA");
        lblTituloAviones.setFont(new Font("Segoe UI", Font.BOLD, 14));
        pnlAviones.add(lblTituloAviones, BorderLayout.NORTH);
        pnlAviones.add(scrollAviones, BorderLayout.CENTER);

        pnlCuerpo.add(pnlAviones, BorderLayout.SOUTH);

        // Incorporación final de los contenedores principales al Frame
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(pnlTitulo, BorderLayout.NORTH);
        getContentPane().add(pnlCuerpo, BorderLayout.CENTER);

        // ==========================================
        // 3. GESTIÓN DE EVENTOS (LISTENERS)
        // ==========================================
        // Evento de clic sobre la tabla de aerolíneas para disparar la actualización de la ficha y los aviones
        tblAerolineas.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                mostrarAerolineaSeleccionada();
            }
        });
    }

    /**
     * Consulta y carga en la tabla superior todas las aerolíneas registradas en
     * la base de datos, calculando de forma concurrente el número total de
     * aeronaves asociadas a cada una. Muestra una advertencia en caso de no
     * encontrar registros previos.
     */
    private void cargarAerolineas() {
        modeloAerolineas.setRowCount(0);

        try {
            List<Aerolinea> aerolineas = controlador.listar();

            for (Aerolinea a : aerolineas) {
                modeloAerolineas.addRow(new Object[]{
                    a.getIdAerolinea(),
                    a.getNombreAerolinea(),
                    a.getPaisOrigen(),
                    controlador.contarAviones(a.getIdAerolinea())
                });
            }

            if (aerolineas.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Todavía no hay aerolíneas registradas en el sistema.");
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Error al cargar aerolíneas: " + e.getMessage());
            LOG.log(java.util.logging.Level.SEVERE, "Error en cargarAerolineas", e);
        }
    }

    /**
     * Captura los datos de la aerolínea seleccionada por el usuario en la tabla
     * superior, actualiza los componentes visuales de la ficha informativa
     * (logotipo corporativo, nombre, país de origen y título dinámico) y
     * procede a invocar la carga de su flota de aviones.
     */
    private void mostrarAerolineaSeleccionada() {
        int fila = tblAerolineas.getSelectedRow();
        if (fila == -1) {
            return;
        }

        int idAerolinea = Integer.parseInt(modeloAerolineas.getValueAt(fila, 0).toString());
        String nombre = modeloAerolineas.getValueAt(fila, 1).toString();
        String pais = modeloAerolineas.getValueAt(fila, 2).toString();

        // Actualiza el contenido visual de la ficha descriptiva lateral
        lblLogo.setIcon(RecursosImagen.imagenAerolinea(nombre, 160, 110));
        lblLogo.setText("");
        lblNombre.setText("Aerolínea: " + nombre);
        lblPais.setText("País de origen: " + pais);
        lblTituloAviones.setText("AVIONES DE " + nombre.toUpperCase());

        cargarAviones(idAerolinea);
    }

    /**
     * Consulta y lista en la tabla inferior los aviones que pertenecen a la
     * aerolínea seleccionada, actualizando el contador total de aeronaves
     * registradas.
     *
     * @param idAerolinea Identificador único de la aerolínea de la cual se
     * consultará la flota.
     */
    private void cargarAviones(int idAerolinea) {
        modeloAviones.setRowCount(0);

        try {
            List<Avion> aviones = controlador.listarAvionesDeAerolinea(idAerolinea);

            for (Avion av : aviones) {
                modeloAviones.addRow(new Object[]{
                    av.getIdAvion(),
                    av.getModelo(),
                    av.getCapacidadTotal() + " pasajeros",
                    av.getEstado()
                });
            }

            lblTotalAviones.setText("Aviones registrados: " + aviones.size());

            if (aviones.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Esta aerolínea no tiene aviones registrados.");
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Error al cargar los aviones: " + e.getMessage());
            LOG.log(java.util.logging.Level.SEVERE, "Error en cargarAviones", e);
        }
    }

    /**
     * Controla la acción del botón de retorno. Cierra la ventana actual de
     * consulta y restaura la visibilidad de la pantalla anterior
     * ({@code BuscarVuelo_Pasajero}).
     */
    private void volver() {
        BuscarVuelo_Pasajero buscar = new BuscarVuelo_Pasajero();
        buscar.setVisible(true);
        buscar.setLocationRelativeTo(null);
        this.dispose();
    }

    /**
     * Método principal (main) para iniciar y ejecutar la aplicación de forma
     * independiente instanciando la ventana de consulta de aerolíneas para
     * pasajeros.
     *
     * @param args Argumentos de la línea de comandos.
     */
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new ConsultarAerolineas_Pasajero().setVisible(true));
    }
}
