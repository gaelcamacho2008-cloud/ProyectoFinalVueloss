package vista;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import modelo.SeccionCabina;

/**
 * Dibuja el mapa de asientos de un avión (Primera, Segunda y Económica).
 * Lo usan GestionAviones y CrearAvion para no repetir el código de dibujo:
 * las pantallas leen el formulario y esta clase solo se encarga de dibujar.
 */
public final class PanelCabina {

    private static final String CLASE_PRIMERA = "Primera";
    private static final String CLASE_SEGUNDA = "Segunda";

    // Clase de utilidad: no se instancia
    private PanelCabina() {
    }

    /**
     * Dibuja el mapa de asientos dentro del panel recibido, en dos grupos:
     * "Primera y Segunda Clase" (si hay alguna de las dos) y "Clase Económica".
     * La numeración de filas es continua para todo el avión.
     *
     * @param pnlCabina panel donde se dibuja (se limpia antes de dibujar)
     * @param secciones secciones de cabina a dibujar
     * @param tituloPrimeraYSegunda título del grupo de Primera y Segunda clase
     */
    public static void configurar(JPanel pnlCabina, List<SeccionCabina> secciones, String tituloPrimeraYSegunda) {

        pnlCabina.removeAll();
        pnlCabina.setLayout(new javax.swing.BoxLayout(pnlCabina, javax.swing.BoxLayout.Y_AXIS));

        List<SeccionCabina> primeraYSegunda = new ArrayList<>();
        List<SeccionCabina> economica = new ArrayList<>();

        for (SeccionCabina s : secciones) {
            if (CLASE_PRIMERA.equals(s.getNombreClase()) || CLASE_SEGUNDA.equals(s.getNombreClase())) {
                primeraYSegunda.add(s);
            } else {
                economica.add(s);
            }
        }

        // Contador de fila compartido: la numeración de asientos sigue
        // siendo continua para todo el avión aunque se agrupen en 2 paneles.
        int[] filaGlobal = {1};

        if (!primeraYSegunda.isEmpty()) {
            JPanel pnlGrupo = crearPanelGrupo(tituloPrimeraYSegunda, primeraYSegunda, filaGlobal);
            pnlGrupo.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
            pnlCabina.add(pnlGrupo);
            pnlCabina.add(javax.swing.Box.createVerticalStrut(15));
        }

        if (!economica.isEmpty()) {
            JPanel pnlGrupo = crearPanelGrupo("Clase Económica", economica, filaGlobal);
            pnlGrupo.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
            pnlCabina.add(pnlGrupo);
        }

        pnlCabina.revalidate();
        pnlCabina.repaint();
    }

    // =====================================================
    // ESTILO VISUAL POR CLASE
    // (asientos grandes en Primera, medianos en Segunda,
    //  pequeños y compactos en Económica)
    // =====================================================

    private static Dimension tamanoAsiento(String clase) {
        switch (clase) {
            case CLASE_PRIMERA:
                return new Dimension(72, 56);
            case CLASE_SEGUNDA:
                return new Dimension(58, 44);
            default:
                return new Dimension(42, 32);
        }
    }

    private static Color colorAsiento(String clase) {
        switch (clase) {
            case CLASE_PRIMERA:
                return new Color(224, 225, 221);   // dorado
            case CLASE_SEGUNDA:
                return new Color(224, 225, 221);  // azul claro
            default:
                return new Color(119, 141, 169);  // verde suave
        }
    }

    private static int tamanoLetraAsiento(String clase) {
        switch (clase) {
            case CLASE_PRIMERA:
                return 15;
            case CLASE_SEGUNDA:
                return 12;
            default:
                return 10;
        }
    }

    private static Color colorTituloSeccion(String clase) {
        switch (clase) {
            case CLASE_PRIMERA:
                return new Color(27, 38, 59);
            case CLASE_SEGUNDA:
                return new Color(65, 90, 119);
            default:
                return new Color(13, 27, 42);
        }
    }

    /**
     * Arma un panel con borde y título (ej. "Primera y Segunda Clase") que
     * contiene la grilla de asientos de una o varias secciones seguidas,
     * cada una con sus letras de columna y sus filas numeradas. filaGlobal
     * es compartido entre paneles para que la numeración de asientos no se
     * reinicie de un grupo a otro.
     */
    private static JPanel crearPanelGrupo(String tituloGrupo, List<SeccionCabina> grupo, int[] filaGlobal) {

        JPanel contenedor = new JPanel();
        contenedor.setLayout(new GridBagLayout());
        contenedor.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(new Color(65, 90, 119)),
                        tituloGrupo,
                        javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
                        javax.swing.border.TitledBorder.DEFAULT_POSITION,
                        new Font("Arial", Font.BOLD, 14)
                ),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(3, 3, 3, 3);

        int filaPanel = 0;

        for (SeccionCabina seccion : grupo) {

            String distribucion = seccion.getDistribucion();
            Dimension tamano = tamanoAsiento(seccion.getNombreClase());
            Color color = colorAsiento(seccion.getNombreClase());
            int tamanoLetra = tamanoLetraAsiento(seccion.getNombreClase());

            // ---- Subtítulo de la clase (solo si el grupo tiene más de una) ----
            if (grupo.size() > 1) {
                gbc.gridx = 0;
                gbc.gridy = filaPanel++;
                gbc.gridwidth = distribucion.length() + 1;

                JLabel lblClase = new JLabel(
                        seccion.getNombreClase().toUpperCase()
                        + "  (" + seccion.totalAsientos() + " asientos)"
                );
                lblClase.setFont(new Font("Arial", Font.BOLD, 13));
                lblClase.setForeground(colorTituloSeccion(seccion.getNombreClase()));
                contenedor.add(lblClase, gbc);

                gbc.gridwidth = 1;
            }

            // ---- Letras de columna ----
            gbc.gridy = filaPanel++;

            for (int c = 0; c < distribucion.length(); c++) {

                gbc.gridx = c + 1;
                char letra = distribucion.charAt(c);

                if (letra == '-') {
                    JLabel pasillo = new JLabel("");
                    pasillo.setPreferredSize(new Dimension(28, 26));
                    contenedor.add(pasillo, gbc);
                } else {
                    JLabel lbl = new JLabel(String.valueOf(letra), SwingConstants.CENTER);
                    lbl.setPreferredSize(new Dimension(tamano.width, 26));
                    lbl.setFont(new Font("Arial", Font.BOLD, 13));
                    contenedor.add(lbl, gbc);
                }
            }

            // ---- Filas de asientos de esta sección ----
            for (int f = 0; f < seccion.getFilas(); f++) {

                gbc.gridy = filaPanel++;
                gbc.gridx = 0;

                JLabel numero = new JLabel(String.valueOf(filaGlobal[0]), SwingConstants.CENTER);
                numero.setPreferredSize(new Dimension(30, tamano.height));
                numero.setFont(new Font("Arial", Font.BOLD, 12));
                contenedor.add(numero, gbc);

                for (int c = 0; c < distribucion.length(); c++) {

                    gbc.gridx = c + 1;
                    char letra = distribucion.charAt(c);

                    if (letra == '-') {
                        JLabel pasillo = new JLabel("");
                        pasillo.setPreferredSize(new Dimension(28, tamano.height));
                        contenedor.add(pasillo, gbc);
                    } else {
                        JLabel asiento = new JLabel(filaGlobal[0] + String.valueOf(letra), SwingConstants.CENTER);
                        asiento.setPreferredSize(tamano);
                        asiento.setOpaque(true);
                        asiento.setBackground(color);
                        asiento.setFont(new Font("Arial", Font.BOLD, tamanoLetra));
                        asiento.setBorder(BorderFactory.createLineBorder(new Color(13, 27, 42)));
                        contenedor.add(asiento, gbc);
                    }
                }

                filaGlobal[0]++;
            }

            // ---- Espacio entre clases del mismo grupo ----
            gbc.gridx = 0;
            gbc.gridy = filaPanel++;
            gbc.gridwidth = distribucion.length() + 1;
            JLabel espacio = new JLabel(" ");
            espacio.setPreferredSize(new Dimension(10, 12));
            contenedor.add(espacio, gbc);
            gbc.gridwidth = 1;
        }

        return contenedor;
    }
}
