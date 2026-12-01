package vista; // Define el paquete al que pertenece esta clase (capa de vista/interfaz gráfica)

import controlador.EquipajePasajeroControlador; // Importa el controlador encargado de la lógica y persistencia del equipaje
import java.awt.BorderLayout; // Importa gestor de diseño BorderLayout para organizar componentes por regiones
import java.awt.Color; // Importa la clase Color para gestionar y asignar colores
import java.awt.Font; // Importa la clase Font para configurar fuentes tipográficas
import java.awt.GridLayout; // Importa GridLayout para organizar elementos en una cuadrícula uniforme
import java.sql.SQLException; // Importa la excepción para manejar errores de operaciones SQL
import java.text.NumberFormat; // Importa NumberFormat para dar formato numérico (moneda)
import java.util.Locale; // Importa Locale para configuraciones regionales (ej. Colombia)
import javax.swing.BorderFactory; // Importa fábrica para crear bordes en paneles y componentes
import javax.swing.Box; // Importa Box para crear espacios y separadores flexibles en layouts
import javax.swing.BoxLayout; // Importa BoxLayout para alinear componentes en fila o columna
import javax.swing.JButton; // Importa JButton para botones interactivos
import javax.swing.JLabel; // Importa JLabel para mostrar textos o títulos
import javax.swing.JOptionPane; // Importa JOptionPane para mostrar mensajes emergentes
import javax.swing.JPanel; // Importa JPanel para agrupar componentes visuales
import javax.swing.SwingConstants; // Importa constantes de alineación de texto
import javax.swing.border.EmptyBorder; // Importa EmptyBorder para crear márgenes internos vacíos
import modelo.EquipajePasajero; // Importa la clase modelo EquipajePasajero que representa los datos del equipaje

public class SeleccionarEquipaje_Pasajero extends javax.swing.JFrame { // Declara la clase principal de selección de equipaje que hereda de JFrame

    private static final java.util.logging.Logger LOG = java.util.logging.Logger.getLogger(SeleccionarEquipaje_Pasajero.class.getName());

    // Instancia del controlador de equipaje para comunicarse con la base de datos
    private final EquipajePasajeroControlador controlador = new EquipajePasajeroControlador();

    private int idPasajero = -1; // Almacena el ID del pasajero actual
    private String nombrePasajero = ""; // Almacena el nombre completo del pasajero

    /**
     * Planes de equipaje de SkyTravel. El costo se SUMA al valor del tiquete
     * (que depende de la clase del asiento: Primera, Segunda o Económica).
     */
    private enum PlanEquipaje { // Enumeración que define los diferentes planes de equipaje disponibles con sus características
        BASIC("Basic", new Color(65, 90, 119),
                0,
                0, 0,
                false,
                new String[]{
                    "1 artículo personal bajo el asiento",
                    "Sin equipaje de mano",
                    "Sin equipaje de bodega",
                    "Sin costo adicional"
                }),
        CLASSIC("Classic", new Color(27, 38, 59),
                60000,
                10, 23,
                true,
                new String[]{
                    "1 artículo personal bajo el asiento",
                    "1 equipaje de mano (10 kg)",
                    "1 equipaje de bodega (23 kg)",
                    "Peso total permitido: 33 kg"
                }),
        FLEX("Flex", new Color(13, 27, 42),
                120000,
                10, 46,
                false,
                new String[]{
                    "1 artículo personal bajo el asiento",
                    "1 equipaje de mano (10 kg)",
                    "2 equipajes de bodega (23 kg c/u)",
                    "Peso total permitido: 56 kg"
                });

        final String nombre; // Nombre del plan
        final Color color; // Color identificativo del plan
        final double precio; // Costo adicional del plan
        final double pesoManoKg; // Peso permitido para equipaje de mano
        final double pesoBodegaKg; // Peso permitido para equipaje de bodega
        final boolean recomendado; // Bandera para indicar si es un plan recomendado
        final String[] caracteristicas; // Lista de características o beneficios del plan

        // Constructor del enum para inicializar cada plan de equipaje
        PlanEquipaje(String nombre, Color color, double precio,
                double pesoManoKg, double pesoBodegaKg, boolean recomendado,
                String[] caracteristicas) {
            this.nombre = nombre;
            this.color = color;
            this.precio = precio;
            this.pesoManoKg = pesoManoKg;
            this.pesoBodegaKg = pesoBodegaKg;
            this.recomendado = recomendado;
            this.caracteristicas = caracteristicas;
        }

        // Método auxiliar para calcular el peso total permitido sumando mano y bodega
        double pesoTotalKg() {
            return pesoManoKg + pesoBodegaKg;
        }
    }

    // Constructor por defecto de la ventana
    public SeleccionarEquipaje_Pasajero() {
        initComponents(); // Inicializa los componentes visuales del diseñador
        Estilo.encabezado(jPanel1); // Aplica estilo visual al encabezado
        Estilo.boton(btnVolver); // Aplica estilo visual al botón volver

        RecursosImagen.logoEnTitulo(jLabel1, "Logomarca.jpeg", 55, 55); // Carga el logotipo en el título

        setSize(1100, 700); // Establece dimensiones fijas de la ventana
        setLocationRelativeTo(null); // Centra la ventana en la pantalla
        setResizable(false); // Impide redimensionar la ventana
    }

    // Flujo de compra: al guardar el equipaje continua hacia el pago.
    private CompraTiquete compra = null; // Objeto de flujo de compra completo

    // Constructor sobrecargado cuando se recibe el objeto CompraTiquete completo
    public SeleccionarEquipaje_Pasajero(CompraTiquete compra) {
        this(compra.idPasajero, compra.nombrePasajero); // Llama al constructor base con los datos del pasajero
        this.compra = compra;

        // Reconstruye la pantalla ahora que se conocen el asiento y el tiquete.
        getContentPane().removeAll();
        initComponents();
        Estilo.encabezado(jPanel1);
        Estilo.boton(btnVolver);
        RecursosImagen.logoEnTitulo(jLabel1, "Logomarca.jpeg", 55, 55);
        setSize(1100, 700);
        setLocationRelativeTo(null);

        // Cerrar la ventana con la X tambien abandona la compra.
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                compra.liberarAsientoSiNoPagado(); // Libera el asiento reservado si se cierra la ventana abruptamente
            }
        });
    }

    // Constructor sobrecargado que recibe directamente el ID y nombre del pasajero
    public SeleccionarEquipaje_Pasajero(int idPasajero, String nombrePasajero) {
        this();
        this.idPasajero = idPasajero;
        this.nombrePasajero = nombrePasajero;
    }

    // Método que se ejecuta al seleccionar un plan de equipaje específico
    private void seleccionarPlan(PlanEquipaje plan) {

        // Valida que el pasajero esté correctamente identificado
        if (idPasajero <= 0 || nombrePasajero == null || nombrePasajero.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No se puede identificar al pasajero. Regístrese antes de continuar.");
            return;
        }

        // Crea y configura el objeto de modelo EquipajePasajero con los datos del plan elegido
        EquipajePasajero e = new EquipajePasajero();
        e.setIdPasajero(idPasajero);
        e.setNombrePasajero(nombrePasajero);
        e.setPeso(plan.pesoTotalKg());
        e.setTipoEquipaje(plan.nombre);
        e.setCostoAdicional(plan.precio);
        e.setEstadoEquipaje("Registrado");

        try {
            controlador.guardar(e); // Guarda el registro del equipaje en la base de datos a través del controlador

            JOptionPane.showMessageDialog(this,
                    "Plan " + plan.nombre + " seleccionado correctamente");

            // Si forma parte del flujo de compra de tiquete, avanza a la pantalla de pago
            if (compra != null) {
                compra.equipajes.clear();
                compra.equipajes.add(e);
                Pago pago = new Pago(compra);
                pago.setVisible(true);
                pago.setLocationRelativeTo(null);
                this.dispose(); // Cierra esta ventana
            } else {
                volverAlMenu(); // Si no es flujo de compra, regresa al menú principal
            }

        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al guardar equipaje: " + ex.getMessage());
            LOG.log(java.util.logging.Level.SEVERE, "Error en seleccionarPlan", ex);
        }
    }

    // Método para regresar al menú principal de la aplicación
    private void volverAlMenu() {
        MenuPrincipal menu = new MenuPrincipal();
        menu.setVisible(true);
        menu.setLocationRelativeTo(null);
        this.dispose();
    }

    // Método auxiliar para crear de forma dinámica la tarjeta visual correspondiente a cada plan de equipaje
    private JPanel crearTarjetaPlan(PlanEquipaje plan) {

        JPanel tarjeta = new JPanel();
        tarjeta.setLayout(new BoxLayout(tarjeta, BoxLayout.Y_AXIS)); // Organiza los elementos verticalmente
        tarjeta.setBackground(new Color(224, 225, 221)); // Color de fondo de la tarjeta
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(119, 141, 169), 1, true),
                new EmptyBorder(20, 18, 20, 18))); // Aplica borde con línea y márgenes internos

        // Si el plan es recomendado, agrega una etiqueta distintiva (badge)
        if (plan.recomendado) {
            JLabel badge = new JLabel("Recomendado");
            badge.setFont(new Font("Segoe UI", Font.BOLD, 11));
            badge.setForeground(plan.color);
            badge.setAlignmentX(JLabel.LEFT_ALIGNMENT);
            tarjeta.add(badge);
        } else {
            tarjeta.add(Box.createVerticalStrut(14)); // Espaciador vertical si no tiene insignia
        }

        // Muestra el título con el nombre del plan (Basic, Classic, Flex)
        JLabel titulo = new JLabel(plan.nombre);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titulo.setForeground(plan.color);
        titulo.setAlignmentX(JLabel.LEFT_ALIGNMENT);
        tarjeta.add(titulo);
        tarjeta.add(Box.createVerticalStrut(14));

        // Recorre y añade cada una de las características del plan como elementos de lista
        for (String caracteristica : plan.caracteristicas) {
            JLabel item = new JLabel("• " + caracteristica);
            item.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            item.setAlignmentX(JLabel.LEFT_ALIGNMENT);
            tarjeta.add(item);
            tarjeta.add(Box.createVerticalStrut(6));
        }

        tarjeta.add(Box.createVerticalGlue()); // Espaciador flexible para empujar los precios y botones hacia abajo

        // Formatea el precio en pesos colombianos (COP)
        NumberFormat formatoCop = NumberFormat.getNumberInstance(new Locale("es", "CO"));
        JLabel precio = new JLabel(plan.precio == 0
                ? "Incluido (COP 0)"
                : "+ COP " + formatoCop.format(plan.precio));
        precio.setFont(new Font("Segoe UI", Font.BOLD, 16));
        precio.setAlignmentX(JLabel.LEFT_ALIGNMENT);
        tarjeta.add(Box.createVerticalStrut(14));
        tarjeta.add(precio);

        // Si se encuentra en el flujo de compra, calcula y muestra el total sumando el tiquete y el equipaje
        if (compra != null) {
            JLabel total = new JLabel("Total con tiquete: COP "
                    + formatoCop.format(compra.precioTiquete() + plan.precio));
            total.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            total.setAlignmentX(JLabel.LEFT_ALIGNMENT);
            tarjeta.add(Box.createVerticalStrut(4));
            tarjeta.add(total);
        }
        tarjeta.add(Box.createVerticalStrut(10));

        // Crea el botón interactivo para seleccionar este plan específico de equipaje
        JButton btnSeleccionar = new JButton("SELECCIONAR " + plan.nombre.toUpperCase());
        btnSeleccionar.setAlignmentX(JLabel.LEFT_ALIGNMENT);
        btnSeleccionar.setBackground(plan.color);
        btnSeleccionar.setForeground(new Color(224, 225, 221));
        btnSeleccionar.setFocusPainted(false);
        btnSeleccionar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnSeleccionar.addActionListener(ev -> seleccionarPlan(plan)); // Asocia el evento de selección del plan
        tarjeta.add(btnSeleccionar);

        return tarjeta; // Retorna el panel de tarjeta construido
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {

        // Inicialización de contenedores y componentes gráficos principales
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        btnVolver = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE); // Acción al cerrar la ventana

        // Configuración visual del panel superior (jPanel1)
        jPanel1.setBackground(new java.awt.Color(27, 38, 59));
        jPanel1.setLayout(new BorderLayout());

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 20));
        jLabel1.setForeground(new java.awt.Color(224, 225, 221));
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("SELECCIONAR EQUIPAJE");
        jLabel1.setBorder(new EmptyBorder(20, 0, 20, 0));
        jPanel1.add(jLabel1, BorderLayout.CENTER);

        // Configuración visual del panel central del formulario (jPanel2)
        jPanel2.setBackground(new java.awt.Color(224, 225, 221));
        jPanel2.setLayout(new BorderLayout());
        jPanel2.setBorder(new EmptyBorder(30, 40, 20, 40));

        // Define el texto del subtítulo dependiendo de si viene o no de una compra en curso
        String textoSubtitulo = "Elige el plan de equipaje para tu vuelo. "
                + "El costo se suma al valor de tu tiquete.";
        if (compra != null) {
            textoSubtitulo = "Asiento " + compra.numeroAsiento + " (" + compra.claseAsiento
                    + ") - Tiquete: COP "
                    + NumberFormat.getNumberInstance(new Locale("es", "CO")).format(compra.precioTiquete())
                    + ". El plan de equipaje se suma a este valor.";
        }
        JLabel subtitulo = new JLabel(textoSubtitulo);
        subtitulo.setFont(new Font("Segoe UI", Font.BOLD, 15));
        subtitulo.setHorizontalAlignment(SwingConstants.CENTER);
        subtitulo.setBorder(new EmptyBorder(0, 0, 20, 0));
        jPanel2.add(subtitulo, BorderLayout.NORTH);

        // Crea un panel en cuadrícula (GridLayout) para alojar las tarjetas de los planes de equipaje lado a lado
        JPanel tarjetas = new JPanel(new GridLayout(1, 3, 24, 0));
        tarjetas.setOpaque(false);
        for (PlanEquipaje plan : PlanEquipaje.values()) {
            tarjetas.add(crearTarjetaPlan(plan)); // Añade la tarjeta generada para cada valor del enum
        }
        jPanel2.add(tarjetas, BorderLayout.CENTER);

        // Configuración del botón inferior para volver
        btnVolver.setFont(new java.awt.Font("Segoe UI", 1, 14));
        btnVolver.setText("VOLVER");
        btnVolver.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnVolverActionPerformed(evt);
            }
        });

        JPanel piePagina = new JPanel();
        piePagina.setOpaque(false);
        piePagina.setBorder(new EmptyBorder(20, 0, 0, 0));
        piePagina.add(btnVolver);
        jPanel2.add(piePagina, BorderLayout.SOUTH);

        // Distribución global de los paneles principales en la ventana
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(jPanel1, BorderLayout.NORTH);
        getContentPane().add(jPanel2, BorderLayout.CENTER);

        pack(); // Ajusta el tamaño de la ventana automáticamente
    }

    // Método que se ejecuta al presionar el botón "VOLVER"
    private void btnVolverActionPerformed(java.awt.event.ActionEvent evt) {
        if (compra != null) {
            compra.liberarAsientoSiNoPagado(); // Libera el asiento reservado si se cancela la compra
        }
        MenuPrincipal menu = new MenuPrincipal();
        menu.setVisible(true);
        menu.setLocationRelativeTo(null);
        this.dispose();
    }

    // Método principal (main) para ejecutar la ventana de manera independiente de prueba
    public static void main(String args[]) {
        try {
            // Intenta aplicar la apariencia visual "Nimbus"
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(SeleccionarEquipaje_Pasajero.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(SeleccionarEquipaje_Pasajero.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(SeleccionarEquipaje_Pasajero.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(SeleccionarEquipaje_Pasajero.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }

        // Ejecuta la creación de la ventana de forma segura en el hilo de eventos de Swing
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new SeleccionarEquipaje_Pasajero().setVisible(true);
            }
        });
    }

    // Variables declaration
    private javax.swing.JButton btnVolver;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    // End of variables declaration
}
