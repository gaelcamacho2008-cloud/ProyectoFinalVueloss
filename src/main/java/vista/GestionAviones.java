package vista;

import controlador.AvionControlador;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import modelo.SeccionCabina;

/**
 * Pantalla de GESTIÓN de aviones ya existentes: mismo estilo visual que
 * CrearAvion (formulario con hasta 3 clases de cabina + vista previa de la
 * cabina agrupada en "Primera y Segunda Clase" / "Clase Económica"), pero
 * agrega selección de un avión ya guardado para EDITARLO o ELIMINARLO.
 *
 *   - Primera:  pocos asientos, grandes             (opcional)
 *   - Segunda:  mas asientos que primera, medianos   (opcional)
 *   - Economica: muchos asientos, pequeños           (siempre incluida)
 */
public class GestionAviones extends JFrame {

    private static final java.util.logging.Logger LOG = java.util.logging.Logger.getLogger(GestionAviones.class.getName());

    // =====================================================
    // CONTROLADOR
    // =====================================================

    private final AvionControlador controlador = new AvionControlador();

    // =====================================================
    // NOMBRES DE CLASE (se guardan tal cual en la BD)
    // =====================================================

    private static final String CLASE_PRIMERA = "Primera";
    private static final String CLASE_SEGUNDA = "Segunda";
    private static final String CLASE_ECONOMICA = "Economica";

    // =====================================================
    // COMPONENTES - DATOS GENERALES
    // =====================================================

    private JTextField txtModelo;
    private JTextField txtCapacidad;
    private JTextField txtEstado;

    private JComboBox<String> cmbAerolineas;
    private JComboBox<String> cmbAviones;

    private JButton btnGuardar;
    private JButton btnEditar;
    private JButton btnEliminar;
    private JButton btnConfigurar;
    private JButton btnVolver;

    private JPanel pnlCabina;

    /** Id del avión actualmente cargado en el formulario (null = ninguno seleccionado). */
    private Integer idAvionSeleccionado = null;

    // =====================================================
    // COMPONENTES - PRIMERA CLASE
    // =====================================================

    private JCheckBox chkPrimera;
    private JTextField txtFilasPrimera;
    private JTextField txtDistribPrimera;

    // =====================================================
    // COMPONENTES - SEGUNDA CLASE
    // =====================================================

    private JCheckBox chkSegunda;
    private JTextField txtFilasSegunda;
    private JTextField txtDistribSegunda;

    // =====================================================
    // COMPONENTES - ECONOMICA (siempre incluida)
    // =====================================================

    private JTextField txtFilasEconomica;
    private JTextField txtDistribEconomica;

    // =====================================================
    // CONSTRUCTOR
    // =====================================================

    public GestionAviones() {

        iniciarVentana();
        Validar.soloLetras(txtEstado);
        Validar.soloLetrasYGuion(txtDistribPrimera, txtDistribSegunda, txtDistribEconomica);

        cargarAerolineas();

        cargarAviones();

        // Valores de ejemplo al abrir la ventana, para que se vea
        // la cabina completa de una vez (el usuario los puede cambiar).
        chkPrimera.setSelected(true);
        txtFilasPrimera.setText("3");
        txtDistribPrimera.setText("A-B");

        chkSegunda.setSelected(true);
        txtFilasSegunda.setText("5");
        txtDistribSegunda.setText("AB-CD");

        txtFilasEconomica.setText("20");
        txtDistribEconomica.setText("ABC-DEF");

        actualizarEstadoCampos();

        cambiarConfiguracion();
    }

    // =====================================================
    // CONFIGURAR VENTANA
    // =====================================================

    private void iniciarVentana() {

        setTitle("Gestión de aviones");
        setSize(1200, 750);
        setLocationRelativeTo(null);
        Estilo.estilizar(getContentPane());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // =================================================
        // PANEL IZQUIERDO (con scroll, porque hay varios campos)
        // =================================================

        JPanel pnlDatos = new JPanel();
        pnlDatos.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        pnlDatos.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;

        // ---- Título ----
        JLabel titulo = new JLabel("GESTIÓN DE AVIONES");
        titulo.setFont(new Font("Arial", Font.BOLD, 20));
        gbc.gridwidth = 2;
        pnlDatos.add(titulo, gbc);
        RecursosImagen.logoEnTitulo(titulo, "Logomarca.jpeg", 50, 50);

        // ---- Volver ----
        btnVolver = new JButton("← Volver");
        gbc.gridy++;
        pnlDatos.add(btnVolver, gbc);
        btnVolver.addActionListener(e -> volver());

        // ---- Aviones existentes ----
        gbc.gridy++;
        pnlDatos.add(new JLabel("Avión a editar / eliminar:"), gbc);

        cmbAviones = new JComboBox<>();
        gbc.gridy++;
        pnlDatos.add(cmbAviones, gbc);
        cmbAviones.addActionListener(e -> seleccionarAvion());

        // ---- Aerolínea ----
        gbc.gridwidth = 1;
        gbc.gridy++;
        gbc.gridx = 0;
        pnlDatos.add(new JLabel("Aerolínea:"), gbc);
        cmbAerolineas = new JComboBox<>();
        gbc.gridx = 1;
        pnlDatos.add(cmbAerolineas, gbc);

        // ---- Modelo ----
        gbc.gridy++;
        gbc.gridx = 0;
        pnlDatos.add(new JLabel("Modelo:"), gbc);
        txtModelo = new JTextField();
        gbc.gridx = 1;
        pnlDatos.add(txtModelo, gbc);

        // ---- Capacidad (solo lectura, se calcula sola) ----
        gbc.gridy++;
        gbc.gridx = 0;
        pnlDatos.add(new JLabel("Capacidad total:"), gbc);
        txtCapacidad = new JTextField();
        txtCapacidad.setEditable(false);
        gbc.gridx = 1;
        pnlDatos.add(txtCapacidad, gbc);

        // ---- Estado ----
        gbc.gridy++;
        gbc.gridx = 0;
        pnlDatos.add(new JLabel("Estado:"), gbc);
        txtEstado = new JTextField();
        gbc.gridx = 1;
        pnlDatos.add(txtEstado, gbc);

        // =================================================
        // SECCIÓN: PRIMERA CLASE
        // =================================================

        gbc.gridy++;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        JLabel lblPrimera = new JLabel("PRIMERA CLASE (asientos grandes, pocos)");
        lblPrimera.setFont(new Font("Arial", Font.BOLD, 12));
        lblPrimera.setForeground(new Color(27, 38, 59));
        pnlDatos.add(lblPrimera, gbc);

        chkPrimera = new JCheckBox("Incluir primera clase");
        gbc.gridy++;
        pnlDatos.add(chkPrimera, gbc);
        chkPrimera.addActionListener(e -> actualizarEstadoCampos());

        gbc.gridwidth = 1;
        gbc.gridy++;
        gbc.gridx = 0;
        pnlDatos.add(new JLabel("Filas:"), gbc);
        txtFilasPrimera = new JTextField();
        gbc.gridx = 1;
        pnlDatos.add(txtFilasPrimera, gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        pnlDatos.add(new JLabel("Distribución:"), gbc);
        txtDistribPrimera = new JTextField();
        txtDistribPrimera.setToolTipText("Ejemplo: A-B (2 asientos por fila, uno a cada lado del pasillo)");
        gbc.gridx = 1;
        pnlDatos.add(txtDistribPrimera, gbc);

        // =================================================
        // SECCIÓN: SEGUNDA CLASE
        // =================================================

        gbc.gridy++;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        JLabel lblSegunda = new JLabel("SEGUNDA CLASE (asientos medianos)");
        lblSegunda.setFont(new Font("Arial", Font.BOLD, 12));
        lblSegunda.setForeground(new Color(65, 90, 119));
        pnlDatos.add(lblSegunda, gbc);

        chkSegunda = new JCheckBox("Incluir segunda clase");
        gbc.gridy++;
        pnlDatos.add(chkSegunda, gbc);
        chkSegunda.addActionListener(e -> actualizarEstadoCampos());

        gbc.gridwidth = 1;
        gbc.gridy++;
        gbc.gridx = 0;
        pnlDatos.add(new JLabel("Filas:"), gbc);
        txtFilasSegunda = new JTextField();
        gbc.gridx = 1;
        pnlDatos.add(txtFilasSegunda, gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        pnlDatos.add(new JLabel("Distribución:"), gbc);
        txtDistribSegunda = new JTextField();
        txtDistribSegunda.setToolTipText("Ejemplo: AB-CD (4 asientos por fila)");
        gbc.gridx = 1;
        pnlDatos.add(txtDistribSegunda, gbc);

        // =================================================
        // SECCIÓN: ECONÓMICA (siempre incluida)
        // =================================================

        gbc.gridy++;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        JLabel lblEconomica = new JLabel("ECONÓMICA (asientos pequeños, muchos)");
        lblEconomica.setFont(new Font("Arial", Font.BOLD, 12));
        lblEconomica.setForeground(new Color(13, 27, 42));
        pnlDatos.add(lblEconomica, gbc);

        gbc.gridwidth = 1;
        gbc.gridy++;
        gbc.gridx = 0;
        pnlDatos.add(new JLabel("Filas:"), gbc);
        txtFilasEconomica = new JTextField();
        gbc.gridx = 1;
        pnlDatos.add(txtFilasEconomica, gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        pnlDatos.add(new JLabel("Distribución:"), gbc);
        txtDistribEconomica = new JTextField();
        txtDistribEconomica.setToolTipText("Ejemplo: ABC-DEF (6 asientos por fila)");
        gbc.gridx = 1;
        pnlDatos.add(txtDistribEconomica, gbc);

        // =================================================
        // BOTONES
        // =================================================

        btnConfigurar = new JButton("GENERAR VISTA PREVIA");
        gbc.gridy++;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        pnlDatos.add(btnConfigurar, gbc);
        btnConfigurar.addActionListener(e -> cambiarConfiguracion());

        // Guardar (crea uno nuevo), Editar y Eliminar (actúan sobre el
        // avión seleccionado en el combo), uno al lado del otro.
        JPanel pnlBotonesCrud = new JPanel(new java.awt.GridLayout(1, 3, 5, 0));

        btnGuardar = new JButton("GUARDAR");
        btnGuardar.setToolTipText("Crea un avión nuevo con los datos del formulario");
        pnlBotonesCrud.add(btnGuardar);
        btnGuardar.addActionListener(e -> guardarAvion());

        btnEditar = new JButton("EDITAR");
        btnEditar.setToolTipText("Actualiza el avión seleccionado arriba con los datos del formulario");
        pnlBotonesCrud.add(btnEditar);
        btnEditar.addActionListener(e -> editarAvion());

        btnEliminar = new JButton("ELIMINAR");
        btnEliminar.setToolTipText("Elimina el avión seleccionado arriba");
        pnlBotonesCrud.add(btnEliminar);
        btnEliminar.addActionListener(e -> eliminarAvion());

        gbc.gridy++;
        pnlDatos.add(pnlBotonesCrud, gbc);

        JScrollPane scrollDatos = new JScrollPane(pnlDatos);
        scrollDatos.setPreferredSize(new Dimension(340, 700));
        scrollDatos.setBorder(BorderFactory.createEmptyBorder());
        add(scrollDatos, BorderLayout.WEST);

        // =================================================
        // PANEL CABINA
        // =================================================

        pnlCabina = new JPanel();
        pnlCabina.setLayout(new GridBagLayout());

        JScrollPane scrollCabina = new JScrollPane(pnlCabina);
        add(scrollCabina, BorderLayout.CENTER);
    }

    // =====================================================
    // HABILITAR / DESHABILITAR CAMPOS SEGÚN CHECKBOXES
    // =====================================================

    private void actualizarEstadoCampos() {
        txtFilasPrimera.setEnabled(chkPrimera.isSelected());
        txtDistribPrimera.setEnabled(chkPrimera.isSelected());

        txtFilasSegunda.setEnabled(chkSegunda.isSelected());
        txtDistribSegunda.setEnabled(chkSegunda.isSelected());
    }

    // =====================================================
    // CARGAR AEROLÍNEAS
    // =====================================================

    private void cargarAerolineas() {

        cmbAerolineas.removeAllItems();

        try {
            controlador.listarAerolineas().forEach(a -> cmbAerolineas.addItem(a.toString()));

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error cargando aerolíneas:\n" + e.getMessage());
        }
    }

    // =====================================================
    // CARGAR AVIONES
    // =====================================================

    private void cargarAviones() {

        cmbAviones.removeAllItems();

        try {
            Map<Integer, String> aviones = controlador.listarAvionesParaCombo();

            for (Map.Entry<Integer, String> entry : aviones.entrySet()) {
                cmbAviones.addItem(entry.getKey() + " - " + entry.getValue());
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error cargando aviones:\n" + e.getMessage());
        }
    }

    // =====================================================
    // LEER LAS SECCIONES DESDE LOS CAMPOS DEL FORMULARIO
    // =====================================================

    /**
     * Construye la lista de secciones activas a partir de lo que el
     * usuario escribió. Lanza IllegalArgumentException con un mensaje
     * claro si algo no es válido.
     */
    private List<SeccionCabina> leerSeccionesDesdeFormulario() {

        List<SeccionCabina> secciones = new ArrayList<>();

        if (chkPrimera.isSelected()) {
            secciones.add(leerSeccion("Primera clase", CLASE_PRIMERA, txtFilasPrimera, txtDistribPrimera));
        }

        if (chkSegunda.isSelected()) {
            secciones.add(leerSeccion("Segunda clase", CLASE_SEGUNDA, txtFilasSegunda, txtDistribSegunda));
        }

        // La económica siempre se incluye.
        secciones.add(leerSeccion("Económica", CLASE_ECONOMICA, txtFilasEconomica, txtDistribEconomica));

        return secciones;
    }

    // La vista solo lee los textos del formulario; la validación y la creación
    // de la sección las hace el controlador (AvionControlador.crearSeccion).
    private SeccionCabina leerSeccion(String etiqueta, String nombreClase, JTextField campoFilas, JTextField campoDistribucion) {

        // Muestra la distribución en mayúsculas en el campo (solo presentación)
        campoDistribucion.setText(campoDistribucion.getText().trim().toUpperCase());

        return controlador.crearSeccion(etiqueta, nombreClase,
                campoFilas.getText(), campoDistribucion.getText());
    }

    // =====================================================
    // CAMBIAR CONFIGURACIÓN VISUAL (botón "GENERAR VISTA PREVIA")
    // =====================================================

    private void cambiarConfiguracion() {

        try {
            List<SeccionCabina> secciones = leerSeccionesDesdeFormulario();

            int capacidadTotal = 0;
            for (SeccionCabina s : secciones) {
                capacidadTotal += s.totalAsientos();
            }

            txtCapacidad.setText(String.valueOf(capacidadTotal));

            configurarCabina(secciones);

        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    // =====================================================
    // MAPA DE ASIENTOS (el dibujo está en la clase PanelCabina)
    // =====================================================

    private void configurarCabina(List<SeccionCabina> secciones) {
        PanelCabina.configurar(pnlCabina, secciones, "Primera y Segunda Clase (Primera se ve más grande y cómoda)");
    }

    // =====================================================
    // GUARDAR AVIÓN NUEVO
    // =====================================================

    private void guardarAvion() {

        try {

            String modelo = txtModelo.getText().trim();
            String estado = txtEstado.getText().trim();

            if (cmbAerolineas.getSelectedItem() == null) {
                JOptionPane.showMessageDialog(this, "Seleccione una aerolínea.");
                return;
            }

            String aerolineaSeleccionada = cmbAerolineas.getSelectedItem().toString();
            int idAerolinea = Integer.parseInt(aerolineaSeleccionada.split(" - ")[0]);

            // Lee y valida las 2 o 3 secciones según los checkboxes marcados.
            List<SeccionCabina> secciones = leerSeccionesDesdeFormulario();

            // =================================================
            // GUARDAR AVIÓN + ASIENTOS + CONFIGURACIÓN
            // (una sola transacción, ver AvionDAO.crearAvionConAsientos)
            // =================================================

            int idAvion = controlador.crearAvionConClases(modelo, estado, idAerolinea, secciones);

            int capacidadTotal = controlador.calcularCapacidadTotal(secciones);
            StringBuilder resumen = new StringBuilder();
            for (SeccionCabina s : secciones) {
                resumen.append("\n  - ").append(s.getNombreClase())
                        .append(": ").append(s.getFilas()).append(" filas x ")
                        .append(s.asientosPorFila()).append(" asientos = ")
                        .append(s.totalAsientos()).append(" asientos");
            }

            txtCapacidad.setText(String.valueOf(capacidadTotal));

            cargarAviones();
            seleccionarAvionEnCombo(idAvion);

            configurarCabina(secciones);

            JOptionPane.showMessageDialog(this,
                    "AVIÓN GUARDADO CORRECTAMENTE\n\n"
                    + "ID: " + idAvion
                    + "\nModelo: " + modelo
                    + "\nCapacidad total: " + capacidadTotal
                    + resumen);

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "El número de filas debe ser válido.");

        } catch (IllegalArgumentException e) {
            // Distribución inválida u otra regla de negocio.
            JOptionPane.showMessageDialog(this, e.getMessage());

        } catch (SQLException e) {
            // Si algo falla dentro de controlador.crearAvionConClases, el propio
            // AvionDAO ya hizo rollback de la transaccion; aqui solo avisamos.
            JOptionPane.showMessageDialog(this, "ERROR AL GUARDAR:\n" + e.getMessage());
            LOG.log(java.util.logging.Level.SEVERE, "Error en guardarAvion", e);
        }
    }

    // =====================================================
    // EDITAR AVIÓN SELECCIONADO
    // =====================================================

    private void editarAvion() {

        if (idAvionSeleccionado == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Seleccione primero un avión del listado \"Avión a editar / eliminar\"."
            );
            return;
        }

        try {

            String modelo = txtModelo.getText().trim();
            String estado = txtEstado.getText().trim();

            if (cmbAerolineas.getSelectedItem() == null) {
                JOptionPane.showMessageDialog(this, "Seleccione una aerolínea.");
                return;
            }

            String aerolineaSeleccionada = cmbAerolineas.getSelectedItem().toString();
            int idAerolinea = Integer.parseInt(aerolineaSeleccionada.split(" - ")[0]);

            List<SeccionCabina> secciones = leerSeccionesDesdeFormulario();

            int confirmacion = JOptionPane.showConfirmDialog(
                    this,
                    "¿Guardar los cambios del avión #" + idAvionSeleccionado + "?\n"
                    + "Esto reconstruye toda su configuración de asientos.",
                    "Confirmar edición",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirmacion != JOptionPane.YES_OPTION) {
                return;
            }

            controlador.editarAvionConClases(idAvionSeleccionado, modelo, estado, idAerolinea, secciones);

            txtCapacidad.setText(String.valueOf(controlador.calcularCapacidadTotal(secciones)));

            cargarAviones();
            seleccionarAvionEnCombo(idAvionSeleccionado);

            configurarCabina(secciones);

            JOptionPane.showMessageDialog(this, "Avión actualizado correctamente");

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "El número de filas debe ser válido.");

        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "ERROR AL EDITAR:\n" + e.getMessage());
            LOG.log(java.util.logging.Level.SEVERE, "Error en editarAvion", e);
        }
    }

    // =====================================================
    // ELIMINAR AVIÓN SELECCIONADO
    // =====================================================

    private void eliminarAvion() {

        if (idAvionSeleccionado == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Seleccione primero un avión del listado \"Avión a editar / eliminar\"."
            );
            return;
        }

        int confirmacion = JOptionPane.showConfirmDialog(
                this,
                "¿Eliminar el avión #" + idAvionSeleccionado + "? Esta acción no se puede deshacer.",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            controlador.eliminarAvion(idAvionSeleccionado);

            idAvionSeleccionado = null;
            cargarAviones();
            limpiarFormulario();

            JOptionPane.showMessageDialog(this, "Avión eliminado correctamente");

        } catch (IllegalArgumentException e) {
            // Ej: el avión tiene vuelos programados y no se puede borrar.
            JOptionPane.showMessageDialog(this, e.getMessage());

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "ERROR AL ELIMINAR:\n" + e.getMessage());
            LOG.log(java.util.logging.Level.SEVERE, "Error en eliminarAvion", e);
        }
    }

    // =====================================================
    // LIMPIAR FORMULARIO (después de eliminar, por ejemplo)
    // =====================================================

    private void limpiarFormulario() {

        txtModelo.setText("");
        txtCapacidad.setText("");
        txtEstado.setText("");

        chkPrimera.setSelected(false);
        txtFilasPrimera.setText("");
        txtDistribPrimera.setText("");

        chkSegunda.setSelected(false);
        txtFilasSegunda.setText("");
        txtDistribSegunda.setText("");

        txtFilasEconomica.setText("");
        txtDistribEconomica.setText("");

        actualizarEstadoCampos();

        pnlCabina.removeAll();
        pnlCabina.revalidate();
        pnlCabina.repaint();
    }

    // =====================================================
    // SELECCIONAR AVIÓN EN EL COMBO SIN DISPARAR RECARGA DOBLE
    // =====================================================

    private void seleccionarAvionEnCombo(int idAvion) {

        for (int i = 0; i < cmbAviones.getItemCount(); i++) {
            String item = cmbAviones.getItemAt(i);
            if (item.startsWith(idAvion + " - ")) {
                cmbAviones.setSelectedIndex(i);
                break;
            }
        }

        idAvionSeleccionado = idAvion;
    }

    // =====================================================
    // SELECCIONAR AVIÓN EXISTENTE (combo "Avión a editar / eliminar")
    // =====================================================

    private void seleccionarAvion() {

        if (cmbAviones.getSelectedItem() == null) {
            idAvionSeleccionado = null;
            return;
        }

        try {
            String seleccionado = cmbAviones.getSelectedItem().toString();
            int idAvion = Integer.parseInt(seleccionado.split(" - ")[0]);
            idAvionSeleccionado = idAvion;
            cargarAvion(idAvion);

        } catch (NumberFormatException e) {
            LOG.log(java.util.logging.Level.SEVERE, "Error en seleccionarAvion", e);
        }
    }

    // =====================================================
    // CARGAR AVIÓN EXISTENTE (datos + secciones de cabina)
    // =====================================================

    private void cargarAvion(int idAvion) {

        try {
            modelo.Avion avion = controlador.obtenerAvion(idAvion);

            if (avion == null) {
                return;
            }

            txtModelo.setText(avion.getModelo());
            txtCapacidad.setText(String.valueOf(avion.getCapacidadTotal()));
            txtEstado.setText(avion.getEstado());

            for (int i = 0; i < cmbAerolineas.getItemCount(); i++) {
                String item = cmbAerolineas.getItemAt(i);
                if (item.startsWith(avion.getIdAerolinea() + " - ")) {
                    cmbAerolineas.setSelectedIndex(i);
                    break;
                }
            }

            cargarSeccionesCabina(idAvion);

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error cargando avión:\n" + e.getMessage());
        }
    }

    // =====================================================
    // CARGAR SECCIONES DE CABINA DESDE LA BD
    // =====================================================

    private void cargarSeccionesCabina(int idAvion) {

        try {
            List<SeccionCabina> secciones = controlador.obtenerSeccionesCabina(idAvion);

            // Limpia los 3 bloques antes de rellenar con lo que haya.
            chkPrimera.setSelected(false);
            txtFilasPrimera.setText("");
            txtDistribPrimera.setText("");

            chkSegunda.setSelected(false);
            txtFilasSegunda.setText("");
            txtDistribSegunda.setText("");

            txtFilasEconomica.setText("");
            txtDistribEconomica.setText("");

            for (SeccionCabina s : secciones) {

                switch (s.getNombreClase()) {
                    case CLASE_PRIMERA:
                        chkPrimera.setSelected(true);
                        txtFilasPrimera.setText(String.valueOf(s.getFilas()));
                        txtDistribPrimera.setText(s.getDistribucion());
                        break;
                    case CLASE_SEGUNDA:
                        chkSegunda.setSelected(true);
                        txtFilasSegunda.setText(String.valueOf(s.getFilas()));
                        txtDistribSegunda.setText(s.getDistribucion());
                        break;
                    default:
                        // Cualquier otra clase (incluida "Economica") se
                        // muestra en el bloque de económica. Si un avion
                        // viejo tenia una sola clase distinta, tambien
                        // cae aqui para no perder la informacion.
                        txtFilasEconomica.setText(String.valueOf(s.getFilas()));
                        txtDistribEconomica.setText(s.getDistribucion());
                        break;
                }
            }

            actualizarEstadoCampos();

            if (!secciones.isEmpty()) {
                configurarCabina(secciones);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error cargando configuración:\n" + e.getMessage());
        }
    }

    // =====================================================
    // VOLVER AL PANEL DE ADMINISTRADOR
    // =====================================================

    private void volver() {
        Administrador panel = new Administrador();
        panel.setVisible(true);
        this.dispose();
    }

    // =====================================================
    // MAIN
    // =====================================================

    public static void main(String[] args) {

        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            LOG.log(java.util.logging.Level.SEVERE, "Error en main", e);
        }

        java.awt.EventQueue.invokeLater(() -> {
            GestionAviones ventana = new GestionAviones();
            ventana.setVisible(true);
        });
    }
}
