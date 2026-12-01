package vista;

// Importación de las librerías necesarias de controladores, eventos, SQL y componentes gráficos Swing
import controlador.RutaControlador;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import modelo.Ruta;

/**
 * Ventana de administración orientada a la gestión integral de rutas (CRUD).
 * Permite al administrador registrar nuevas rutas definiendo su origen,
 * destino, duración y el aeropuerto asociado, editarlas, eliminarlas, realizar
 * búsquedas filtradas y visualizar la información en una tabla interactiva.
 *
 * @author Mrneg
 */
public class CrearRuta extends JFrame {

    private static final java.util.logging.Logger LOG = java.util.logging.Logger.getLogger(CrearRuta.class.getName());

    // Modelo de la tabla para gestionar dinámicamente las filas, columnas y datos de las rutas
    private DefaultTableModel modeloTabla = new DefaultTableModel();

    // Instancia del controlador para manejar la lógica de negocio y las peticiones a la base de datos de rutas
    private final RutaControlador controlador = new RutaControlador();

    // Variable para almacenar el identificador único de la ruta seleccionada en la tabla (-1 si no hay selección)
    private int idSeleccionado = -1;

    // Componentes gráficos y contenedores de la interfaz
    private JComboBox<String> cbxAeropuerto;
    private JTextField txtOrigen;
    private JTextField txtDestino;
    private JTextField txtDuracion;
    private JTextField txtBuscar;
    private JTable TableRuta;
    private JButton btnGuardar;
    private JButton btnEditar;
    private JButton btnEliminar;
    private JButton btnLimpiar;
    private JButton btnBuscar;
    private JButton btnVolver;

    /**
     * Constructor de la ventana {@code CrearRuta}. Inicializa los componentes,
     * establece el marco y estilo visual, aplica validaciones de entrada en los
     * campos, deshabilita la edición directa en celdas de la tabla, configura
     * las dimensiones, carga los listados iniciales y enlaza los eventos
     * (listeners).
     */
    public CrearRuta() {
        initComponents();
        Estilo.marco(getContentPane(), btnVolver);
        Validar.soloLetras(txtOrigen, txtDestino);
        TableRuta.setDefaultEditor(Object.class, null);   // Las tablas solo se modifican mediante las opciones de selección/edición explícitas

        setSize(1100, 700);
        setLocationRelativeTo(null);
        setResizable(false);

        // Define las columnas de la tabla de rutas
        modeloTabla.setColumnIdentifiers(new Object[]{"ID", "Origen", "Destino", "Duracion", "Aeropuerto"});
        TableRuta.setModel(modeloTabla);

        // Carga inicial de aeropuertos en el combo y listado general de rutas
        cargarAeropuertos();
        cargarRutas("");

        // ==========================================
        // GESTIÓN DE EVENTOS (LISTENERS)
        // ==========================================
        btnGuardar.addActionListener(ev -> guardarRuta());
        btnEditar.addActionListener(ev -> editarRuta());
        btnEliminar.addActionListener(ev -> eliminarRuta());
        btnLimpiar.addActionListener(ev -> limpiarCampos());
        btnBuscar.addActionListener(ev -> cargarRutas(txtBuscar.getText().trim()));

        // Evento de clic sobre la tabla para seleccionar una ruta y cargar sus datos en los campos de texto y combo
        TableRuta.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int fila = TableRuta.getSelectedRow();
                if (fila == -1) {
                    return;
                }

                // Captura el ID único de la ruta seleccionada en la fila
                idSeleccionado = Integer.parseInt(
                        modeloTabla.getValueAt(fila, 0).toString()
                );

                // Carga la información de la ruta en sus respectivos campos de texto
                txtOrigen.setText(modeloTabla.getValueAt(fila, 1).toString());
                txtDestino.setText(modeloTabla.getValueAt(fila, 2).toString());
                txtDuracion.setText(modeloTabla.getValueAt(fila, 3).toString());

                // Selecciona el aeropuerto correspondiente en el menú desplegable
                seleccionarAeropuertoEnCombo(modeloTabla.getValueAt(fila, 4) != null
                        ? modeloTabla.getValueAt(fila, 4).toString() : "");
            }
        });
    }

    /**
     * Consulta el listado de aeropuertos disponibles mediante el controlador y
     * puebla el componente desplegable (JComboBox) correspondiente.
     */
    private void cargarAeropuertos() {
        cbxAeropuerto.removeAllItems();

        try {
            for (modelo.Aeropuerto a : controlador.listarAeropuertos()) {
                cbxAeropuerto.addItem(a.getIdAeropuerto() + " - " + a.getNombre() + " (" + a.getIata() + ")");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Error al cargar aeropuertos: " + e.getMessage());
            LOG.log(java.util.logging.Level.SEVERE, "Error en cargarAeropuertos", e);
        }
    }

    /**
     * Consulta y lista las rutas registradas en el sistema aplicando
     * opcionalmente un filtro de búsqueda, limpiando la tabla y llenándola con
     * los registros actualizados.
     *
     * @param filtro Texto o criterio de búsqueda para filtrar las rutas.
     */
    private void cargarRutas(String filtro) {
        modeloTabla.setRowCount(0);

        try {
            List<Ruta> rutas = controlador.listar(filtro);

            for (Ruta r : rutas) {
                modeloTabla.addRow(new Object[]{
                    r.getIdRuta(),
                    r.getOrigen(),
                    r.getDestino(),
                    r.getDuracion(),
                    r.getNombreAeropuerto()
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Error al cargar rutas: " + e.getMessage());
            LOG.log(java.util.logging.Level.SEVERE, "Error en cargarRutas", e);
        }
    }

    /**
     * Extrae y retorna el identificador único del aeropuerto seleccionado
     * actualmente en el JComboBox.
     *
     * @return ID del aeropuerto seleccionado, o -1 si ocurre un error o no hay
     * selección.
     */
    private int idAeropuertoSeleccionado() {
        try {
            return Integer.parseInt(
                    cbxAeropuerto.getSelectedItem().toString().split(" - ")[0]);
        } catch (Exception e) {
            return -1;
        }
    }

    /**
     * Busca y selecciona automáticamente en el JComboBox el elemento que
     * coincida con el nombre del aeropuerto indicado.
     *
     * @param nombreAeropuerto Nombre del aeropuerto a buscar y seleccionar.
     */
    private void seleccionarAeropuertoEnCombo(String nombreAeropuerto) {
        if (nombreAeropuerto.isEmpty()) {
            return;
        }

        for (int i = 0; i < cbxAeropuerto.getItemCount(); i++) {
            if (cbxAeropuerto.getItemAt(i).contains(nombreAeropuerto)) {
                cbxAeropuerto.setSelectedIndex(i);
                return;
            }
        }
    }

    /**
     * Captura la información de los campos de texto y del selector, valida los
     * datos y solicita al controlador el registro de una nueva ruta en el
     * sistema. Limpia los campos y actualiza la tabla si es exitoso.
     */
    private void guardarRuta() {
        try {
            controlador.crear(txtOrigen.getText().trim(),
                    txtDestino.getText().trim(),
                    txtDuracion.getText().trim(),
                    idAeropuertoSeleccionado());

            JOptionPane.showMessageDialog(this, "Ruta guardada correctamente");

            limpiarCampos();
            cargarRutas("");

        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Error al guardar ruta: " + e.getMessage());
            LOG.log(java.util.logging.Level.SEVERE, "Error en guardarRuta", e);
        }
    }

    /**
     * Valida que se haya seleccionado previamente una ruta de la tabla y
     * actualiza sus datos en el sistema utilizando la información modificada en
     * los campos de texto y selección.
     */
    private void editarRuta() {
        if (idSeleccionado == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una ruta de la tabla");
            return;
        }

        try {
            controlador.actualizar(idSeleccionado,
                    txtOrigen.getText().trim(),
                    txtDestino.getText().trim(),
                    txtDuracion.getText().trim(),
                    idAeropuertoSeleccionado());

            JOptionPane.showMessageDialog(this, "Ruta actualizada correctamente");

            limpiarCampos();
            cargarRutas("");

        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Error al editar ruta: " + e.getMessage());
            LOG.log(java.util.logging.Level.SEVERE, "Error en editarRuta", e);
        }
    }

    /**
     * Solicita confirmación al usuario y procede a eliminar del sistema la ruta
     * seleccionada, previa validación de que no posea vuelos asociados.
     */
    private void eliminarRuta() {
        if (idSeleccionado == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una ruta de la tabla");
            return;
        }

        int confirmar = JOptionPane.showConfirmDialog(this,
                "¿Está seguro de eliminar esta ruta?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION);

        if (confirmar != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            controlador.eliminar(idSeleccionado);

            JOptionPane.showMessageDialog(this, "Ruta eliminado correctamente");

            limpiarCampos();
            cargarRutas("");

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Error al eliminar ruta. Verifique que no tenga vuelos asociados.\n"
                    + e.getMessage());
            LOG.log(java.util.logging.Level.SEVERE, "Error en eliminarRuta", e);
        }
    }

    /**
     * Restablece todos los campos de texto a vacíos, reinicia el desplegable de
     * aeropuertos y la variable de ID seleccionado (-1), limpia el campo de
     * búsqueda y quita la selección activa de la tabla.
     */
    private void limpiarCampos() {
        idSeleccionado = -1;
        txtOrigen.setText("");
        txtDestino.setText("");
        txtDuracion.setText("");
        if (cbxAeropuerto.getItemCount() > 0) {
            cbxAeropuerto.setSelectedIndex(0);
        }
        txtBuscar.setText("");
        TableRuta.clearSelection();
    }

    /**
     * Inicializa, diseña y distribuye todos los componentes gráficos que
     * componen la interfaz de la ventana (panel de título, barra de navegación,
     * formulario de datos, botones de acción, sección de búsqueda y tabla de
     * registros).
     */
    private void initComponents() {
        // Creación y estilización del título principal de la ventana
        JLabel lblTitulo = new JLabel("CREAR RUTA");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitulo.setForeground(new Color(224, 225, 221));
        JPanel panelTitulo = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 25));

        panelTitulo.setBackground(new Color(27, 38, 59));

        // Incorpora el logotipo institucional junto al texto del título
        RecursosImagen.logoEnTitulo(lblTitulo, "Logomarca.jpeg", 55, 55);

        panelTitulo.add(lblTitulo);

        // Etiquetas descriptivas para los campos del formulario
        JLabel lblOrigen = new JLabel("Origen:");
        JLabel lblDestino = new JLabel("Destino:");
        JLabel lblDuracion = new JLabel("Duracion:");
        JLabel lblAeropuerto = new JLabel("Aeropuerto:");

        // Campos de texto y selector desplegable para la captura de datos de la ruta
        txtOrigen = new JTextField(20);
        txtDestino = new JTextField(20);
        txtDuracion = new JTextField(20);
        cbxAeropuerto = new JComboBox<>();
        cbxAeropuerto.setPreferredSize(new java.awt.Dimension(230, 30));

        // Inicialización de los botones de control de datos y navegación
        btnGuardar = new JButton("GUARDAR");
        btnEditar = new JButton("EDITAR");
        btnEliminar = new JButton("ELIMINAR");
        btnLimpiar = new JButton("LIMPIAR");
        btnVolver = new JButton("Volver");
        btnBuscar = new JButton("BUSCAR");
        txtBuscar = new JTextField(15);

        // Contenedor lateral izquierdo para albergar el botón de retorno ("Volver")
        JPanel barraVolver = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 4));
        barraVolver.setBackground(new Color(224, 225, 221));
        barraVolver.add(btnVolver);

        // Panel de formulario organizado mediante GridBagLayout para alinear las etiquetas y campos
        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBackground(new Color(224, 225, 221));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(10, 10, 10, 10);
        g.anchor = GridBagConstraints.WEST;

        // Fila 0: Posicionamiento de la etiqueta y campo de texto de Origen en la grilla
        g.gridx = 0; // Columna 0: Etiqueta "Origen:"
        g.gridy = 0; // Fila 0
        formulario.add(lblOrigen, g);
        g.gridx = 1; // Columna 1: Campo de texto de Origen
        g.gridy = 0; // Fila 0
        formulario.add(txtOrigen, g);

        // Fila 1: Posicionamiento de la etiqueta y campo de texto de Destino en la grilla
        g.gridx = 0; // Columna 0: Etiqueta "Destino:"
        g.gridy = 1; // Fila 1
        formulario.add(lblDestino, g);
        g.gridx = 1; // Columna 1: Campo de texto de Destino
        g.gridy = 1; // Fila 1
        formulario.add(txtDestino, g);

        // Fila 2: Posicionamiento de la etiqueta y campo de texto de Duración en la grilla
        g.gridx = 0; // Columna 0: Etiqueta "Duracion:"
        g.gridy = 2; // Fila 2
        formulario.add(lblDuracion, g);
        g.gridx = 1; // Columna 1: Campo de texto de Duración
        g.gridy = 2; // Fila 2
        formulario.add(txtDuracion, g);

        // Fila 3: Posicionamiento de la etiqueta y combo de Aeropuerto en la grilla
        g.gridx = 0; // Columna 0: Etiqueta "Aeropuerto:"
        g.gridy = 3; // Fila 3
        formulario.add(lblAeropuerto, g);
        g.gridx = 1; // Columna 1: Componente JComboBox de aeropuertos
        g.gridy = 3; // Fila 3
        formulario.add(cbxAeropuerto, g);

        // Panel inferior para agrupar horizontalmente los botones de acción principal (Guardar, Editar, Eliminar, Limpiar)
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        botones.setBackground(new Color(224, 225, 221));
        botones.add(btnGuardar);
        botones.add(btnEditar);
        botones.add(btnEliminar);
        botones.add(btnLimpiar);

        // Panel de búsqueda para filtrar registros en tiempo real mediante texto y botón
        JPanel buscar = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buscar.setBackground(new Color(224, 225, 221));
        buscar.add(new JLabel("Buscar:"));
        buscar.add(txtBuscar);
        buscar.add(btnBuscar);

        // Configuración de la tabla visual de rutas y su respectivo contenedor con scroll
        TableRuta = new JTable();
        JScrollPane scroll = new JScrollPane(TableRuta);
        scroll.setPreferredSize(new java.awt.Dimension(800, 180));

        // Panel principal central contenedor que organiza verticalmente el formulario, botones, búsqueda y tabla
        JPanel contenido = new JPanel(new GridBagLayout());
        contenido.setBackground(new Color(224, 225, 221));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(10, 10, 10, 10);

        c.gridx = 0;
        c.gridy = 0; // Posición inicial (Fila 0): Panel del formulario de datos
        contenido.add(formulario, c);

        c.gridy = 1; // Posición Fila 1: Panel de botones de acción
        contenido.add(botones, c);

        c.gridy = 2; // Posición Fila 2: Panel de la barra de búsqueda
        contenido.add(buscar, c);

        c.gridy = 3; // Posición Fila 3: Componente de tabla con scroll para las rutas registradas
        contenido.add(scroll, c);

        // Enlace del evento de acción para el botón de retorno
        btnVolver.addActionListener(ev -> volver());

        // Estructura y distribución general de la ventana utilizando BorderLayout
        setLayout(new BorderLayout());
        add(panelTitulo, BorderLayout.NORTH);
        add(barraVolver, BorderLayout.WEST);
        add(contenido, BorderLayout.CENTER);
    }

    /**
     * Maneja el evento del botón Volver, cerrando la ventana actual de gestión
     * de rutas y regresando al panel principal del administrador.
     */
    private void volver() {
        Administrador panel = new Administrador();
        panel.setVisible(true);
        panel.setLocationRelativeTo(null);
        this.dispose();
    }

    /**
     * Método principal (main) para iniciar y ejecutar la aplicación de forma
     * independiente instanciando y mostrando la ventana de creación y gestión
     * de rutas.
     *
     * @param args Argumentos de la línea de comandos.
     */
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new CrearRuta().setVisible(true));
    }
}
