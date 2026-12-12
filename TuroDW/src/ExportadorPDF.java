import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import org.jfree.chart.*;
import org.jfree.chart.plot.*;
import org.jfree.chart.renderer.category.*;
import org.jfree.chart.labels.StandardCategoryItemLabelGenerator;
import org.jfree.data.category.CategoryDataset;
import org.jfree.data.general.PieDataset;

import java.awt.Color;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.text.NumberFormat;
import java.util.List;
import java.util.Map;
import java.util.Locale;

public class ExportadorPDF {

    private static final Color MORADO =
            Color.decode("#6334AB");

    private static final Color OSCURO =
            Color.decode("#211735");

    private static final Color LAVANDA =
            Color.decode("#F1EBFA");

    private static final Color GRIS =
            Color.decode("#645575");

    private static final Color[] PALETA = {
            Color.decode("#9262D4"),
            Color.decode("#369D96"),
            Color.decode("#D77AA9"),
            Color.decode("#D5A052"),
            Color.decode("#7298DB"),
            Color.decode("#B18CD9"),
            Color.decode("#69B89D")
    };

    public static void exportar(
            File archivo,
            String tipo,
            Consultas.Filtros filtros,
            String busqueda,
            String[][] indicadores,
            List<Map<String, Object>> registros,
            String[] claves,
            String[] encabezados,
            List<JFreeChart> graficos,
            boolean detallado
    ) throws Exception {

        Document documento = new Document(
                PageSize.A4.rotate(),
                36, 36, 30, 40
        );

        try (FileOutputStream salida =
                     new FileOutputStream(archivo)) {

            PdfWriter writer = PdfWriter.getInstance(
                    documento, salida
            );

            writer.setPageEvent(new PiePagina());

            documento.addTitle("TURO | " + tipo);
            documento.addAuthor("TuroDW");
            documento.open();

            try {

                cabecera(documento);

                documento.add(new Paragraph(
                        tipo,
                        fuente(29, Font.BOLD, MORADO)
                ));

                documento.add(new Paragraph(
                        detallado
                                ? "Informe detallado"
                                : "Informe ejecutivo",
                        fuente(14, Font.NORMAL, GRIS)
                ));

                documento.add(new Paragraph(
                        "Generado: "
                                + LocalDateTime.now().format(
                                DateTimeFormatter.ofPattern(
                                        "dd/MM/yyyy HH:mm"
                                )
                        ),
                        fuente(10, Font.NORMAL, GRIS)
                ));

                espacio(documento, 12);

                seccion(documento, "Período analizado");

                String periodo = filtros.desde() == null
                        && filtros.hasta() == null
                        ? "Todo el historial disponible"
                        : valorFiltro(filtros.desde())
                        + " al "
                        + valorFiltro(filtros.hasta());

                documento.add(new Paragraph(
                        periodo,
                        fuente(17, Font.BOLD, MORADO)
                ));

                espacio(documento, 12);

                PdfPTable tablaFiltros = new PdfPTable(3);

                tablaFiltros.setWidthPercentage(100);

                agregarFiltro(tablaFiltros, "País", filtros.pais());
                agregarFiltro(tablaFiltros, "Región", filtros.region());
                agregarFiltro(tablaFiltros, "Ciudad", filtros.ciudad());
                agregarFiltro(tablaFiltros, "Marca", filtros.marca());
                agregarFiltro(tablaFiltros, "Estado", filtros.estado());
                agregarFiltro(tablaFiltros, "Moneda", "USD");

                documento.add(tablaFiltros);

                espacio(documento, 16);

                seccion(documento, "Indicadores clave");

                PdfPTable tablaKPI = new PdfPTable(
                        indicadores.length == 4 ? 2 : 3
                );

                tablaKPI.setWidthPercentage(100);

                for (String[] indicador : indicadores) {

                    PdfPCell tarjeta = new PdfPCell();

                    tarjeta.setBackgroundColor(LAVANDA);
                    tarjeta.setBorderColor(Color.WHITE);
                    tarjeta.setBorderWidth(4);
                    tarjeta.setPadding(7);

                    tarjeta.addElement(new Paragraph(
                            indicador[0],
                            fuente(11, Font.BOLD, GRIS)
                    ));

                    tarjeta.addElement(new Paragraph(
                            indicador[1],
                            fuente(25, Font.BOLD, MORADO)
                    ));

                    tarjeta.addElement(new Paragraph(
                            indicador[2],
                            fuente(10, Font.NORMAL, GRIS)
                    ));

                    tablaKPI.addCell(tarjeta);
                }

                tablaKPI.completeRow();

                documento.add(tablaKPI);

                espacio(documento, 12);

                documento.add(new Paragraph(
                        "Fuente: indicadores calculados a partir "
                                + "del Data Warehouse según los "
                                + "filtros de análisis seleccionados.",
                        fuente(10, Font.NORMAL, GRIS)
                ));

                if ("Vehículos".equals(tipo)) {

                    documento.add(new Paragraph(
                            "El inventario actual responde "
                                    + "únicamente al filtro de marca.",
                            fuente(10, Font.NORMAL, GRIS)
                    ));
                }

                if ("Finanzas".equals(tipo)
                        || "Resumen ejecutivo".equals(tipo)) {

                    documento.add(new Paragraph(
                            "Importes netos en USD agrupados por "
                                    + "fecha de reserva. Los ingresos "
                                    + "no representan la utilidad final.",
                            fuente(10, Font.NORMAL, GRIS)
                    ));
                }

                for (JFreeChart grafico : graficos) {

                    documento.newPage();

                    cabecera(documento);

                    espacio(documento, 12);

                    seccion(
                            documento,
                            grafico.getTitle().getText()
                    );

                    JFreeChart claro = graficoClaro(grafico);

                    if (claro.getPlot() instanceof CategoryPlot plot) {

                        CategoryDataset original = plot.getDataset();

                        org.jfree.data.category.DefaultCategoryDataset nuevo =
                                new org.jfree.data.category.DefaultCategoryDataset();

                        String granularidad =
                                PanelResumen.granularidad(filtros);

                        for (int i = 0; i < original.getColumnCount(); i++) {

                            String etiqueta =
                                    original.getColumnKey(i).toString();

                            try {

                                java.time.LocalDate fecha =
                                        java.time.LocalDate.parse(etiqueta);

                                etiqueta = switch (granularidad) {

                                    case "trimestre" ->
                                            "T" + ((fecha.getMonthValue() - 1) / 3 + 1)
                                                    + " " + fecha.getYear();

                                    case "mes" ->
                                            fecha.format(
                                                    DateTimeFormatter.ofPattern(
                                                            "MMM uuuu",
                                                            Locale.forLanguageTag("es-EC")
                                                    )
                                            );

                                    case "semana" ->
                                            "S" + fecha.get(
                                                    java.time.temporal.IsoFields.WEEK_OF_WEEK_BASED_YEAR
                                            ) + " " + fecha.get(
                                                    java.time.temporal.IsoFields.WEEK_BASED_YEAR
                                            );

                                    case "anio" ->
                                            String.valueOf(fecha.getYear());

                                    default ->
                                            fecha.format(
                                                    DateTimeFormatter.ofPattern("dd/MM/uuuu")
                                            );
                                };

                            } catch (java.time.format.DateTimeParseException e) {
                            }

                            for (int j = 0; j < original.getRowCount(); j++) {

                                nuevo.addValue(
                                        original.getValue(j, i),
                                        original.getRowKey(j),
                                        etiqueta
                                );
                            }
                        }

                        plot.setDataset(nuevo);
                    }
                    ByteArrayOutputStream imagen =
                            new ByteArrayOutputStream();

                    ChartUtils.writeChartAsPNG(
                            imagen,
                            claro,
                            1200,
                            800
                    );

                    Image figura = Image.getInstance(
                            imagen.toByteArray()
                    );

                    PdfPTable distribucion = new PdfPTable(
                            new float[]{1.5f, 1f}
                    );

                    distribucion.setWidthPercentage(100);

                    distribucion.setSplitLate(false);

                    PdfPCell celdaGrafico =
                            new PdfPCell(figura, true);

                    celdaGrafico.setBorder(Rectangle.NO_BORDER);
                    celdaGrafico.setPadding(8);
                    celdaGrafico.setVerticalAlignment(
                            Element.ALIGN_MIDDLE
                    );

                    distribucion.addCell(celdaGrafico);

                    PdfPTable datosConsolidados = tablaConsolidada(claro);

                    datosConsolidados.setWidthPercentage(100);
                    datosConsolidados.setExtendLastRow(false);

                    PdfPCell celdaDatos = new PdfPCell();

                    celdaDatos.addElement(datosConsolidados);

                    celdaDatos.setVerticalAlignment(Element.ALIGN_TOP);

                    celdaDatos.setBorder(Rectangle.NO_BORDER);
                    celdaDatos.setPadding(5);

                    distribucion.addCell(celdaDatos);

                    documento.add(distribucion);

                    espacio(documento, 12);

                    documento.add(new Paragraph(
                            "Resultados correspondientes "
                                    + "al período y filtros seleccionados.",
                            fuente(10, Font.NORMAL, GRIS)
                    ));
                }

                if (detallado) {

                    documento.newPage();

                    seccion(documento, "Detalle de registros");

                    documento.add(new Paragraph(
                            "Total de registros: "
                                    + PanelResumen.formato(
                                    registros.size(), 0
                            ),
                            fuente(11, Font.BOLD, GRIS)
                    ));

                    if (busqueda != null
                            && !busqueda.isBlank()) {

                        documento.add(new Paragraph(
                                "Búsqueda aplicada a la tabla: "
                                        + busqueda,
                                fuente(10, Font.NORMAL, GRIS)
                        ));

                        documento.add(new Paragraph(
                                "La búsqueda no modifica los "
                                        + "indicadores ni los gráficos.",
                                fuente(10, Font.NORMAL, GRIS)
                        ));
                    }

                    espacio(documento, 12);

                    if (registros.isEmpty()) {

                        documento.add(new Paragraph(
                                "No existen registros para "
                                        + "los filtros seleccionados.",
                                fuente(12, Font.NORMAL, GRIS)
                        ));

                    } else {

                        PdfPTable tabla = new PdfPTable(
                                claves.length
                        );

                        tabla.setWidthPercentage(100);
                        tabla.setHeaderRows(1);
                        tabla.setSplitRows(false);

                        for (String encabezado : encabezados) {

                            tabla.addCell(celda(
                                    encabezado,
                                    9,
                                    Font.BOLD,
                                    Color.WHITE,
                                    MORADO
                            ));
                        }

                        int indice = 0;

                        for (Map<String, Object> registro
                                : registros) {

                            Color fondo = indice % 2 == 0
                                    ? LAVANDA
                                    : Color.WHITE;

                            for (String clave : claves) {

                                tabla.addCell(celda(
                                        formatear(
                                                clave,
                                                registro.get(clave)
                                        ),
                                        8,
                                        Font.NORMAL,
                                        OSCURO,
                                        fondo
                                ));
                            }

                            indice++;
                        }

                        documento.add(tabla);
                    }
                }

            } finally {
                documento.close();
            }
        }
    }

    private static JFreeChart graficoClaro(
            JFreeChart original
    ) {

        JFreeChart nuevo;

        String titulo = original.getTitle().getText();

        if (original.getPlot() instanceof CategoryPlot base) {

            CategoryDataset datos = base.getDataset();

            boolean linea = base.getRenderer()
                    instanceof LineAndShapeRenderer;

            nuevo = linea
                    ? ChartFactory.createLineChart(
                    titulo, "", "", datos,
                    base.getOrientation(),
                    datos.getRowCount() > 1,
                    false, false
            )
                    : ChartFactory.createBarChart(
                    titulo, "", "", datos,
                    base.getOrientation(),
                    datos.getRowCount() > 1,
                    false, false
            );

            CategoryPlot plot = nuevo.getCategoryPlot();

            plot.setBackgroundPaint(Color.WHITE);
            plot.setOutlineVisible(false);
            plot.setRangeGridlinePaint(
                    Color.decode("#DED5EB")
            );

            plot.getDomainAxis().setTickLabelPaint(GRIS);
            plot.getRangeAxis().setTickLabelPaint(GRIS);

            plot.getDomainAxis().setTickLabelFont(
                    new java.awt.Font(
                            "SansSerif",
                            java.awt.Font.PLAIN,
                            19
                    )
            );

            plot.getRangeAxis().setTickLabelFont(
                    new java.awt.Font(
                            "SansSerif",
                            java.awt.Font.PLAIN,
                            19
                    )
            );

            plot.getDomainAxis()
                    .setCategoryLabelPositions(
                            base.getDomainAxis()
                                    .getCategoryLabelPositions()
                    );

            if (!base.getRangeAxis().isAutoRange()) {

                plot.getRangeAxis().setRange(
                        base.getRangeAxis().getRange()
                );
            }

            CategoryItemRenderer renderer =
                    plot.getRenderer();

            for (int i = 0; i < datos.getRowCount(); i++) {

                renderer.setSeriesPaint(
                        i, PALETA[i % PALETA.length]
                );

                renderer.setSeriesStroke(
                        i, new java.awt.BasicStroke(4f)
                );
            }

            if (renderer instanceof BarRenderer barras) {

                barras.setBarPainter(new StandardBarPainter());
                barras.setShadowVisible(false);
                barras.setMaximumBarWidth(0.16);
            }

            if (datos.getColumnCount() <= 8
                    && datos.getRowCount() == 1) {

                renderer.setDefaultItemLabelGenerator(
                        new StandardCategoryItemLabelGenerator(
                                "{2}", formatoNumerico()
                        )
                );

                renderer.setDefaultItemLabelsVisible(true);
                renderer.setDefaultItemLabelPaint(OSCURO);

                renderer.setDefaultItemLabelFont(
                        new java.awt.Font(
                                "SansSerif",
                                java.awt.Font.BOLD,
                                19
                        )
                );
            }

        } else if (original.getPlot()
                instanceof PiePlot base) {

            PieDataset datos = base.getDataset();

            nuevo = ChartFactory.createRingChart(
                    titulo,
                    datos,
                    true,
                    false,
                    false
            );

            RingPlot plot = (RingPlot) nuevo.getPlot();

            plot.setBackgroundPaint(Color.WHITE);
            plot.setOutlineVisible(false);
            plot.setShadowPaint(null);
            plot.setSectionDepth(0.35);
            plot.setSeparatorPaint(Color.WHITE);
            plot.setLabelGenerator(null);

            for (int i = 0; i < datos.getItemCount(); i++) {

                plot.setSectionPaint(
                        datos.getKey(i),
                        PALETA[i % PALETA.length]
                );
            }

        } else {

            return original;
        }

        nuevo.setBackgroundPaint(Color.WHITE);
        nuevo.setBorderVisible(false);
        nuevo.setAntiAlias(true);

        nuevo.setTitle((String) null);

        if (nuevo.getPlot() instanceof org.jfree.chart.plot.CategoryPlot plot
                && plot.getRenderer() instanceof org.jfree.chart.renderer.category.LineAndShapeRenderer renderer) {
            renderer.setDefaultShapesVisible(true);
            renderer.setDefaultShapesFilled(true);
        }

        if (nuevo.getPlot() instanceof CategoryPlot plot
                && plot.getRenderer() instanceof BarRenderer) {

            plot.getRangeAxis().setUpperMargin(0.25);
            plot.getRangeAxis().setLowerMargin(0.10);
        }

        nuevo.getPlot().setNoDataMessage(
                "No hay resultados"
        );

        nuevo.getPlot().setNoDataMessagePaint(GRIS);

        if (nuevo.getLegend() != null) {

            nuevo.getLegend().setBackgroundPaint(Color.WHITE);
            nuevo.getLegend().setItemPaint(OSCURO);

            nuevo.getLegend().setItemFont(
                    new java.awt.Font(
                            "SansSerif",
                            java.awt.Font.PLAIN,
                            19
                    )
            );
        }

        return nuevo;
    }

    private static PdfPTable tablaConsolidada(
            JFreeChart grafico
    ) {

        if (grafico.getPlot() instanceof CategoryPlot plot) {

            CategoryDataset datos = plot.getDataset();

            PdfPTable tabla = new PdfPTable(
                    datos.getRowCount() + 1
            );

            tabla.setHeaderRows(1);

            tabla.addCell(celda(
                    "Categoría / período",
                    9, Font.BOLD, Color.WHITE, MORADO
            ));

            for (int i = 0; i < datos.getRowCount(); i++) {

                tabla.addCell(celda(
                        datos.getRowKey(i).toString(),
                        9, Font.BOLD, Color.WHITE, MORADO
                ));
            }

            for (int i = 0; i < datos.getColumnCount(); i++) {

                Color fondo = i % 2 == 0
                        ? LAVANDA : Color.WHITE;

                tabla.addCell(celda(
                        datos.getColumnKey(i).toString(),
                        9, Font.NORMAL, OSCURO, fondo
                ));

                for (int j = 0; j < datos.getRowCount(); j++) {

                    Number valor = datos.getValue(j, i);

                    tabla.addCell(celda(
                            valor == null
                                    ? "-"
                                    : formatoNumerico().format(valor),
                            9, Font.NORMAL, OSCURO, fondo
                    ));
                }
            }

            return tabla;
        }

        if (grafico.getPlot() instanceof PiePlot plot) {

            PieDataset datos = plot.getDataset();

            PdfPTable tabla = new PdfPTable(3);

            tabla.setHeaderRows(1);

            for (String titulo : new String[]{
                    "Categoría", "Total", "Porcentaje"
            }) {

                tabla.addCell(celda(
                        titulo,
                        9, Font.BOLD, Color.WHITE, MORADO
                ));
            }

            double total = 0;

            for (int i = 0; i < datos.getItemCount(); i++) {

                if (datos.getValue(i) != null) {
                    total += datos.getValue(i).doubleValue();
                }
            }

            for (int i = 0; i < datos.getItemCount(); i++) {

                Number valor = datos.getValue(i);

                double numero = valor == null
                        ? 0 : valor.doubleValue();

                Color fondo = i % 2 == 0
                        ? LAVANDA : Color.WHITE;

                tabla.addCell(celda(
                        datos.getKey(i).toString(),
                        9, Font.NORMAL, OSCURO, fondo
                ));

                tabla.addCell(celda(
                        formatoNumerico().format(numero),
                        9, Font.NORMAL, OSCURO, fondo
                ));

                tabla.addCell(celda(
                        total == 0
                                ? "0 %"
                                : formatoNumerico().format(
                                numero * 100 / total
                        ) + " %",
                        9, Font.NORMAL, OSCURO, fondo
                ));
            }

            return tabla;
        }

        PdfPTable tabla = new PdfPTable(1);

        tabla.addCell(celda(
                "Sin datos tabulares disponibles",
                10, Font.NORMAL, GRIS, LAVANDA
        ));

        return tabla;
    }

    private static NumberFormat formatoNumerico() {

        NumberFormat formato = NumberFormat.getNumberInstance(
                Locale.forLanguageTag("es-EC")
        );

        formato.setMaximumFractionDigits(2);

        return formato;
    }

    private static void cabecera(
            Document documento
    ) throws DocumentException {

        PdfPTable tabla = new PdfPTable(
                new float[]{1, 4}
        );

        tabla.setWidthPercentage(100);

        PdfPCell logo = celda(
                "TURO",
                26, Font.BOLD, Color.WHITE, OSCURO
        );

        logo.setHorizontalAlignment(Element.ALIGN_CENTER);

        PdfPCell texto = celda(
                "BUSINESS INTELLIGENCE",
                12, Font.BOLD, MORADO, LAVANDA
        );

        texto.setHorizontalAlignment(Element.ALIGN_RIGHT);

        tabla.addCell(logo);
        tabla.addCell(texto);

        documento.add(tabla);
    }

    private static Font fuente(
            int tamano,
            int estilo,
            Color color
    ) {

        return new Font(
                Font.HELVETICA,
                tamano,
                estilo,
                color
        );
    }

    private static PdfPCell celda(
            String texto,
            int tamano,
            int estilo,
            Color color,
            Color fondo
    ) {

        PdfPCell celda = new PdfPCell(
                new Phrase(
                        texto,
                        fuente(tamano, estilo, color)
                )
        );

        celda.setBackgroundColor(fondo);
        celda.setBorderColor(Color.WHITE);
        celda.setPadding(5);

        celda.setVerticalAlignment(
                Element.ALIGN_MIDDLE
        );

        return celda;
    }

    private static String valorFiltro(Object valor) {

        return valor == null
                ? "Sin restricción"
                : valor.toString();
    }

    private static void agregarFiltro(
            PdfPTable tabla,
            String nombre,
            Object valor
    ) {

        tabla.addCell(celda(
                nombre + ": " + valorFiltro(valor),
                10, Font.NORMAL, OSCURO, LAVANDA
        ));
    }

    private static void seccion(
            Document documento,
            String titulo
    ) throws DocumentException {

        Paragraph parrafo = new Paragraph(
                titulo,
                fuente(17, Font.BOLD, MORADO)
        );

        parrafo.setSpacingAfter(10);

        documento.add(parrafo);
    }

    private static void espacio(
            Document documento,
            float altura
    ) throws DocumentException {

        Paragraph parrafo = new Paragraph(" ");

        parrafo.setLeading(altura);

        documento.add(parrafo);
    }

    private static String formatear(
            String clave,
            Object valor
    ) {

        if (valor == null) {
            return "-";
        }

        return switch (clave) {

            case "ingresos_turo",
                 "importe_anfitriones",
                 "impuestos" ->
                    PanelResumen.moneda(valor);

            case "duracion_horas" ->
                    PanelResumen.formato(valor, 2);

            default -> valor.toString();
        };
    }

    private static class PiePagina
            extends PdfPageEventHelper {

        @Override
        public void onEndPage(
                PdfWriter writer,
                Document documento
        ) {

            PdfContentByte contenido =
                    writer.getDirectContent();

            contenido.setColorStroke(MORADO);
            contenido.setLineWidth(0.7f);

            contenido.moveTo(documento.left(), 32);
            contenido.lineTo(documento.right(), 32);
            contenido.stroke();

            ColumnText.showTextAligned(
                    contenido,
                    Element.ALIGN_LEFT,
                    new Phrase(
                            "TURO | Business Intelligence",
                            fuente(9, Font.NORMAL, GRIS)
                    ),
                    documento.left(),
                    20,
                    0
            );

            ColumnText.showTextAligned(
                    contenido,
                    Element.ALIGN_RIGHT,
                    new Phrase(
                            "Página " + writer.getPageNumber(),
                            fuente(9, Font.NORMAL, GRIS)
                    ),
                    documento.right(),
                    20,
                    0
            );
        }
    }
}