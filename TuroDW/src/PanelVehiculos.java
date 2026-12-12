import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Locale;
import java.util.function.BiConsumer;

public class PanelVehiculos extends JPanel {

    public PanelVehiculos(
            Connection conexion,
            Consultas.Filtros filtros,
            BiConsumer<String, String> seleccionar
    ) throws SQLException {

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Tema.FONDO);
        setBorder(new EmptyBorder(0, 0, 15, 0));

        Map<String, Object> resumen =
                Consultas.consultar(
                        conexion,
                        Consultas.Funcion.RESUMEN_VEHICULOS,
                        filtros
                ).get(0);

        List<Map<String, Object>> marcas =
                categoria(conexion, filtros, "marca");

        List<Map<String, Object>> modelos =
                categoria(conexion, filtros, "modelo");

        List<Map<String, Object>> clases =
                categoria(conexion, filtros, "clase");

        List<Map<String, Object>> combustibles =
                categoria(conexion, filtros, "combustible");

        List<Map<String, Object>> transmisiones =
                categoria(conexion, filtros, "transmision");

        List<Map<String, Object>> inventario =
                Consultas.inventario(
                        conexion,
                        filtros.marca()
                );

        agregar(PanelResumen.encabezado(
                "Inteligencia sobre ruedas.",
                "Rendimiento, demanda y composición vehicular."
        ));

        agregar(PanelResumen.tarjetas(new String[][]{
                {
                        "Inventario actual",
                        PanelResumen.formato(
                                resumen.get("inventario_actual"), 0
                        ),
                        "Flota actual por marca"
                },
                {
                        "Vehículos reservados",
                        PanelResumen.formato(
                                resumen.get("vehiculos_reservados"), 0
                        ),
                        "Vehículos únicos de la selección"
                },
                {
                        "Marcas reservadas",
                        PanelResumen.formato(
                                resumen.get("marcas_reservadas"), 0
                        ),
                        "Marcas distintas de la selección"
                },
                {
                        "Vehículos activos",
                        PanelResumen.formato(
                                resumen.get("vehiculos_activos"), 0
                        ),
                        "Estado actual por marca"
                },
                {
                        "Vehículos retirados",
                        PanelResumen.formato(
                                resumen.get("vehiculos_retirados"), 0
                        ),
                        "Estado actual por marca"
                },
                {
                        "Modelos reservados",
                        PanelResumen.formato(
                                resumen.get("modelos_reservados"), 0
                        ),
                        "Modelos distintos de la selección"
                }
        }));

        agregar(Tema.etiqueta(
                filtros.marca() == null
                        ? "Top 3 · Marcas más reservadas"
                        : "Análisis de marca · " + filtros.marca(),
                19,
                Tema.TEXTO,
                Font.BOLD
        ));

        JPanel ranking = new JPanel(
                new GridLayout(0, 3, 12, 0)
        );

        ranking.setOpaque(false);

        if (filtros.marca() != null && !marcas.isEmpty()) {

            ranking.setLayout(new GridLayout(1, 1));

            ranking.add(tarjetaMarcaIndividual(marcas.get(0)));

        } else {

            for (int i = 0; i < Math.min(3, marcas.size()); i++) {

                ranking.add(tarjetaMarca(
                        marcas.get(i),
                        i + 1,
                        seleccionar
                ));
            }
        }

        if (marcas.isEmpty()) {

            ranking.add(Tema.etiqueta(
                    "No hay resultados para esta selección.",
                    14,
                    Tema.SECUNDARIO,
                    Font.PLAIN
            ));
        }

        agregar(ranking);

        agregar(PanelResumen.filaGraficos(
                Graficos.barras(
                        "Reservas por marca · Top 10",
                        PanelResumen.limitar(marcas, 10),
                        "categoria",
                        "total_reservas",
                        true,
                        dato -> seleccionar.accept("marca", dato)
                ),
                Graficos.barras(
                        "Modelos más reservados · Top 10",
                        PanelResumen.limitar(modelos, 10),
                        "categoria",
                        "total_reservas",
                        true,
                        null
                )
        ));

        agregar(PanelResumen.filaGraficos(
                Graficos.anillo(
                        "Reservas por combustible",
                        combustibles,
                        "categoria",
                        "total_reservas",
                        null
                ),
                Graficos.anillo(
                        "Estado actual del inventario",
                        inventario,
                        "estado",
                        "total_vehiculos",
                        null
                )
        ));

        agregar(PanelResumen.filaGraficos(
                Graficos.barras(
                        "Reservas por clase vehicular",
                        clases,
                        "categoria",
                        "total_reservas",
                        true,
                        null
                ),
                Graficos.anillo(
                        "Reservas por transmisión",
                        transmisiones,
                        "categoria",
                        "total_reservas",
                        null
                )
        ));

        agregar(Tema.etiqueta(
                "<html>Los indicadores del inventario actual "
                        + "responden únicamente al filtro de marca. "
                        + "Los indicadores históricos de reservas "
                        + "responden a todos los filtros.</html>",
                12,
                Tema.SECUNDARIO,
                Font.PLAIN
        ));
    }

    private List<Map<String, Object>> categoria(
            Connection conexion,
            Consultas.Filtros filtros,
            String categoria
    ) throws SQLException {

        return Consultas.consultar(
                conexion,
                Consultas.Funcion.VEHICULOS_CATEGORIA,
                filtros,
                categoria
        );
    }

    private JPanel tarjetaMarca(
            Map<String, Object> datos,
            int posicion,
            BiConsumer<String, String> seleccionar
    ) {

        String marca = String.valueOf(
                datos.get("categoria")
        );

        JPanel tarjeta = Tema.tarjeta();

        tarjeta.setLayout(
                new BoxLayout(tarjeta, BoxLayout.Y_AXIS)
        );

        Color color = switch (posicion) {
            case 1 -> Tema.DORADO;
            case 2 -> Tema.LAVANDA;
            default -> Tema.ROSA;
        };

        tarjeta.add(Tema.etiqueta(
                "0" + posicion + "  /  TOP MARCAS",
                11, color, Font.BOLD
        ));

        tarjeta.add(Box.createVerticalStrut(10));

        tarjeta.add(imagenMarca(marca));

        tarjeta.add(Box.createVerticalStrut(12));

        tarjeta.add(Tema.etiqueta(
                marca,
                23, Tema.TEXTO, Font.BOLD
        ));

        tarjeta.add(Box.createVerticalStrut(8));

        tarjeta.add(Tema.etiqueta(
                PanelResumen.formato(
                        datos.get("total_reservas"), 0
                ) + " reservas",
                20, color, Font.BOLD
        ));

        tarjeta.add(Box.createVerticalStrut(6));

        tarjeta.add(Tema.etiqueta(
                PanelResumen.moneda(
                        datos.get("ingresos_turo")
                ),
                18, Tema.TURQUESA, Font.BOLD
        ));

        tarjeta.add(Tema.etiqueta(
                "Ingresos netos de Turo",
                11, Tema.SECUNDARIO, Font.PLAIN
        ));

        tarjeta.add(Box.createVerticalStrut(12));

        JButton explorar = Tema.boton(
                "Explorar marca",
                Tema.SUPERFICIE,
                color
        );

        explorar.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        explorar.addActionListener(
                e -> seleccionar.accept("marca", marca)
        );

        tarjeta.add(explorar);

        return tarjeta;
    }

    private JComponent imagenMarca(String marca) {

        String archivo = marca.toLowerCase(Locale.ROOT)
                .replace(" ", "-");

        java.net.URL recurso =
                getClass().getResource(
                        "/imagenes/" + archivo + ".png"
                );

        Image imagen = recurso == null
                ? null
                : new ImageIcon(recurso).getImage();

        JPanel panel = new JPanel() {

            @Override
            protected void paintComponent(Graphics g) {

                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(Tema.SUPERFICIE);

                g2.fillRoundRect(
                        0, 0, getWidth(), getHeight(),
                        16, 16
                );

                if (imagen != null
                        && imagen.getWidth(null) > 0
                        && imagen.getHeight(null) > 0) {

                    double escala = Math.min(
                            (double) getWidth()
                                    / imagen.getWidth(null),
                            (double) getHeight()
                                    / imagen.getHeight(null)
                    );

                    int ancho = (int) (
                            imagen.getWidth(null) * escala
                    );

                    int alto = (int) (
                            imagen.getHeight(null) * escala
                    );

                    g2.drawImage(
                            imagen,
                            (getWidth() - ancho) / 2,
                            (getHeight() - alto) / 2,
                            ancho, alto, null
                    );

                } else {

                    g2.translate(
                            getWidth() / 2 - 70,
                            getHeight() / 2 - 30
                    );

                    g2.setColor(Tema.LAVANDA);

                    g2.fillRoundRect(
                            5, 22, 130, 27, 17, 17
                    );

                    g2.fillRoundRect(
                            32, 3, 78, 34, 20, 20
                    );

                    g2.setColor(Tema.SUPERFICIE);

                    g2.fillRoundRect(
                            40, 9, 62, 17, 10, 10
                    );

                    g2.setColor(Tema.FONDO);

                    g2.fillOval(20, 36, 27, 27);
                    g2.fillOval(95, 36, 27, 27);
                }

                g2.dispose();
            }
        };

        panel.setOpaque(false);

        panel.setPreferredSize(
                new Dimension(220, 135)
        );

        panel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 135)
        );

        panel.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        return panel;
    }

    private void agregar(JComponent componente) {

        componente.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        Dimension preferido =
                componente.getPreferredSize();

        componente.setMaximumSize(
                new Dimension(
                        Integer.MAX_VALUE,
                        preferido.height
                )
        );

        add(componente);
        add(Box.createVerticalStrut(14));
    }
    private JPanel tarjetaMarcaIndividual(
            java.util.Map<String, Object> datos
    ) {

        String marca = String.valueOf(datos.get("categoria"));

        JPanel tarjeta = Tema.tarjeta();
        tarjeta.setLayout(new java.awt.GridLayout(1, 2, 28, 0));

        JPanel izquierda = Tema.panel(Tema.TARJETA);
        izquierda.setLayout(new java.awt.BorderLayout(0, 8));

        javax.swing.JComponent foto = imagenMarca(marca);

        foto.setPreferredSize(new java.awt.Dimension(460, 260));

        izquierda.add(foto, java.awt.BorderLayout.CENTER);

        izquierda.add(
                Tema.etiqueta(
                        "Imagen referencial",
                        12,
                        Tema.SECUNDARIO,
                        java.awt.Font.PLAIN
                ),
                java.awt.BorderLayout.SOUTH
        );

        JPanel derecha = Tema.panel(Tema.TARJETA);

        derecha.setLayout(new BoxLayout(derecha, BoxLayout.Y_AXIS));

        derecha.add(Box.createVerticalGlue());

        derecha.add(Tema.etiqueta(
                "MARCA SELECCIONADA",
                14, Tema.LAVANDA, java.awt.Font.BOLD
        ));

        derecha.add(Box.createVerticalStrut(12));

        derecha.add(Tema.etiqueta(
                marca,
                42, Tema.TEXTO, java.awt.Font.BOLD
        ));

        derecha.add(Box.createVerticalStrut(24));

        derecha.add(Tema.etiqueta(
                PanelResumen.formato(
                        datos.get("total_reservas"), 0
                ),
                36, Tema.DORADO, java.awt.Font.BOLD
        ));

        derecha.add(Tema.etiqueta(
                "Reservas registradas",
                15, Tema.SECUNDARIO, java.awt.Font.PLAIN
        ));

        derecha.add(Box.createVerticalStrut(20));

        derecha.add(Tema.etiqueta(
                PanelResumen.moneda(datos.get("ingresos_turo")),
                30, Tema.TURQUESA, java.awt.Font.BOLD
        ));

        derecha.add(Tema.etiqueta(
                "Ingresos netos de Turo",
                15, Tema.SECUNDARIO, java.awt.Font.PLAIN
        ));

        derecha.add(Box.createVerticalGlue());

        tarjeta.add(izquierda);
        tarjeta.add(derecha);

        return tarjeta;
    }
}
