package vista; // Define el paquete al que pertenece esta clase (capa de vista / interfaz gráfica)

import controlador.PasajeroControlador; // Importa el controlador encargado de la lógica y persistencia de los pasajeros
import modelo.Pasajero; // Importa la clase modelo Pasajero que representa la estructura de datos
import javax.swing.JButton; // Importa la clase JButton para manejar componentes de botones
import javax.swing.JComboBox; // Importa la clase JComboBox para listas desplegables
import javax.swing.JTextField; // Importa la clase JTextField para campos de texto

public class RegistrarPasajero extends javax.swing.JFrame { // Declara la clase principal de la ventana que hereda de JFrame

    // Declaración de los componentes gráficos de la interfaz
    private javax.swing.JButton btnGuardar; // Botón para continuar o guardar el registro ("SIGUIENTE")
    private javax.swing.JButton btnLimpiar; // Botón para cancelar el proceso
    private javax.swing.JButton btnVolver; // Botón para regresar a la ventana anterior
    private javax.swing.JComboBox<String> cbxReserva; // ComboBox para seleccionar el tipo de documento
    private javax.swing.JLabel jLabel1; // Etiqueta del título principal en el panel superior
    private javax.swing.JLabel jLabel2; // Etiqueta descriptiva para el tipo de documento
    private javax.swing.JLabel jLabel3; // Etiqueta descriptiva para el número de documento
    private javax.swing.JLabel jLabel4; // Etiqueta descriptiva para el nombre completo
    private javax.swing.JLabel jLabel5; // Etiqueta descriptiva para la fecha de nacimiento
    private javax.swing.JLabel jLabel6; // Etiqueta descriptiva para el teléfono
    private javax.swing.JLabel jLabel7; // Etiqueta descriptiva para el correo electrónico
    private javax.swing.JLabel jLabel8; // Etiqueta del subtítulo del formulario ("DATOS DE PASAJERO")
    private javax.swing.JPanel jPanel1; // Panel superior contenedor del título
    private javax.swing.JPanel jPanel2; // Panel principal contenedor de los campos del formulario
    private com.toedter.calendar.JDateChooser dtcFecha; // Componente de calendario externo para seleccionar la fecha
    private javax.swing.JTextField txtPasajero; // Campo de texto para ingresar el número de documento
    private javax.swing.JTextField txtPeso; // Campo de texto para ingresar el nombre completo del pasajero
    private javax.swing.JTextField txtPeso1; // Campo de texto para ingresar el número de teléfono
    private javax.swing.JTextField txtPeso2; // Campo de texto para ingresar el correo electrónico

    // Constructor por defecto: se ejecuta al instanciar la ventana de forma independiente
    public RegistrarPasajero() {
        initComponents(); // Inicializa y posiciona todos los componentes visuales generados por el diseñador
        Estilo.pantalla(getContentPane(), jPanel1, jPanel2); // Aplica estilos visuales personalizados a los paneles
        Validar.soloLetras(txtPeso); // Restringe el campo del nombre para que únicamente permita ingresar letras
        RecursosImagen.logoEnTitulo(jLabel1, "Logomarca.jpeg", 55, 55); // Carga el logotipo institucional en el título
        this.setLocationRelativeTo(null); // Centra la ventana en mitad de la pantalla
        inicializarControlador(); // Conecta los botones con la lógica de negocio y validaciones
    }

    // Variable para almacenar el ID del vuelo (idVuelo > 0 indica que viene en el flujo de compra de tiquete)
    private int idVuelo = -1;

    // Constructor sobrecargado: se usa cuando se accede desde el flujo de compra pasando el vuelo y un documento previo
    public RegistrarPasajero(int idVuelo, String documento) {
        this(); // Llama al constructor por defecto para inicializar la interfaz y componentes
        this.idVuelo = idVuelo; // Asigna el ID del vuelo recibido por parámetro
        if (documento != null) {
            txtPasajero.setText(documento); // Rellena automáticamente el campo de documento si se proporcionó uno
        }
    }

    // Método que configura los eventos (listeners) y reglas de validación para los botones del formulario
    public void inicializarControlador() {
        PasajeroControlador controlador = new PasajeroControlador(); // Instancia el controlador de pasajeros

        // Evento de clic para el botón "Volver": regresa a la pantalla de búsqueda de vuelos y cierra esta
        btnVolver.addActionListener(e -> {
            BuscarVuelo_Pasajero buscar = new BuscarVuelo_Pasajero();
            buscar.setVisible(true);
            this.dispose(); // Cierra y libera los recursos de la ventana actual
        });

        // Evento de clic para el botón "CANCELAR" (btnLimpiar): realiza la misma acción de retorno
        btnLimpiar.addActionListener(e -> {
            BuscarVuelo_Pasajero buscar = new BuscarVuelo_Pasajero();
            buscar.setVisible(true);
            this.dispose();
        });

        // Evento de clic para el botón "SIGUIENTE" (btnGuardar): valida los datos y registra al pasajero en la base de datos
        btnGuardar.addActionListener(e -> {
            try {
                // Captura y limpia los valores ingresados por el usuario en cada campo
                String tipoDoc = cbxReserva.getSelectedItem().toString(); // Obtiene el tipo de documento seleccionado
                String numDoc = txtPasajero.getText().trim(); // Obtiene el número de documento sin espacios en los extremos
                String nombre = Validar.limpiar(txtPeso.getText()); // Limpia y obtiene el nombre completo
                String telefono = txtPeso1.getText().trim(); // Obtiene el teléfono sin espacios sobrantes
                String correo = txtPeso2.getText().trim(); // Obtiene el correo sin espacios sobrantes

                // Valida que ninguno de los campos obligatorios esté vacío
                if (numDoc.isEmpty() || nombre.isEmpty() || telefono.isEmpty() || correo.isEmpty()) {
                    javax.swing.JOptionPane.showMessageDialog(this, "Por favor, complete todos los campos.", "Advertencia", javax.swing.JOptionPane.WARNING_MESSAGE);
                    return; // Detiene la ejecución si falta información
                }

                // Valida que el documento, el teléfono y el correo no contengan espacios internos
                if (Validar.tieneEspacios(numDoc) || Validar.tieneEspacios(telefono) || Validar.tieneEspacios(correo)) {
                    javax.swing.JOptionPane.showMessageDialog(this, "El documento, el teléfono y el correo no pueden tener espacios.", "Advertencia", javax.swing.JOptionPane.WARNING_MESSAGE);
                    return;
                }

                // Valida que el usuario haya seleccionado obligatoriamente una fecha de nacimiento en el calendario
                if (dtcFecha.getDate() == null) {
                    javax.swing.JOptionPane.showMessageDialog(this, "Seleccione la fecha de nacimiento.", "Advertencia", javax.swing.JOptionPane.WARNING_MESSAGE);
                    return;
                }

                // Crea un nuevo objeto de tipo Pasajero y le asigna los datos validados del formulario
                Pasajero nuevoPasajero = new Pasajero();
                nuevoPasajero.setTipoDocumento(tipoDoc);
                nuevoPasajero.setNumeroDocumento(numDoc);
                nuevoPasajero.setNombreCompleto(nombre);
                nuevoPasajero.setFechaNacimiento(new java.sql.Date(dtcFecha.getDate().getTime())); // Convierte la fecha del JDateChooser a java.sql.Date
                nuevoPasajero.setTelefono(telefono);
                nuevoPasajero.setCorreo(correo);

                // Envía el objeto al controlador para guardarlo en la base de datos y recuperar el ID generado
                int idGenerado = controlador.guardarPasajeroYObtenerId(nuevoPasajero);

                // Si el ID generado es mayor a 0, significa que el registro fue exitoso
                if (idGenerado > 0) {
                    javax.swing.JOptionPane.showMessageDialog(this, "¡Pasajero registrado con éxito!");

                    // Evalúa el flujo de navegación según de dónde provenga el proceso
                    if (idVuelo > 0) {
                        // Flujo de compra de tiquete: pasa a la ventana de selección de asiento
                        SeleccionarAsiento asientos = new SeleccionarAsiento(idVuelo, idGenerado, nombre);
                        asientos.setVisible(true);
                        asientos.setLocationRelativeTo(null);
                    } else {
                        // Flujo alternativo: pasa directamente a la selección de equipaje
                        SeleccionarEquipaje_Pasajero pantallaEquipaje = new SeleccionarEquipaje_Pasajero(idGenerado, nombre);
                        pantallaEquipaje.setVisible(true);
                        pantallaEquipaje.setLocationRelativeTo(null);
                    }
                    this.dispose(); // Cierra la ventana de registro de pasajero actual
                } else {
                    javax.swing.JOptionPane.showMessageDialog(this, "No se pudo registrar al pasajero en la base de datos.", "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
                }

            } catch (IllegalArgumentException ex) {
                javax.swing.JOptionPane.showMessageDialog(this, "Formato de fecha inválido. Use el formato YYYY-MM-DD", "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                javax.swing.JOptionPane.showMessageDialog(this, "Error al registrar el pasajero: " + ex.getMessage(), "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    // Métodos Getters públicos para permitir el acceso a los componentes gráficos desde otras clases si es necesario
    public JButton getBtnGuardar() {
        return btnGuardar;
    }

    public JButton getBtnLimpiar() {
        return btnLimpiar;
    }

    public JButton getBtnVolver() {
        return btnVolver;
    }

    public JComboBox<String> getCbxReserva() {
        return cbxReserva;
    }

    public JTextField getTxtPasajero() {
        return txtPasajero;
    }

    public JTextField getTxtPeso() {
        return txtPeso;
    }

    public com.toedter.calendar.JDateChooser getDtcFecha() {
        return dtcFecha;
    }

    public JTextField getTxtPeso1() {
        return txtPeso1;
    }

    public JTextField getTxtPeso2() {
        return txtPeso2;
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        // Inicialización de contenedores, paneles, etiquetas, campos y botones generados por NetBeans
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        cbxReserva = new javax.swing.JComboBox<>();
        jLabel3 = new javax.swing.JLabel();
        txtPasajero = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        txtPeso = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        dtcFecha = new com.toedter.calendar.JDateChooser();
        jLabel7 = new javax.swing.JLabel();
        btnGuardar = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        btnVolver = new javax.swing.JButton();
        txtPeso1 = new javax.swing.JTextField();
        txtPeso2 = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE); // Define que la ventana se cierra sin terminar toda la aplicación

        jPanel1.setBackground(new java.awt.Color(27, 38, 59)); // Establece el color de fondo oscuro para el panel de título

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(224, 225, 221));
        jLabel1.setText("COMPRA DE TIQUETE");

        // Diseño y distribución geométrica automática del panel superior (GroupLayout)
        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
                jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel1Layout.createSequentialGroup()
                                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jLabel1)
                                .addContainerGap(297, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
                jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(42, 42, 42)
                                .addComponent(jLabel1)
                                .addContainerGap(42, Short.MAX_VALUE))
        );

        jPanel2.setBackground(new java.awt.Color(224, 225, 221)); // Fondo del panel del formulario principal

        jLabel2.setText("Tipo de documento:");

        // Define las opciones disponibles en el menú desplegable de tipo de documento
        cbxReserva.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"Cédula", "Pasaporte", "Tarjeta de Identidad", "Cédula de Extranjería"}));

        jLabel3.setText("Numero de documento:");

        txtPasajero.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtPasajeroActionPerformed(evt);
            }
        });

        jLabel4.setText("Nombre completo:");
        jLabel5.setText("Fecha nacimiento:");
        jLabel6.setText("Telefono:");
        jLabel7.setText("Correo:");

        // Textos de los botones de acción del formulario
        btnGuardar.setText("SIGUIENTE");
        btnLimpiar.setText("CANCELAR");
        btnVolver.setText("Volver");

        txtPeso1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtPeso1ActionPerformed(evt);
            }
        });

        jLabel8.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel8.setText("DATOS DE PASAJERO");

        // Estructura y alineación horizontal de los componentes dentro del formulario (generado por el IDE)
        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
                jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel2Layout.createSequentialGroup()
                                .addContainerGap()
                                .addComponent(btnVolver)
                                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                                .addGap(0, 0, Short.MAX_VALUE)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addGroup(jPanel2Layout.createSequentialGroup()
                                                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 138, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                .addComponent(txtPasajero, javax.swing.GroupLayout.PREFERRED_SIZE, 147, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addGroup(jPanel2Layout.createSequentialGroup()
                                                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 127, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addGap(18, 18, 18)
                                                .addComponent(cbxReserva, javax.swing.GroupLayout.PREFERRED_SIZE, 147, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                                .addGroup(jPanel2Layout.createSequentialGroup()
                                                        .addComponent(btnGuardar)
                                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                                        .addComponent(btnLimpiar))
                                                .addGroup(jPanel2Layout.createSequentialGroup()
                                                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                                .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 127, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                                .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 87, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                                .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 87, javax.swing.GroupLayout.PREFERRED_SIZE))
                                                        .addGap(18, 18, 18)
                                                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                                .addComponent(txtPeso2, javax.swing.GroupLayout.PREFERRED_SIZE, 147, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                                .addComponent(txtPeso1, javax.swing.GroupLayout.PREFERRED_SIZE, 147, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                                .addComponent(dtcFecha, javax.swing.GroupLayout.PREFERRED_SIZE, 147, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                                .addComponent(txtPeso, javax.swing.GroupLayout.PREFERRED_SIZE, 147, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                                .addGap(274, 274, 274))
                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 213, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(296, 296, 296))
        );

        // Estructura y alineación vertical de los componentes dentro del formulario (generado por el IDE)
        jPanel2Layout.setVerticalGroup(
                jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                                .addContainerGap()
                                .addComponent(btnVolver)
                                .addGap(1, 1, 1)
                                .addComponent(jLabel8)
                                .addGap(42, 42, 42)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(jLabel2)
                                        .addComponent(cbxReserva, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(34, 34, 34)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(txtPasajero, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jLabel3))
                                .addGap(27, 27, 27)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(jLabel4)
                                        .addComponent(txtPeso, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(28, 28, 28)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(jLabel5)
                                        .addComponent(dtcFecha, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(30, 30, 30)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(jLabel6)
                                        .addComponent(txtPeso1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(28, 28, 28)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(jLabel7)
                                        .addComponent(txtPeso2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 49, Short.MAX_VALUE)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(btnGuardar)
                                        .addComponent(btnLimpiar))
                                .addGap(68, 68, 68))
        );

        // Distribución general de los paneles principales en la ventana
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
                layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(layout.createSequentialGroup()
                                .addContainerGap()
                                .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addContainerGap())
        );
        layout.setVerticalGroup(
                layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createSequentialGroup()
                                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack(); // Ajusta automáticamente el tamaño de la ventana según los componentes contenidos
    }// </editor-fold>//GEN-END:initComponents

    // Métodos vacíos generados automáticamente por el editor gráfico para eventos específicos de texto
    private void txtPasajeroActionPerformed(java.awt.event.ActionEvent evt) {
    }

    private void txtPeso1ActionPerformed(java.awt.event.ActionEvent evt) {
    }

    // Método principal (main) para probar y ejecutar esta ventana de manera aislada
    public static void main(String args[]) {
        try {
            // Intenta aplicar la apariencia visual "Nimbus" a la interfaz gráfica
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException | javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(RegistrarPasajero.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }

        // Ejecuta la creación y despliegue de la ventana de forma segura en el hilo de eventos de Swing
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new RegistrarPasajero().setVisible(true);
            }
        });
    }
}
