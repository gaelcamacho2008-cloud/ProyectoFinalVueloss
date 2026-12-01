package vista;

import controlador.UsuarioControlador;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import modelo.Auditoria;
import modelo.Usuario;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
/**
 *
 * @author Mrneg
 */
public class Loginn extends javax.swing.JFrame {

    // Instancia del controlador de usuarios para comunicarse con la base de datos y verificar credenciales
    private final UsuarioControlador controlador = new UsuarioControlador();

    // Límite de intentos fallidos de inicio de sesión antes de bloquear el botón temporalmente
    private static final int MAX_INTENTOS = 5;
    private static final int BLOQUEO_MS = 30000;
    private int intentosFallidos = 0;

    // Constructor de la ventana del Login: se ejecuta al instanciarla
    public Loginn() {
        initComponents(); // Inicializa y posiciona los componentes visuales creados por el diseñador

        setResizable(false); // Impide que el usuario redimensione la ventana del login
        setLocationRelativeTo(null); // Centra la ventana en la pantalla del usuario

        // Reestructurar el contenido para aplicar un diseño de login estilizado y moderno
        getContentPane().removeAll(); // Remueve todos los componentes por defecto del panel principal

        // Carga y establece una imagen de fondo para la ventana utilizando una clase auxiliar de recursos
        FondoPanel fondo = RecursosImagen.ponerFondo(this, "Fondomenu.jpeg", null);

        // Crea un panel secundario en forma de "tarjeta" flotante con diseño absoluto (null layout)
        javax.swing.JPanel tarjeta = new javax.swing.JPanel(null);
        tarjeta.setBackground(new java.awt.Color(224, 225, 221)); // Asigna color de fondo a la tarjeta
        tarjeta.setBorder(javax.swing.BorderFactory.createLineBorder(
                new java.awt.Color(27, 38, 59), 2)); // Agrega un borde con línea de color oscuro y grosor de 2px
        tarjeta.setPreferredSize(new java.awt.Dimension(340, 380)); // Define las dimensiones preferidas de la tarjeta

        // Configuración y estilo del título y logo institucional centrado dentro de la tarjeta
        RecursosImagen.logoEnTitulo(jLabel1, "Logomarca.jpeg", 50, 50); // Carga el logotipo en la etiqueta jLabel1 con tamaño 50x50
        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 20)); // Define fuente y tamaño del texto del título
        jLabel1.setForeground(new java.awt.Color(27, 38, 59)); // Color del texto del título
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Centra horizontalmente el contenido
        jLabel1.setBounds(24, 16, 292, 90); // Posición (x, y) y dimensiones (ancho, alto) de la etiqueta del título

        // Configuración de la etiqueta para el campo de usuario
        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 14));
        jLabel2.setForeground(new java.awt.Color(27, 38, 59));
        jLabel2.setBounds(30, 118, 280, 22);

        // Configuración de la caja de texto para ingresar el nombre de usuario
        txtUsuario.setFont(new java.awt.Font("Segoe UI", 0, 14));
        txtUsuario.setBounds(30, 144, 280, 32);

        // Configuración de la etiqueta para el campo de contraseña
        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 14));
        jLabel3.setForeground(new java.awt.Color(27, 38, 59));
        jLabel3.setBounds(30, 194, 280, 22);

        // Configuración del campo de contraseña (JPasswordField)
        txtContraseña.setFont(new java.awt.Font("Segoe UI", 0, 14));
        txtContraseña.setBounds(30, 220, 280, 32);

        // Configuración del botón principal de inicio de sesión ("Ingresar")
        btningresar.setFont(new java.awt.Font("Segoe UI", 1, 15));
        btningresar.setForeground(new java.awt.Color(224, 225, 221));
        btningresar.setBackground(new java.awt.Color(27, 38, 59));
        btningresar.setBounds(30, 280, 280, 42);

        // Creación y configuración dinámica de un botón adicional para regresar al menú principal
        javax.swing.JButton btnVolver = new javax.swing.JButton();
        btnVolver.setText("VOLVER AL MENU");
        btnVolver.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnVolver.setForeground(new java.awt.Color(27, 38, 59));
        btnVolver.setBackground(new java.awt.Color(224, 225, 221));
        btnVolver.setBorder(javax.swing.BorderFactory.createLineBorder(
                new java.awt.Color(27, 38, 59)));
        btnVolver.setBounds(30, 328, 280, 38);

        // Evento de clic para el botón "VOLVER AL MENU"
        btnVolver.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                MenuPrincipal menu = new MenuPrincipal(); // Instancia la ventana del menú principal
                menu.setVisible(true); // Muestra el menú principal
                Loginn.this.dispose(); // Cierra y destruye la ventana de Login actual
            }
        });

        // Agrega cada uno de los componentes visuales configurados al panel de la tarjeta
        tarjeta.add(jLabel1);
        tarjeta.add(jLabel2);
        tarjeta.add(txtUsuario);
        tarjeta.add(jLabel3);
        tarjeta.add(txtContraseña);
        tarjeta.add(btningresar);
        tarjeta.add(btnVolver);

        Estilo.estilizar(tarjeta); // Aplica estilos visuales personalizados a la tarjeta mediante una clase de utilidad
        getContentPane().add(tarjeta); // Añade la tarjeta estilizada al contenedor principal de la ventana
        tarjeta.setSize(340, 380); // Establece el tamaño del panel de la tarjeta
        setSize(520, 480); // Establece el tamaño total de la ventana de Login

        // Calcula y asigna la posición exacta de la tarjeta para que quede centrada en la ventana
        tarjeta.setLocation((getWidth() - tarjeta.getWidth()) / 2,
                (getHeight() - tarjeta.getHeight()) / 2);
        setLocationRelativeTo(null); // Vuelve a centrar la ventana general en pantalla
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        btningresar = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        txtUsuario = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        txtContraseña = new javax.swing.JPasswordField();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setPreferredSize(new java.awt.Dimension(450, 300));

        btningresar.setText("Ingresar");
        btningresar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btningresarActionPerformed(evt);
            }
        });

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel1.setText("ACCESO ADMINISTRADOR");

        jLabel2.setText("Usuario");

        jLabel3.setText("Contraseña");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(117, Short.MAX_VALUE)
                .addComponent(jLabel1)
                .addGap(108, 108, 108))
            .addGroup(layout.createSequentialGroup()
                .addGap(52, 52, 52)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 57, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, 149, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3)
                    .addComponent(txtContraseña, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btningresar))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel2)
                .addGap(18, 18, 18)
                .addComponent(txtUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 28, Short.MAX_VALUE)
                .addComponent(txtContraseña, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(27, 27, 27)
                .addComponent(btningresar)
                .addGap(49, 49, 49))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btningresarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btningresarActionPerformed
        String usuario = txtUsuario.getText().trim(); // Obtiene el texto del campo usuario eliminando espacios en blanco a los extremos
        String contraseña = new String(txtContraseña.getPassword()); // Extrae de forma segura el texto ingresado en el campo de contraseña

        // Valida si alguno de los campos obligatorios se encuentra vacío
        if (usuario.isEmpty() || contraseña.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Complete todos los campos"); // Muestra advertencia si hay campos vacíos
            return; // Detiene la ejecución del método
        }

        if (!btningresar.isEnabled()) {
            return; // Bloqueado por demasiados intentos fallidos
        }

        try {
            // Llama al controlador para verificar las credenciales consultando en la base de datos
            long inicio = System.nanoTime();
            Usuario autenticado = controlador.iniciarSesion(usuario, contraseña);
            Auditoria.tiempo("Inicio de sesión", inicio);

            // Si el método retorna un objeto usuario válido (las credenciales son correctas)...
            if (autenticado != null) {

                intentosFallidos = 0;
                Auditoria.establecerUsuario(autenticado.getNombreUsuario());
                Auditoria.info("Login correcto");
                JOptionPane.showMessageDialog(this,
                        "Bienvenido " + usuario); // Muestra un mensaje de bienvenida personalizado

                Administrador admin = new Administrador(); // Instancia la ventana principal del panel de administración
                admin.setVisible(true); // Muestra la ventana del administrador

                this.dispose(); // Cierra y destruye la ventana de Login actual

            } else { // Si el usuario o la contraseña no coinciden en la base de datos...

                JOptionPane.showMessageDialog(this,
                        "Usuario o contraseña incorrectos"); // Muestra mensaje de error de autenticación

                intentosFallidos++;
                Auditoria.alerta("Login fallido para el usuario '" + usuario + "' (intento " + intentosFallidos + ")");
                if (intentosFallidos >= MAX_INTENTOS) {
                    bloquearIngreso();
                }
                txtContraseña.setText(""); // Limpia el campo de contraseña por seguridad
                txtUsuario.requestFocus(); // Coloca el cursor nuevamente en el campo de usuario para reintentar

            }

        } catch (SQLException ex) {
            // Captura y muestra un mensaje emergente en caso de ocurrir un error de conexión o consulta SQL
            JOptionPane.showMessageDialog(this,
                    "Error al iniciar sesión\n" + ex.getMessage());
        }
    }//GEN-LAST:event_btningresarActionPerformed

    // Deshabilita el botón de ingreso durante 30 segundos tras 5 intentos fallidos
    private void bloquearIngreso() {
        btningresar.setEnabled(false);
        JOptionPane.showMessageDialog(this,
                "Demasiados intentos fallidos. Espere 30 segundos para volver a intentar.");
        javax.swing.Timer timer = new javax.swing.Timer(BLOQUEO_MS, e -> {
            intentosFallidos = 0;
            btningresar.setEnabled(true);
        });
        timer.setRepeats(false);
        timer.start();
    }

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
            java.util.logging.Logger.getLogger(Loginn.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(Loginn.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(Loginn.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(Loginn.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new Loginn().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btningresar;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JPasswordField txtContraseña;
    private javax.swing.JTextField txtUsuario;
    // End of variables declaration//GEN-END:variables
}
