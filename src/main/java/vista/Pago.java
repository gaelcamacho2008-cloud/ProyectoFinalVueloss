package vista; // Define el paquete al que pertenece esta clase (capa de vista/interfaz gráfica)

import controlador.PasajeroControlador; // Importa el controlador de pasajeros (aunque no se use directamente aquí, se mantiene por imports previos)
import java.awt.event.MouseAdapter; // Importa adaptador para eventos de ratón
import java.awt.event.MouseEvent; // Importa eventos de ratón
import java.sql.Date; // Importa la clase Date para manejo de fechas en bases de datos SQL
import java.sql.SQLException; // Importa excepciones para errores de base de datos
import java.text.SimpleDateFormat; // Importa formateador de fechas
import java.util.List; // Importa listas de Java
import javax.swing.JOptionPane; // Importa cuadros de diálogo emergentes
import javax.swing.table.DefaultTableModel; // Importa modelo de tablas (disponible para tablas de la interfaz)
import modelo.Pasajero; // Importa el modelo Pasajero
import modelo.Reserva; // Importa el modelo Reserva
import modelo.Vuelo; // Importa el modelo Vuelo

public class Pago extends javax.swing.JFrame { // Declara la clase principal de la ventana de pago que hereda de JFrame

    // Constructor por defecto de la ventana: inicializa componentes y ajusta el tamaño visual
    public Pago() {
        initComponents(); // Inicializa y posiciona todos los componentes gráficos del diseñador
        Estilo.pantalla(getContentPane(), JPanelTitulo, jPanel1); // Aplica estilos visuales personalizados a los paneles

        // Ajusta la ventana al contenido para que siempre se vea el boton PAGAR
        pack();
        setSize(Math.max(getWidth(), 1100), Math.max(getHeight(), 700)); // Establece un tamaño mínimo predeterminado
        setLocationRelativeTo(null); // Centra la ventana en la pantalla

    }

    // ===================== FLUJO DE COMPRA =====================
    private CompraTiquete compra; // Objeto que encapsula todo el proceso de compra de tiquete actual
    private Vuelo vuelo; // Objeto que almacena los datos del vuelo seleccionado
    private double precioTiquete; // Almacena el valor calculado del tiquete
    private double costoEquipaje; // Almacena el costo adicional del equipaje seleccionado
    private double total; // Almacena la suma total a pagar (tiquete + equipaje)
    private boolean pagado = false; // Bandera booleana para controlar si el pago ya fue efectuado exitosamente

    // Método auxiliar estático para formatear valores numéricos a formato de moneda colombiana (COP)
    private static String moneda(double v) {
        java.text.DecimalFormat df = new java.text.DecimalFormat("#,##0",
                java.text.DecimalFormatSymbols.getInstance(new java.util.Locale("es", "CO")));
        return df.format(v);
    }

    // Constructor sobrecargado que recibe el flujo de compra completo al venir de la selección de equipaje o asientos
    public Pago(CompraTiquete compra) {
        this(); // Llama al constructor por defecto
        this.compra = compra;

        // Cerrar la ventana con la X antes de pagar abandona la compra y libera el asiento reservado.
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                compra.liberarAsientoSiNoPagado();
            }
        });

        try {
            // Obtiene los datos detallados del vuelo consultando la base de datos a través del controlador
            vuelo = new controlador.VueloControlador().obtener(compra.idVuelo);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error al cargar el vuelo: " + ex.getMessage());
        }

        // Calcula precios y totales basados en el vuelo y la compra
        precioTiquete = compra.precioTiquete(vuelo);
        costoEquipaje = compra.costoEquipaje();
        total = precioTiquete + costoEquipaje;

        // Configura los campos de texto del formulario como de solo lectura y alineados al centro
        javax.swing.JTextField[] campos = {txtVuelo, txtOrigenDestino, txtAsiento,
            txtTiquete, txtEquipaje, txtTotal};
        for (javax.swing.JTextField c : campos) {
            c.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
            c.setEditable(false);
        }

        // Rellenar la interfaz con la información del vuelo si está disponible
        if (vuelo != null) {
            txtVuelo.setText(vuelo.getNumeroVuelo());
            txtOrigenDestino.setText(vuelo.getOrigenRuta() + " - " + vuelo.getDestinoRuta());
            dtcFecha.setDate(vuelo.getFechaSalida());
        }
        dtcFecha.setEnabled(false); // Deshabilita el selector de fecha para que no sea editable
        txtAsiento.setText(compra.numeroAsiento + " (" + compra.claseAsiento + ")");
        txtTiquete.setText(moneda(precioTiquete));

        // Define el detalle de tarifa y lo asigna como información flotante (tooltip) y título de la ventana
        String detalleTarifa = compra.descripcionTarifa(vuelo)
                + " - Base " + compra.claseAsiento + ": $ " + moneda(compra.precioBase());
        txtTiquete.setToolTipText(detalleTarifa);
        setTitle("Pago - " + detalleTarifa);
        txtEquipaje.setText(moneda(costoEquipaje));
        txtTotal.setText(moneda(total));

        // Carga las opciones disponibles en el selector de métodos de pago
        cbxMetodoPago.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{
            "Tarjeta de crédito", "Tarjeta débito", "PSE", "Efectivo"}));

        // Configura la acción del botón de pago
        btnPagar.addActionListener(e -> pagarYReservar());
    }

    // Método principal encargado de procesar el pago, validar la disponibilidad y registrar la reserva en la base de datos
    private void pagarYReservar() {
        // Valida si el objeto de compra es nulo o si el pago ya fue efectuado previamente para evitar ejecuciones duplicadas
        if (compra == null || pagado) {
            return; // Sale del método si no hay compra activa o ya se procesó
        }

        // El vuelo pudo salir, finalizar o cancelarse mientras esta ventana estaba abierta: se revalida justo antes de cobrar.
        try {
            // Consulta al controlador del vuelo para verificar que la venta de tiquetes siga abierta y activa
            new controlador.VueloControlador().verificarVentaAbierta(compra.idVuelo);
        } catch (IllegalArgumentException ex) {
            // Muestra una advertencia si el vuelo ya no está disponible
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Vuelo no disponible", JOptionPane.WARNING_MESSAGE);
            return;
        } catch (java.sql.SQLException ex) {
            // Muestra un error si ocurre un fallo de conexión al verificar el estado del vuelo
            JOptionPane.showMessageDialog(this,
                    "No se pudo verificar el vuelo: " + ex.getMessage());
            return;
        }

        // Un pasajero solo puede ocupar un asiento por vuelo: se revisa antes de cobrar, por si ya compro otro tiquete mientras esta ventana estaba abierta.
        try {
            // Verifica en el controlador de reservas que el pasajero no tenga ya un asiento asignado en este mismo vuelo
            new controlador.ReservaControlador()
                    .verificarPasajeroSinAsiento(compra.idPasajero, compra.idVuelo);
        } catch (IllegalArgumentException ex) {
            // Muestra advertencia de asiento duplicado y libera el asiento temporal si no se pagó
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Asiento duplicado", JOptionPane.WARNING_MESSAGE);
            compra.liberarAsientoSiNoPagado();
            return;
        } catch (java.sql.SQLException ex) {
            // Muestra error si ocurre un problema al consultar las reservas del pasajero en la base de datos
            JOptionPane.showMessageDialog(this,
                    "No se pudo verificar las reservas del pasajero: " + ex.getMessage());
            return;
        }

        // Revalida la tarifa al momento de pagar: si la ventana quedo abierta y cambio el dia, el precio puede haber subido.
        double precioActual = compra.precioTiquete(vuelo); // Calcula nuevamente el precio del tiquete según la tarifa vigente
        if (Math.abs(precioActual - precioTiquete) > 0.5) { // Compara si el precio cambió de manera significativa
            precioTiquete = precioActual; // Actualiza el precio del tiquete
            total = precioTiquete + costoEquipaje; // Recalcula el costo total sumando el equipaje
            txtTiquete.setText(moneda(precioTiquete)); // Actualiza el campo visual del tiquete
            txtTotal.setText(moneda(total)); // Actualiza el campo visual del total
            // Muestra un mensaje al usuario indicando que la tarifa varió por proximidad al vuelo
            JOptionPane.showMessageDialog(this,
                    "La tarifa cambió por la cercanía del vuelo.\n"
                    + compra.descripcionTarifa(vuelo) + "\n"
                    + "Nuevo total: $ " + moneda(total) + "\nRevisa y vuelve a pagar.");
            return;
        }

        // Obtiene el método de pago seleccionado por el usuario en el ComboBox
        String metodo = String.valueOf(cbxMetodoPago.getSelectedItem());
        int idTiquete = -1; // Inicializa la variable para almacenar el ID del tiquete generado

        try {
            // Genera un número de tiquete único combinando un prefijo, la fecha/hora actual y un número aleatorio de 2 cifras
            String numero = "TK" + new SimpleDateFormat("yyMMddHHmmss").format(new java.util.Date())
                    + (int) (Math.random() * 90 + 10);

            // Guarda el registro del tiquete en la base de datos a través del controlador y recupera su ID asignado
            idTiquete = new controlador.TiqueteControlador().guardarTiquete(
                    0, numero, java.math.BigDecimal.valueOf(total), metodo, compra.idVuelo);

            // Crea y configura un nuevo objeto de tipo Reserva para registrar la transacción finalizada
            Reserva r = new Reserva();
            r.setFechaReserva(Date.valueOf(modelo.Reloj.hoy())); // Asigna la fecha actual de la reserva
            r.setEstadoReserva("Confirmada"); // Establece el estado de la reserva como confirmada
            r.setIdPasajero(compra.idPasajero); // Asocia el ID del pasajero comprador
            r.setIdTiquete(idTiquete); // Asocia el ID del tiquete guardado previamente
            // Asocia el ID del equipaje si existe; de lo contrario, asigna 0
            r.setIdEquipaje(compra.equipajes.isEmpty() ? 0
                    : compra.equipajes.get(0).getIdEquipajePasajero());
            r.setIdAsientoVuelo(compra.idAsientoVuelo); // Asocia el ID del asiento seleccionado en el vuelo

            // Crea la reserva en la base de datos a través del controlador y obtiene el ID de reserva generado
            int idReserva = new controlador.ReservaControlador().crear(r);

            pagado = true; // Marca la bandera de pago como exitosa
            compra.pagado = true; // Actualiza el estado de pago en el flujo de compra general
            btnPagar.setEnabled(false); // Deshabilita el botón de pagar para evitar clics repetidos

            // Muestra un cuadro de diálogo informando el éxito del pago y el número de la reserva confirmada
            JOptionPane.showMessageDialog(this,
                    "¡Pago exitoso! Reserva #" + idReserva + " confirmada.");

            // Instancia y muestra la ventana con la imagen digital de la tarjeta de embarque generada
            TiqueteImagen img = new TiqueteImagen(compra, vuelo, numero, metodo,
                    precioTiquete, costoEquipaje, total, idReserva);
            img.setVisible(true);
            img.setLocationRelativeTo(null); // Centra la ventana de la imagen del tiquete en pantalla
            this.dispose(); // Cierra y libera los recursos de la ventana de pago actual

        } catch (Exception ex) {
            // Si fallo la reserva, no dejar un tiquete huerfano en la base de datos.
            if (idTiquete > 0) {
                try {
                    // Intenta eliminar el tiquete previamente creado si ocurrió un error al registrar la reserva
                    new controlador.TiqueteControlador().eliminarTiquete(idTiquete);
                } catch (Exception ignorar) {
                    // Ignora cualquier excepción secundaria durante la limpieza del tiquete huérfano
                }
            }
            // Muestra un mensaje detallado con el error que impidió completar el proceso de pago
            JOptionPane.showMessageDialog(this,
                    "No se pudo completar el pago: " + ex.getMessage());
            ex.printStackTrace(); // Imprime la traza completa del error en la consola para depuración
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        JPanelTitulo = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        txtOrigenDestino = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        txtTiquete = new javax.swing.JTextField();
        btnVolver = new javax.swing.JButton();
        txtAsiento = new javax.swing.JTextField();
        txtVuelo = new javax.swing.JTextField();
        dtcFecha = new com.toedter.calendar.JDateChooser();
        txtEquipaje = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        txtTotal = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        cbxMetodoPago = new javax.swing.JComboBox<>();
        jLabel3 = new javax.swing.JLabel();
        btnPagar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        JPanelTitulo.setBackground(new java.awt.Color(27, 38, 59));
        JPanelTitulo.setForeground(new java.awt.Color(27, 38, 59));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setText("GESTION DE PASAJEROS");

        javax.swing.GroupLayout JPanelTituloLayout = new javax.swing.GroupLayout(JPanelTitulo);
        JPanelTitulo.setLayout(JPanelTituloLayout);
        JPanelTituloLayout.setHorizontalGroup(
            JPanelTituloLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(JPanelTituloLayout.createSequentialGroup()
                .addGap(306, 306, 306)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 222, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(452, Short.MAX_VALUE))
        );
        JPanelTituloLayout.setVerticalGroup(
            JPanelTituloLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(JPanelTituloLayout.createSequentialGroup()
                .addGap(29, 29, 29)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(35, Short.MAX_VALUE))
        );

        jPanel1.setBackground(new java.awt.Color(224, 225, 221));

        jLabel2.setText("Vuelo:");

        txtOrigenDestino.setText("                           Bogota - Medellin");
        txtOrigenDestino.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtOrigenDestinoActionPerformed(evt);
            }
        });

        jLabel4.setText("Fecha:");

        jLabel5.setText("Asiento:");

        jLabel6.setText("Equipaje:");

        jLabel7.setText("Tiquete:");

        txtTiquete.setText("               180.000");

        btnVolver.setText("VOLVER");
        btnVolver.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnVolverActionPerformed(evt);
            }
        });

        txtAsiento.setText("                    2B");
        txtAsiento.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtAsientoActionPerformed(evt);
            }
        });

        txtVuelo.setText("                 AV101");

        txtEquipaje.setText("               40.000");

        jLabel8.setText("Total:");

        txtTotal.setText("              220.000");

        jLabel9.setText("Metodo de pago:");

        cbxMetodoPago.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jLabel3.setText("--------------------------------------------------------");

        btnPagar.setText("PAGAR Y RESERVAS");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(288, 288, 288)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cbxMetodoPago, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel1Layout.createSequentialGroup()
                            .addComponent(btnPagar)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btnVolver))
                        .addGroup(jPanel1Layout.createSequentialGroup()
                            .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(txtTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 152, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel1Layout.createSequentialGroup()
                            .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(txtVuelo, javax.swing.GroupLayout.PREFERRED_SIZE, 152, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel1Layout.createSequentialGroup()
                            .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(txtEquipaje, javax.swing.GroupLayout.PREFERRED_SIZE, 152, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel1Layout.createSequentialGroup()
                            .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(txtTiquete, javax.swing.GroupLayout.PREFERRED_SIZE, 152, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel1Layout.createSequentialGroup()
                            .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(dtcFecha, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel1Layout.createSequentialGroup()
                            .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(txtAsiento, javax.swing.GroupLayout.PREFERRED_SIZE, 152, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addComponent(txtOrigenDestino, javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(jLabel3, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addContainerGap(422, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGap(69, 69, 69)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel2)
                            .addComponent(txtVuelo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(30, 30, 30)
                        .addComponent(txtOrigenDestino, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(33, 33, 33)
                        .addComponent(jLabel4))
                    .addComponent(dtcFecha, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(34, 34, 34)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(txtAsiento, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(31, 31, 31)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(txtTiquete, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(34, 34, 34)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(txtEquipaje, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel8)
                    .addComponent(txtTotal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jLabel9)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(cbxMetodoPago, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(50, 50, 50)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnPagar)
                    .addComponent(btnVolver))
                .addContainerGap(23, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(JPanelTitulo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(JPanelTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnVolverActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVolverActionPerformed
        if (compra != null) {
            compra.liberarAsientoSiNoPagado();
        }
        Administrador panel = new Administrador();
        panel.setVisible(true);
        panel.setLocationRelativeTo(null);

        this.dispose();

    }//GEN-LAST:event_btnVolverActionPerformed

    private void txtOrigenDestinoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtOrigenDestinoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtOrigenDestinoActionPerformed

    private void txtAsientoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtAsientoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtAsientoActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(Pago.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(Pago.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(Pago.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(Pago.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new Pago().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel JPanelTitulo;
    private javax.swing.JButton btnPagar;
    private javax.swing.JButton btnVolver;
    private javax.swing.JComboBox<String> cbxMetodoPago;
    private com.toedter.calendar.JDateChooser dtcFecha;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JTextField txtAsiento;
    private javax.swing.JTextField txtEquipaje;
    private javax.swing.JTextField txtOrigenDestino;
    private javax.swing.JTextField txtTiquete;
    private javax.swing.JTextField txtTotal;
    private javax.swing.JTextField txtVuelo;
    // End of variables declaration//GEN-END:variables
}
