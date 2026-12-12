import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import org.jfree.chart.ChartPanel;

public class PanelUsuarios extends JPanel {

    public PanelUsuarios(
            Connection conexion,
            Consultas.Filtros filtros
    ) throws SQLException {

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Tema.FONDO);
        setBorder(new EmptyBorder(0, 0, 15, 0));

        Map<String, Object> resumen =
                Consultas.consultar(
                        conexion,
                        Consultas.Funcion.RESUMEN_USUARIOS,
                        filtros
                ).get(0);

        List<Map<String, Object>> viajeros =
                categoria(conexion, filtros, "viajero");

        List<Map<String, Object>> anfitriones =
                categoria(conexion, filtros, "anfitrion");

        List<Map<String, Object>> allStar =
                categoria(conexion, filtros, "all_star");

        List<Map<String, Object>> reclamos =
                categoria(conexion, filtros, "reclamos");

        List<Map<String, Object>> calificaciones =
                Consultas.consultar(
                        conexion,
                        Consultas.Funcion.TENDENCIA_CALIFICACIONES,
                        filtros,
                        PanelResumen.granularidad(filtros)
                );

        agregar(PanelResumen.encabezado(
                "Las personas detrás de cada viaje.",
                "Comportamiento, fidelización y experiencia."
        ));

        agregar(PanelResumen.tarjetas(new String[][]{
                {
                        "Viajeros únicos",
                        PanelResumen.formato(
                                resumen.get("viajeros_distintos"), 0
                        ),
                        "Viajeros con reservas"
                },
                {
                        "Anfitriones únicos",
                        PanelResumen.formato(
                                resumen.get("anfitriones_distintos"), 0
                        ),
                        "Anfitriones con reservas"
                },
                {
                        "Viajeros recurrentes",
                        PanelResumen.formato(
                                resumen.get("viajeros_recurrentes"), 0
                        ),
                        "Dos o más reservas en la selección"
                },
                {
                        "Calificación promedio",
                        PanelResumen.unidad(
                                resumen.get("calificacion_promedio"),
                                " / 5"
                        ),
                        "Promedio ponderado de reseñas"
                },
                {
                        "Total de reseñas",
                        PanelResumen.formato(
                                resumen.get("total_resenas"), 0
                        ),
                        "Reseñas de viajes"
                },
                {
                        "Total de reclamos",
                        PanelResumen.formato(
                                resumen.get("total_reclamos"), 0
                        ),
                        "Reclamos asociados a reservas"
                }
        }));

        agregar(PanelResumen.filaGraficos(
                Graficos.barras(
                        "Viajeros con más reservas · Top 10",
                        PanelResumen.limitar(viajeros, 10),
                        "categoria",
                        "total_reservas",
                        true,
                        null
                ),
                Graficos.barras(
                        "Anfitriones con más reservas · Top 10",
                        PanelResumen.limitar(anfitriones, 10),
                        "categoria",
                        "total_reservas",
                        true,
                        null
                )
        ));

        ChartPanel graficoCalificaciones =
                Graficos.lineas(
                        "Evolución de las calificaciones",
                        calificaciones,
                        "periodo",
                        new String[]{"calificacion_promedio"},
                        new String[]{"Calificación promedio"}
                );

        graficoCalificaciones.getChart()
                .getCategoryPlot()
                .getRangeAxis()
                .setRange(0, 5);

        agregar(PanelResumen.filaGraficos(
                graficoCalificaciones,
                Graficos.barras(
                        "Evolución del número de reseñas",
                        calificaciones,
                        "periodo",
                        "total_resenas",
                        false,
                        null
                )
        ));

        agregar(PanelResumen.filaGraficos(
                Graficos.anillo(
                        "Reservas por tipo de anfitrión",
                        allStar,
                        "categoria",
                        "total_reservas",
                        null
                ),
                Graficos.anillo(
                        "Reservas con y sin reclamos",
                        reclamos,
                        "categoria",
                        "total_reservas",
                        null
                )
        ));

        JPanel nota = Tema.tarjeta();

        nota.setLayout(
                new BoxLayout(nota, BoxLayout.Y_AXIS)
        );

        nota.add(Tema.etiqueta(
                "Criterios de experiencia",
                14,
                Tema.LAVANDA,
                Font.BOLD
        ));

        nota.add(Box.createVerticalStrut(8));

        nota.add(Tema.etiqueta(
                "<html>La calificación promedio se calcula "
                        + "considerando el número total de reseñas. "
                        + "La recurrencia identifica viajeros con "
                        + "dos o más reservas dentro de la selección. "
                        + "Los gráficos de reclamos y anfitriones "
                        + "representan cantidades de reservas.</html>",
                12,
                Tema.SECUNDARIO,
                Font.PLAIN
        ));

        agregar(nota);
    }

    private List<Map<String, Object>> categoria(
            Connection conexion,
            Consultas.Filtros filtros,
            String categoria
    ) throws SQLException {

        return Consultas.consultar(
                conexion,
                Consultas.Funcion.USUARIOS_CATEGORIA,
                filtros,
                categoria
        );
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
}