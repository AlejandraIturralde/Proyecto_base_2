import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.temporal.ChronoUnit;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.BiConsumer;

public class PanelResumen extends JPanel {

    public PanelResumen(
            Connection conexion,
            Consultas.Filtros filtros,
            BiConsumer<String, String> seleccionar
    ) throws SQLException {

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Tema.FONDO);

        setBorder(new EmptyBorder(0, 0, 15, 0));

        Map<String, Object> resumen = Consultas.consultar(
                conexion,
                Consultas.Funcion.RESUMEN_RESERVAS,
                filtros
        ).get(0);

        List<Map<String, Object>> estados =
                Consultas.consultar(
                        conexion,
                        Consultas.Funcion.RESERVAS_ESTADO,
                        filtros
                );

        String granularidad = granularidad(filtros);

        List<Map<String, Object>> tendencia =
                Consultas.consultar(
                        conexion,
                        Consultas.Funcion.TENDENCIA_RESERVAS,
                        filtros,
                        granularidad
                );

        String nivel = filtros.pais() == null
                ? "pais"
                : filtros.region() == null
                ? "region"
                : "ciudad";

        List<Map<String, Object>> geografia =
                Consultas.consultar(
                        conexion,
                        Consultas.Funcion.GEOGRAFIA,
                        filtros,
                        nivel
                );

        List<Map<String, Object>> anual =
                Consultas.consultar(
                        conexion,
                        Consultas.Funcion.TENDENCIA_RESERVAS,
                        filtros,
                        "anio"
                );

        agregar(encabezado(
                "El negocio, desde otra perspectiva.",
                "Análisis estratégico de reservas y demanda."
        ));

        agregar(tarjetas(new String[][]{
                {
                        "Total de reservas",
                        formato(resumen.get("total_reservas"), 0),
                        "Todos los estados seleccionados"
                },
                {
                        "Viajes finalizados",
                        formato(resumen.get("viajes_finalizados"), 0),
                        "Reservas completadas"
                },
                {
                        "Tasa de cancelación",
                        unidad(resumen.get("tasa_cancelacion"), " %"),
                        "Proporción de reservas canceladas"
                },
                {
                        "Duración prevista promedio",
                        unidad(resumen.get("duracion_promedio"), " h"),
                        "Duración planificada"
                },
                {
                        "Anticipación promedio",
                        unidad(resumen.get("anticipacion_promedio"), " h"),
                        "Tiempo previo al inicio"
                },
                {
                        "Extras cotizados",
                        formato(resumen.get("total_extras"), 0),
                        "Unidades de extras"
                }
        }));

        agregar(filaGraficos(
                Graficos.lineas(
                        "Evolución de reservas",
                        tendencia,
                        "periodo",
                        new String[]{"total_reservas"},
                        new String[]{"Reservas"}
                ),
                Graficos.anillo(
                        "Distribución por estado",
                        estados,
                        "estado",
                        "total_reservas",
                        dato -> seleccionar.accept("estado", dato)
                )
        ));

        agregar(filaGraficos(
                Graficos.barras(
                        "Demanda por " + nivel + " · Top 10",
                        limitar(geografia, 10),
                        "ubicacion",
                        "total_reservas",
                        true,
                        dato -> seleccionar.accept(nivel, dato)
                ),
                Graficos.barras(
                        "Reservas por año",
                        anual,
                        "periodo",
                        "total_reservas",
                        false,
                        null
                )
        ));
    }

    public static String granularidad(
            Consultas.Filtros filtros
    ) {

        if (filtros.desde() == null
                || filtros.hasta() == null) {
            return "trimestre";
        }

        long dias = ChronoUnit.DAYS.between(
                filtros.desde(),
                filtros.hasta()
        );

        if (dias <= 31) {
            return "dia";
        }

        if (dias <= 100) {
            return "semana";
        }

        if (dias <= 730) {
            return "mes";
        }

        return "trimestre";
    }

    public static JPanel encabezado(
            String titulo,
            String descripcion
    ) {

        JPanel panel = new JPanel() {

            @Override
            protected void paintComponent(Graphics g) {

                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setPaint(new GradientPaint(
                        0, 0, Color.decode("#492093"),
                        getWidth(), getHeight(),
                        Color.decode("#9855E4")
                ));

                g2.fillRoundRect(
                        0, 0, getWidth(), getHeight(), 24, 24
                );

                g2.setColor(new Color(255, 255, 255, 18));

                g2.fillOval(
                        getWidth() - 170, -80, 250, 250
                );

                g2.fillOval(
                        getWidth() - 110, -30, 180, 180
                );

                g2.dispose();
            }
        };

        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(20, 24, 20, 24));

        panel.add(Tema.etiqueta(
                "TURO  /  BUSINESS INTELLIGENCE",
                11, Color.decode("#E2D0FF"), Font.BOLD
        ));

        panel.add(Box.createVerticalStrut(7));

        panel.add(Tema.etiqueta(
                titulo, 25, Color.WHITE, Font.BOLD
        ));

        panel.add(Box.createVerticalStrut(6));

        panel.add(Tema.etiqueta(
                descripcion, 13,
                Color.decode("#E2D0FF"), Font.PLAIN
        ));

        return panel;
    }

    public static JPanel tarjetas(String[][] datos) {

        int columnas = datos.length == 4 ? 2 : 3;

        JPanel panel = new JPanel(
                new GridLayout(0, columnas, 12, 12)
        );

        panel.setOpaque(false);

        for (int i = 0; i < datos.length; i++) {

            Color color = Tema.PALETA[i % Tema.PALETA.length];

            JPanel tarjeta = Tema.tarjeta();

            tarjeta.setLayout(
                    new BoxLayout(tarjeta, BoxLayout.Y_AXIS)
            );

            JPanel superior = new JPanel(
                    new BorderLayout(10, 0)
            );

            superior.setOpaque(false);

            JLabel titulo = Tema.etiqueta(
                    datos[i][0],
                    13,
                    Tema.SECUNDARIO,
                    Font.BOLD
            );

            JLabel icono = new JLabel(
                    new IconosKPI(datos[i][0], color)
            );

            superior.add(titulo, BorderLayout.CENTER);
            superior.add(icono, BorderLayout.EAST);

            superior.setAlignmentX(Component.LEFT_ALIGNMENT);

            superior.setMaximumSize(
                    new Dimension(Integer.MAX_VALUE, 40)
            );

            int tamano = datos[i][1].length() > 14 ? 24 : 30;

            JLabel valor = Tema.etiqueta(
                    datos[i][1],
                    tamano,
                    color,
                    Font.BOLD
            );

            JLabel descripcion = Tema.etiqueta(
                    datos[i][2],
                    12,
                    Tema.SECUNDARIO,
                    Font.PLAIN
            );

            valor.setAlignmentX(Component.LEFT_ALIGNMENT);
            descripcion.setAlignmentX(Component.LEFT_ALIGNMENT);

            tarjeta.add(superior);
            tarjeta.add(Box.createVerticalStrut(10));
            tarjeta.add(valor);
            tarjeta.add(Box.createVerticalStrut(5));
            tarjeta.add(descripcion);

            panel.add(tarjeta);
        }

        return panel;
    }

    public static JPanel filaGraficos(
            JComponent primero,
            JComponent segundo
    ) {

        JPanel panel = new JPanel(
                new GridLayout(1, 2, 12, 0)
        );

        panel.setOpaque(false);

        panel.add(contenedorGrafico(primero));
        panel.add(contenedorGrafico(segundo));

        return panel;
    }

    public static JPanel contenedorGrafico(
            JComponent grafico
    ) {

        JPanel panel = Tema.tarjeta();

        panel.setLayout(new BorderLayout());

        panel.setBorder(
                new EmptyBorder(10, 10, 10, 10)
        );

        panel.add(grafico, BorderLayout.CENTER);

        return panel;
    }

    public void agregar(JComponent componente) {

        componente.setAlignmentX(Component.LEFT_ALIGNMENT);

        Dimension preferido = componente.getPreferredSize();

        componente.setMaximumSize(
                new Dimension(
                        Integer.MAX_VALUE,
                        preferido.height
                )
        );

        add(componente);
        add(Box.createVerticalStrut(14));
    }

    public static List<Map<String, Object>> limitar(
            List<Map<String, Object>> datos,
            int limite
    ) {

        return datos.subList(
                0, Math.min(limite, datos.size())
        );
    }

    public static String formato(
            Object valor,
            int decimales
    ) {

        if (!(valor instanceof Number numero)) {
            return "—";
        }

        NumberFormat formato =
                NumberFormat.getNumberInstance(
                        Locale.forLanguageTag("es-EC")
                );

        formato.setMinimumFractionDigits(decimales);
        formato.setMaximumFractionDigits(decimales);

        return formato.format(numero);
    }

    public static String unidad(
            Object valor,
            String unidad
    ) {

        return valor == null
                ? "—"
                : formato(valor, 2) + unidad;
    }

    public static String moneda(Object valor) {

        return valor == null
                ? "—"
                : "$ " + formato(valor, 2);
    }
}
