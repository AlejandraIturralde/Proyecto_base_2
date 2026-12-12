import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

public class PanelFinanzas extends JPanel {

    public PanelFinanzas(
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
                        Consultas.Funcion.RESUMEN_FINANZAS,
                        filtros
                ).get(0);

        List<Map<String, Object>> tendencia =
                Consultas.consultar(
                        conexion,
                        Consultas.Funcion.TENDENCIA_FINANZAS,
                        filtros,
                        PanelResumen.granularidad(filtros)
                );

        List<Map<String, Object>> paises =
                Consultas.consultar(
                        conexion,
                        Consultas.Funcion.FINANZAS_CATEGORIA,
                        filtros,
                        "pais"
                );

        List<Map<String, Object>> marcas =
                Consultas.consultar(
                        conexion,
                        Consultas.Funcion.FINANZAS_CATEGORIA,
                        filtros,
                        "marca"
                );

        List<Map<String, Object>> planesAnfitrion =
                Consultas.consultar(
                        conexion,
                        Consultas.Funcion.FINANZAS_CATEGORIA,
                        filtros,
                        "plan_anfitrion"
                );

        List<Map<String, Object>> planesViajero =
                Consultas.consultar(
                        conexion,
                        Consultas.Funcion.FINANZAS_CATEGORIA,
                        filtros,
                        "plan_viajero"
                );

        agregar(PanelResumen.encabezado(
                "El valor detrás de cada viaje.",
                "Análisis de ingresos y distribución financiera en USD."
        ));

        agregar(PanelResumen.tarjetas(new String[][]{
                {
                        "Ingresos netos de Turo",
                        PanelResumen.moneda(
                                resumen.get("ingresos_turo")
                        ),
                        "Ingresos netos en USD"
                },
                {
                        "Importe de anfitriones",
                        PanelResumen.moneda(
                                resumen.get("importe_anfitriones")
                        ),
                        "Importe neto asignado en USD"
                },
                {
                        "Impuestos",
                        PanelResumen.moneda(
                                resumen.get("impuestos")
                        ),
                        "Importe neto de impuestos"
                },
                {
                        "Ingreso medio por reserva",
                        PanelResumen.moneda(
                                resumen.get("ingreso_promedio")
                        ),
                        "Promedio de ingresos de Turo"
                }
        }));

        JPanel evolucion = PanelResumen.contenedorGrafico(
                Graficos.lineas(
                        "Evolución financiera · USD",
                        tendencia,
                        "periodo",
                        new String[]{
                                "ingresos_turo",
                                "importe_anfitriones",
                                "impuestos"
                        },
                        new String[]{
                                "Turo",
                                "Anfitriones",
                                "Impuestos"
                        }
                )
        );

        evolucion.setPreferredSize(
                new Dimension(900, 350)
        );

        agregar(evolucion);

        agregar(PanelResumen.filaGraficos(
                Graficos.barras(
                        "Ingresos de Turo por país",
                        paises,
                        "categoria",
                        "ingresos_turo",
                        true,
                        dato -> seleccionar.accept("pais", dato)
                ),
                Graficos.barras(
                        "Ingresos de Turo por marca · Top 10",
                        PanelResumen.limitar(marcas, 10),
                        "categoria",
                        "ingresos_turo",
                        true,
                        dato -> seleccionar.accept("marca", dato)
                )
        ));

        agregar(PanelResumen.filaGraficos(
                Graficos.barras(
                        "Importe por plan de anfitrión",
                        planesAnfitrion,
                        "categoria",
                        "importe_anfitriones",
                        true,
                        null
                ),
                Graficos.barras(
                        "Ingresos de Turo por plan de viajero",
                        planesViajero,
                        "categoria",
                        "ingresos_turo",
                        true,
                        null
                )
        ));

        JPanel nota = Tema.tarjeta();

        nota.setLayout(
                new BoxLayout(nota, BoxLayout.Y_AXIS)
        );

        nota.add(Tema.etiqueta(
                "Criterio de análisis financiero",
                14,
                Tema.LAVANDA,
                Font.BOLD
        ));

        nota.add(Box.createVerticalStrut(8));

        nota.add(Tema.etiqueta(
                "<html>Importes netos expresados en USD, "
                        + "agrupados según la fecha de reserva. "
                        + "Los ingresos de Turo no representan "
                        + "la utilidad final de la empresa.</html>",
                12,
                Tema.SECUNDARIO,
                Font.PLAIN
        ));

        agregar(nota);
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