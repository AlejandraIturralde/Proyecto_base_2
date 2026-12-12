import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.Connection;
import java.sql.SQLException;

public class VentanaPrincipal extends JFrame {

    private final Connection conexion;
    private final PanelFiltros filtros;
    private final JPanel contenido;
    private final JScrollPane desplazamiento;
    private final JLabel titulo;
    private final JLabel subtitulo;

    private final JButton[] botones = new JButton[5];

    private final String[] modulos = {
            "Resumen general",
            "Finanzas",
            "Vehículos",
            "Usuarios y experiencia",
            "Reportes"
    };

    private int moduloActual = 0;

    private String tipoReporte = "Resumen ejecutivo";

    public VentanaPrincipal(
            Connection conexion
    ) throws SQLException {

        this.conexion = conexion;

        setTitle("TuroDW | Business Intelligence");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1440, 900);
        setMinimumSize(new Dimension(1050, 700));
        setLocationRelativeTo(null);

        JPanel principal = Tema.panel(Tema.FONDO);

        principal.setLayout(new BorderLayout());

        setContentPane(principal);

        principal.add(
                crearMenu(),
                BorderLayout.WEST
        );

        JPanel area = Tema.panel(Tema.FONDO);

        area.setLayout(new BorderLayout(0, 14));

        area.setBorder(
                new EmptyBorder(20, 24, 15, 24)
        );

        JPanel superior = new JPanel();

        superior.setOpaque(false);

        superior.setLayout(
                new BoxLayout(superior, BoxLayout.Y_AXIS)
        );

        JPanel encabezado = new JPanel(
                new BorderLayout()
        );

        encabezado.setOpaque(false);

        JPanel textos = new JPanel();

        textos.setOpaque(false);

        textos.setLayout(
                new BoxLayout(textos, BoxLayout.Y_AXIS)
        );

        subtitulo = Tema.etiqueta(
                "TURO  /  ANALYTICS",
                11,
                Tema.SECUNDARIO,
                Font.BOLD
        );

        titulo = Tema.etiqueta(
                "Resumen general",
                29,
                Tema.TEXTO,
                Font.BOLD
        );

        textos.add(subtitulo);
        textos.add(Box.createVerticalStrut(5));
        textos.add(titulo);

        encabezado.add(
                textos,
                BorderLayout.WEST
        );



        encabezado.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        superior.add(encabezado);

        superior.add(Box.createVerticalStrut(18));

        filtros = new PanelFiltros(
                conexion,
                this::actualizar
        );

        filtros.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        superior.add(filtros);

        area.add(
                superior,
                BorderLayout.NORTH
        );

        class ContenidoAdaptable extends JPanel implements Scrollable {

            @Override
            public Dimension getPreferredScrollableViewportSize() {
                return getPreferredSize();
            }

            @Override
            public int getScrollableUnitIncrement(
                    Rectangle visibleRect,
                    int orientation,
                    int direction
            ) {
                return 22;
            }

            @Override
            public int getScrollableBlockIncrement(
                    Rectangle visibleRect,
                    int orientation,
                    int direction
            ) {
                return Math.max(22, visibleRect.height - 22);
            }

            @Override
            public boolean getScrollableTracksViewportWidth() {
                return true;
            }

            @Override
            public boolean getScrollableTracksViewportHeight() {
                return false;
            }
        }

        contenido = new ContenidoAdaptable();
        contenido.setBackground(Tema.FONDO);

        contenido.setLayout(
                new BorderLayout()
        );

        desplazamiento = new JScrollPane(contenido);

        desplazamiento.setBorder(null);

        desplazamiento.getViewport()
                .setBackground(Tema.FONDO);

        desplazamiento.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        desplazamiento.getVerticalScrollBar()
                .setUnitIncrement(22);

        area.add(
                desplazamiento,
                BorderLayout.CENTER
        );

        principal.add(
                area,
                BorderLayout.CENTER
        );

        addWindowListener(
                new WindowAdapter() {

                    @Override
                    public void windowClosed(WindowEvent e) {

                        try {
                            conexion.close();
                        } catch (SQLException ex) {
                            System.err.println(ex.getMessage());
                        }
                    }
                }
        );

        mostrarModulo(0);

        setExtendedState(JFrame.MAXIMIZED_BOTH);
    }

    private JPanel crearMenu() {

        JPanel menu = Tema.panel(Tema.LATERAL);

        menu.setPreferredSize(
                new Dimension(225, 0)
        );

        menu.setLayout(
                new BoxLayout(menu, BoxLayout.Y_AXIS)
        );

        menu.setBorder(
                new EmptyBorder(25, 15, 20, 15)
        );

        JComponent logo = crearLogo();

        logo.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        menu.add(logo);

        menu.add(Box.createVerticalStrut(10));

        menu.add(Tema.etiqueta(
                "DATA WAREHOUSE",
                11,
                Tema.LAVANDA,
                Font.BOLD
        ));

        menu.add(Tema.etiqueta(
                "Business Intelligence",
                12,
                Tema.SECUNDARIO,
                Font.PLAIN
        ));

        menu.add(Box.createVerticalStrut(35));

        menu.add(Tema.etiqueta(
                "ANÁLISIS DEL NEGOCIO",
                10,
                Tema.SECUNDARIO,
                Font.BOLD
        ));

        menu.add(Box.createVerticalStrut(15));

        for (int i = 0; i < modulos.length; i++) {

            final int indice = i;

            JButton boton = Tema.boton(
                    i == 3 ? "Usuarios" : modulos[i],
                    Tema.LATERAL,
                    Tema.SECUNDARIO
            );

            boton.setIcon(new Icon() {

                @Override
                public int getIconWidth() {
                    return 22;
                }

                @Override
                public int getIconHeight() {
                    return 22;
                }

                @Override
                public void paintIcon(
                        Component c,
                        Graphics g,
                        int x,
                        int y
                ) {

                    Graphics2D g2 = (Graphics2D) g.create();

                    g2.translate(x, y);

                    g2.setRenderingHint(
                            RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON
                    );

                    g2.setColor(c.getForeground());

                    g2.setStroke(new BasicStroke(
                            1.7f,
                            BasicStroke.CAP_ROUND,
                            BasicStroke.JOIN_ROUND
                    ));

                    switch (indice) {

                        case 0 -> {
                            g2.drawRoundRect(2, 2, 7, 7, 2, 2);
                            g2.drawRoundRect(13, 2, 7, 7, 2, 2);
                            g2.drawRoundRect(2, 13, 7, 7, 2, 2);
                            g2.drawRoundRect(13, 13, 7, 7, 2, 2);
                        }

                        case 1 -> {
                            g2.drawRoundRect(2, 5, 18, 14, 4, 4);
                            g2.drawRoundRect(13, 9, 8, 6, 2, 2);
                            g2.fillOval(15, 11, 2, 2);
                            g2.drawLine(5, 5, 16, 2);
                        }

                        case 2 -> {
                            g2.drawRoundRect(2, 9, 18, 9, 4, 4);
                            g2.drawLine(5, 9, 7, 4);
                            g2.drawLine(7, 4, 15, 4);
                            g2.drawLine(15, 4, 17, 9);
                            g2.drawLine(5, 18, 5, 21);
                            g2.drawLine(17, 18, 17, 21);
                            g2.drawLine(5, 13, 7, 13);
                            g2.drawLine(15, 13, 17, 13);
                        }

                        case 3 -> {
                            g2.drawOval(4, 2, 7, 7);
                            g2.drawArc(1, 11, 13, 12, 0, 180);
                            g2.drawArc(12, 3, 7, 7, -90, 180);
                            g2.drawArc(13, 12, 8, 10, 0, 90);
                        }

                        case 4 -> {
                            g2.drawRoundRect(4, 2, 15, 18, 3, 3);
                            g2.drawLine(8, 7, 15, 7);
                            g2.drawLine(8, 16, 8, 12);
                            g2.drawLine(11, 16, 11, 10);
                            g2.drawLine(15, 16, 15, 12);
                        }
                    }

                    g2.dispose();
                }
            });

            boton.setIconTextGap(12);

            boton.setHorizontalAlignment(
                    SwingConstants.LEFT
            );

            boton.setAlignmentX(
                    Component.LEFT_ALIGNMENT
            );

            boton.setMaximumSize(
                    new Dimension(Integer.MAX_VALUE, 46)
            );

            boton.setPreferredSize(
                    new Dimension(195, 46)
            );

            boton.addActionListener(
                    e -> mostrarModulo(indice)
            );

            botones[i] = boton;

            menu.add(boton);

            menu.add(Box.createVerticalStrut(7));
        }

        menu.add(Box.createVerticalGlue());

        JSeparator separador = new JSeparator();

        separador.setForeground(Tema.BORDE);

        separador.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 1)
        );

        menu.add(separador);

        menu.add(Box.createVerticalStrut(18));

        return menu;
    }

    private JComponent crearLogo() {

        JPanel logo = new JPanel() {

            @Override
            protected void paintComponent(Graphics g) {

                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(Color.WHITE);

                int[] x = {0, 117, 137, 117, 0};
                int[] y = {0, 0, 22, 44, 44};

                g2.fillPolygon(x, y, 5);

                g2.setColor(Tema.LATERAL);

                g2.setFont(
                        new Font(
                                "Segoe UI",
                                Font.BOLD,
                                30
                        )
                );

                g2.drawString("TURO", 12, 33);

                g2.dispose();
            }
        };

        logo.setOpaque(false);

        logo.setPreferredSize(
                new Dimension(145, 44)
        );

        logo.setMaximumSize(
                new Dimension(145, 44)
        );

        return logo;
    }

    private void mostrarModulo(int indice) {

        moduloActual = indice;

        titulo.setText(modulos[indice]);

        for (int i = 0; i < botones.length; i++) {

            botones[i].setBackground(
                    i == indice
                            ? Tema.MORADO
                            : Tema.LATERAL
            );

            botones[i].setForeground(
                    i == indice
                            ? Color.WHITE
                            : Tema.SECUNDARIO
            );
        }

        actualizar();
    }

    private void actualizar() {

        try {

            Consultas.Filtros seleccion =
                    filtros.obtenerFiltros();

            JComponent pantalla;

            switch (moduloActual) {

                case 0 -> pantalla = new PanelResumen(
                        conexion,
                        seleccion,
                        filtros::seleccionar
                );

                case 1 -> pantalla = new PanelFinanzas(
                        conexion,
                        seleccion,
                        filtros::seleccionar
                );

                case 2 -> pantalla = new PanelVehiculos(
                        conexion,
                        seleccion,
                        filtros::seleccionar
                );

                case 3 -> pantalla = new PanelUsuarios(
                        conexion,
                        seleccion
                );

                case 4 -> pantalla = new PanelReportes(
                        conexion,
                        seleccion,
                        tipoReporte,
                        tipo -> tipoReporte = tipo
                );

                default -> pantalla =
                        pantallaPendiente();
            }

            contenido.removeAll();

            contenido.add(
                    pantalla,
                    BorderLayout.CENTER
            );

            contenido.revalidate();
            contenido.repaint();

            SwingUtilities.invokeLater(
                    () -> desplazamiento
                            .getVerticalScrollBar()
                            .setValue(0)
            );

        } catch (SQLException | IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Error al cargar información",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private JPanel pantallaPendiente() {

        JPanel panel = Tema.panel(Tema.FONDO);

        panel.setLayout(
                new BorderLayout()
        );

        panel.add(
                PanelResumen.encabezado(
                        modulos[moduloActual],
                        "Módulo en desarrollo."
                ),
                BorderLayout.NORTH
        );

        return panel;
    }
}