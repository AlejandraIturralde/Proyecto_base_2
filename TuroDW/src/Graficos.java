import org.jfree.chart.*;
import org.jfree.chart.axis.CategoryLabelPositions;
import org.jfree.chart.entity.CategoryItemEntity;
import org.jfree.chart.entity.PieSectionEntity;
import org.jfree.chart.plot.*;
import org.jfree.chart.renderer.category.*;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

import java.awt.*;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class Graficos {

    public static ChartPanel barras(
            String titulo,
            List<Map<String, Object>> datos,
            String categoria,
            String valor,
            boolean horizontal,
            Consumer<String> seleccion
    ) {

        DefaultCategoryDataset dataset =
                new DefaultCategoryDataset();

        for (Map<String, Object> fila : datos) {

            Object numero = fila.get(valor);

            if (numero instanceof Number n) {
                dataset.addValue(
                        n,
                        "Total",
                        String.valueOf(fila.get(categoria))
                );
            }
        }

        JFreeChart chart = ChartFactory.createBarChart(
                titulo,
                "",
                "",
                dataset,
                horizontal
                        ? PlotOrientation.HORIZONTAL
                        : PlotOrientation.VERTICAL,
                false,
                true,
                false
        );

        CategoryPlot plot = chart.getCategoryPlot();

        BarRenderer renderer = new BarRenderer() {

            @Override
            public Paint getItemPaint(int fila, int columna) {
                return Tema.PALETA[
                        columna % Tema.PALETA.length
                        ];
            }
        };

        renderer.setBarPainter(new StandardBarPainter());
        renderer.setShadowVisible(false);
        renderer.setMaximumBarWidth(0.15);

        renderer.setDefaultToolTipGenerator(
                new org.jfree.chart.labels.StandardCategoryToolTipGenerator(
                        "{0} | {1}: {2}",
                        java.text.NumberFormat.getNumberInstance(
                                java.util.Locale.forLanguageTag("es-EC")
                        )
                )
        );

        renderer.setDefaultToolTipGenerator(
                new org.jfree.chart.labels.StandardCategoryToolTipGenerator(
                        "{0} | {1}: {2}",
                        java.text.NumberFormat.getNumberInstance(
                                java.util.Locale.forLanguageTag("es-EC")
                        )
                )
        );

        plot.setRenderer(renderer);

        estiloCategoria(plot);

        if (!horizontal && datos.size() > 8) {
            plot.getDomainAxis().setCategoryLabelPositions(
                    CategoryLabelPositions.UP_45
            );
        }

        return preparar(chart, seleccion);
    }

    public static ChartPanel lineas(
            String titulo,
            List<Map<String, Object>> datos,
            String categoria,
            String[] columnas,
            String[] nombres
    ) {

        DefaultCategoryDataset dataset =
                new DefaultCategoryDataset();

        for (Map<String, Object> fila : datos) {

            for (int i = 0; i < columnas.length; i++) {

                Object numero = fila.get(columnas[i]);

                if (numero instanceof Number n) {
                    dataset.addValue(
                            n,
                            nombres[i],
                            String.valueOf(fila.get(categoria))
                    );
                }
            }
        }

        JFreeChart chart = ChartFactory.createLineChart(
                titulo,
                "",
                "",
                dataset,
                PlotOrientation.VERTICAL,
                columnas.length > 1,
                true,
                false
        );

        CategoryPlot plot = chart.getCategoryPlot();

        LineAndShapeRenderer renderer =
                new LineAndShapeRenderer(true, true);

        for (int i = 0; i < columnas.length; i++) {

            renderer.setSeriesPaint(
                    i,
                    Tema.PALETA[i % Tema.PALETA.length]
            );

            renderer.setSeriesStroke(
                    i,
                    new BasicStroke(2.8f)
            );

            renderer.setSeriesShape(
                    i,
                    new java.awt.geom.Ellipse2D.Double(
                            -3, -3, 6, 6
                    )
            );
        }

        plot.setRenderer(renderer);

        estiloCategoria(plot);

        if (datos.size() > 8) {
            plot.getDomainAxis().setCategoryLabelPositions(
                    CategoryLabelPositions.UP_45
            );
        }

        renderer.setDefaultToolTipGenerator(
                new org.jfree.chart.labels.StandardCategoryToolTipGenerator(
                        "{0} | {1}: {2}",
                        java.text.NumberFormat.getNumberInstance(
                                java.util.Locale.forLanguageTag("es-EC")
                        )
                )
        );

        ChartPanel panel = preparar(chart, null);

        panel.addChartMouseListener(new ChartMouseListener() {

            @Override
            public void chartMouseClicked(ChartMouseEvent evento) {

                if (evento.getEntity() instanceof CategoryItemEntity e) {

                    Number valor = e.getDataset().getValue(
                            e.getRowKey(),
                            e.getColumnKey()
                    );

                    javax.swing.JOptionPane.showMessageDialog(
                            panel,
                            "Indicador: " + e.getRowKey()
                                    + "\nPeríodo: " + e.getColumnKey()
                                    + "\nValor: " + valor
                                    + "\nFuente: PostgreSQL - Data Warehouse",
                            "Detalle del indicador",
                            javax.swing.JOptionPane.INFORMATION_MESSAGE
                    );
                }
            }

            @Override
            public void chartMouseMoved(ChartMouseEvent evento) {
            }
        });

        return panel;    }

    public static ChartPanel anillo(
            String titulo,
            List<Map<String, Object>> datos,
            String categoria,
            String valor,
            Consumer<String> seleccion
    ) {

        DefaultPieDataset<String> dataset =
                new DefaultPieDataset<>();

        for (Map<String, Object> fila : datos) {

            Object numero = fila.get(valor);

            if (numero instanceof Number n
                    && n.doubleValue() > 0) {

                dataset.setValue(
                        String.valueOf(fila.get(categoria)),
                        n
                );
            }
        }

        JFreeChart chart = ChartFactory.createRingChart(
                titulo,
                dataset,
                true,
                true,
                false
        );

        RingPlot plot = (RingPlot) chart.getPlot();

        plot.setBackgroundPaint(Tema.TARJETA);
        plot.setOutlineVisible(false);
        plot.setShadowPaint(null);
        plot.setSectionDepth(0.35);
        plot.setSeparatorPaint(Tema.TARJETA);
        plot.setLabelGenerator(null);

        plot.setToolTipGenerator(
                new org.jfree.chart.labels.StandardPieToolTipGenerator(
                        "{0}: {1} ({2})",
                        java.text.NumberFormat.getNumberInstance(
                                java.util.Locale.forLanguageTag("es-EC")
                        ),
                        new java.text.DecimalFormat(
                                "0.00%",
                                java.text.DecimalFormatSymbols.getInstance(
                                        java.util.Locale.forLanguageTag("es-EC")
                                )
                        )
                )
        );

        plot.setNoDataMessage("No hay resultados");
        plot.setNoDataMessagePaint(Tema.SECUNDARIO);

        int indice = 0;

        for (String clave : dataset.getKeys()) {

            plot.setSectionPaint(
                    clave,
                    Tema.PALETA[indice % Tema.PALETA.length]
            );

            indice++;
        }

        return preparar(chart, seleccion);
    }

    private static void estiloCategoria(CategoryPlot plot) {

        plot.setBackgroundPaint(Tema.TARJETA);
        plot.setOutlineVisible(false);
        plot.setRangeGridlinePaint(Tema.BORDE);
        plot.setDomainGridlinesVisible(false);

        plot.setNoDataMessage("No hay resultados");
        plot.setNoDataMessagePaint(Tema.SECUNDARIO);

        plot.getDomainAxis().setTickLabelPaint(
                Tema.SECUNDARIO
        );

        plot.getRangeAxis().setTickLabelPaint(
                Tema.SECUNDARIO
        );

        plot.getDomainAxis().setAxisLinePaint(
                Tema.BORDE
        );

        plot.getRangeAxis().setAxisLinePaint(
                Tema.BORDE
        );

        Font fuente = new Font(
                "Segoe UI",
                Font.PLAIN,
                11
        );

        plot.getDomainAxis().setTickLabelFont(fuente);
        plot.getRangeAxis().setTickLabelFont(fuente);
    }

    private static ChartPanel preparar(
            JFreeChart chart,
            Consumer<String> seleccion
    ) {

        chart.setBackgroundPaint(Tema.TARJETA);
        chart.setAntiAlias(true);
        chart.setBorderVisible(false);

        if (chart.getTitle() != null) {

            chart.getTitle().setPaint(Tema.TEXTO);

            chart.getTitle().setFont(
                    new Font(
                            "Segoe UI",
                            Font.BOLD,
                            15
                    )
            );
        }

        if (chart.getLegend() != null) {

            chart.getLegend().setBackgroundPaint(
                    Tema.TARJETA
            );

            chart.getLegend().setItemPaint(
                    Tema.SECUNDARIO
            );

            chart.getLegend().setItemFont(
                    new Font(
                            "Segoe UI",
                            Font.PLAIN,
                            11
                    )
            );
        }

        ChartPanel panel = new ChartPanel(chart);

        panel.setBackground(Tema.TARJETA);

        panel.setPreferredSize(
                new Dimension(450, 290)
        );

        panel.setMouseWheelEnabled(true);

        if (seleccion != null) {

            panel.addChartMouseListener(
                    new ChartMouseListener() {

                        @Override
                        public void chartMouseClicked(
                                ChartMouseEvent evento
                        ) {

                            if (evento.getEntity()
                                    instanceof CategoryItemEntity e) {

                                seleccion.accept(
                                        e.getColumnKey().toString()
                                );

                            } else if (evento.getEntity()
                                    instanceof PieSectionEntity e) {

                                seleccion.accept(
                                        e.getSectionKey().toString()
                                );
                            }
                        }

                        @Override
                        public void chartMouseMoved(
                                ChartMouseEvent evento
                        ) {
                        }
                    }
            );
        }
        if (seleccion == null
                && !(chart.getPlot() instanceof org.jfree.chart.plot.CategoryPlot cp
                && cp.getRenderer() instanceof org.jfree.chart.renderer.category.LineAndShapeRenderer)) {

            panel.addChartMouseListener(
                    new org.jfree.chart.ChartMouseListener() {

                        @Override
                        public void chartMouseClicked(
                                org.jfree.chart.ChartMouseEvent evento
                        ) {

                            String categoria;
                            Number valor;

                            if (evento.getEntity() instanceof
                                    org.jfree.chart.entity.CategoryItemEntity e) {

                                categoria = e.getColumnKey().toString();

                                valor = e.getDataset().getValue(
                                        e.getRowKey(),
                                        e.getColumnKey()
                                );

                            } else if (evento.getEntity() instanceof
                                    org.jfree.chart.entity.PieSectionEntity e) {

                                categoria = e.getSectionKey().toString();

                                valor = e.getDataset().getValue(
                                        e.getSectionIndex()
                                );

                            } else {
                                return;
                            }

                            if (valor == null) {
                                return;
                            }

                            javax.swing.JOptionPane.showMessageDialog(
                                    panel,
                                    "Categoría: " + categoria
                                            + "\n\nValor: "
                                            + PanelResumen.formato(valor, 2),
                                    chart.getTitle().getText(),
                                    javax.swing.JOptionPane.INFORMATION_MESSAGE
                            );
                        }

                        @Override
                        public void chartMouseMoved(
                                org.jfree.chart.ChartMouseEvent evento
                        ) {
                        }
                    }
            );
        }
        return panel;
    }
}