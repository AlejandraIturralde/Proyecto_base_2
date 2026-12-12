import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.event.DocumentListener;
import javax.swing.event.DocumentEvent;
import java.awt.*;
import java.io.File;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Locale;
import java.util.Comparator;
import java.util.function.Consumer;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;

public class PanelReportes extends JPanel {

    private final Connection conexion;
    private final Consultas.Filtros filtros;

    private final JComboBox<String> tipo =
            new JComboBox<>(new String[]{
                    "Resumen ejecutivo",
                    "Reservas",
                    "Finanzas",
                    "Vehículos",
                    "Usuarios"
            });

    private final JTextField buscar = new JTextField(22);

    private final JButton exportar = Tema.boton(
            "Exportar PDF",
            Tema.MORADO,
            Color.WHITE
    );

    private final JLabel contador = Tema.etiqueta(
            "", 12, Tema.SECUNDARIO, Font.PLAIN
    );

    private final JPanel resumen = new JPanel();

    private final DefaultTableModel modelo =
            new DefaultTableModel() {

                @Override
                public boolean isCellEditable(
                        int fila, int columna
                ) {
                    return false;
                }
            };

    private final JTable tabla = new JTable(modelo);

    private List<Map<String, Object>> registros =
            new ArrayList<>();

    private List<Map<String, Object>> visibles =
            new ArrayList<>();

    private final List<JFreeChart> graficos =
            new ArrayList<>();

    private String[][] indicadores;

    private String[] claves;
    private String[] encabezados;

    private int pagina = 0;
    private int columnaOrden = 0;

    private boolean ascendente = false;

    private static final int TAMANO_PAGINA = 50;

    public PanelReportes(
            Connection conexion,
            Consultas.Filtros filtros,
            String tipoInicial,
            Consumer<String> recordarTipo
    ) throws SQLException {

        this.conexion = conexion;
        this.filtros = filtros;

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Tema.FONDO);
        setBorder(new EmptyBorder(0, 0, 15, 0));

        agregar(PanelResumen.encabezado(
                "Transforma datos en decisiones.",
                "Generación de reportes e indicadores empresariales."
        ));

        JPanel opciones = Tema.tarjeta();

        opciones.setLayout(new BorderLayout(15, 0));

        JPanel selector = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 12, 0)
        );

        selector.setOpaque(false);

        selector.add(Tema.etiqueta(
                "Tipo de reporte",
                13, Tema.SECUNDARIO, Font.BOLD
        ));

        tipo.setPreferredSize(new Dimension(220, 36));

        tipo.setSelectedItem(tipoInicial);

        selector.add(tipo);

        opciones.add(selector, BorderLayout.WEST);

        opciones.add(exportar, BorderLayout.EAST);

        agregar(opciones);

        resumen.setOpaque(false);

        resumen.setLayout(
                new BoxLayout(resumen, BoxLayout.Y_AXIS)
        );

        resumen.setAlignmentX(Component.LEFT_ALIGNMENT);

        add(resumen);

        add(Box.createVerticalStrut(14));

        JPanel detalle = Tema.tarjeta();

        detalle.setLayout(new BorderLayout(0, 12));

        JPanel superior = new JPanel(new BorderLayout());

        superior.setOpaque(false);

        superior.add(
                Tema.etiqueta(
                        "Detalle de registros",
                        18, Tema.TEXTO, Font.BOLD
                ),
                BorderLayout.WEST
        );

        JPanel busqueda = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 8, 0)
        );

        busqueda.setOpaque(false);

        busqueda.add(Tema.etiqueta(
                "Buscar:",
                12, Tema.SECUNDARIO, Font.PLAIN
        ));

        busqueda.add(buscar);

        superior.add(busqueda, BorderLayout.EAST);

        detalle.add(superior, BorderLayout.NORTH);

        tabla.setRowHeight(35);

        tabla.setAutoResizeMode(
                JTable.AUTO_RESIZE_OFF
        );

        tabla.getTableHeader().setReorderingAllowed(false);

        tabla.getTableHeader().setFont(
                new Font("Segoe UI", Font.BOLD, 12)
        );

        JScrollPane scroll = new JScrollPane(tabla);

        scroll.setBorder(null);

        detalle.add(scroll, BorderLayout.CENTER);

        JPanel inferior = new JPanel(
                new BorderLayout()
        );

        inferior.setOpaque(false);

        inferior.add(contador, BorderLayout.WEST);

        JPanel navegacion = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 8, 0)
        );

        navegacion.setOpaque(false);

        JButton anterior = Tema.boton(
                "Anterior",
                Tema.SUPERFICIE,
                Tema.TEXTO
        );

        JButton siguiente = Tema.boton(
                "Siguiente",
                Tema.SUPERFICIE,
                Tema.TEXTO
        );

        anterior.addActionListener(e -> {

            if (pagina > 0) {
                pagina--;
                mostrarPagina();
            }
        });

        siguiente.addActionListener(e -> {

            if ((pagina + 1) * TAMANO_PAGINA
                    < visibles.size()) {

                pagina++;
                mostrarPagina();
            }
        });

        navegacion.add(anterior);
        navegacion.add(siguiente);

        inferior.add(navegacion, BorderLayout.EAST);

        detalle.add(inferior, BorderLayout.SOUTH);

        detalle.setPreferredSize(
                new Dimension(900, 450)
        );

        agregar(detalle);

        agregar(Tema.etiqueta(
                "El buscador filtra la tabla. "
                        + "Los indicadores y gráficos responden "
                        + "a los filtros de análisis.",
                12,
                Tema.SECUNDARIO,
                Font.PLAIN
        ));

        tabla.getTableHeader().addMouseListener(
                new java.awt.event.MouseAdapter() {

                    @Override
                    public void mouseClicked(
                            java.awt.event.MouseEvent e
                    ) {

                        int columna = tabla.columnAtPoint(
                                e.getPoint()
                        );

                        if (columna < 0) {
                            return;
                        }

                        if (columnaOrden == columna) {
                            ascendente = !ascendente;
                        } else {
                            columnaOrden = columna;
                            ascendente = true;
                        }

                        filtrarTabla();
                    }
                }
        );

        buscar.getDocument().addDocumentListener(
                new DocumentListener() {

                    public void insertUpdate(DocumentEvent e) {
                        filtrarTabla();
                    }

                    public void removeUpdate(DocumentEvent e) {
                        filtrarTabla();
                    }

                    public void changedUpdate(DocumentEvent e) {
                        filtrarTabla();
                    }
                }
        );

        tipo.addActionListener(e -> {

            recordarTipo.accept(
                    String.valueOf(tipo.getSelectedItem())
            );

            try {
                cargar();
            } catch (SQLException ex) {
                mostrarError(ex.getMessage());
            }
        });

        exportar.addActionListener(e -> exportarPDF());

        registros = Consultas.consultar(
                conexion,
                Consultas.Funcion.REPORTE_DETALLADO,
                filtros
        );

        cargar();
    }

    private void cargar() throws SQLException {

        exportar.setEnabled(false);

        resumen.removeAll();

        graficos.clear();

        String seleccion =
                String.valueOf(tipo.getSelectedItem());

        String granularidad =
                PanelResumen.granularidad(filtros);

        switch (seleccion) {

            case "Reservas" -> {

                indicadores = indicadoresReservas();

                agregarGrafico(Graficos.lineas(
                        "Evolución de reservas",
                        Consultas.consultar(
                                conexion,
                                Consultas.Funcion.TENDENCIA_RESERVAS,
                                filtros,
                                granularidad
                        ),
                        "periodo",
                        new String[]{"total_reservas"},
                        new String[]{"Reservas"}
                ));

                agregarGrafico(Graficos.anillo(
                        "Distribución por estado",
                        Consultas.consultar(
                                conexion,
                                Consultas.Funcion.RESERVAS_ESTADO,
                                filtros
                        ),
                        "estado",
                        "total_reservas",
                        null
                ));

                columnas(
                        "id_reserva|Reserva",
                        "fecha_reserva|Fecha de reserva",
                        "fecha_inicio|Inicio",
                        "fecha_fin|Fin",
                        "viajero|Viajero",
                        "marca|Marca",
                        "modelo|Modelo",
                        "pais|País",
                        "ciudad|Ciudad",
                        "estado|Estado",
                        "duracion_horas|Duración (h)"
                );
            }

            case "Finanzas" -> {

                indicadores = indicadoresFinanzas();

                agregarGrafico(Graficos.lineas(
                        "Evolución financiera · USD",
                        Consultas.consultar(
                                conexion,
                                Consultas.Funcion.TENDENCIA_FINANZAS,
                                filtros,
                                granularidad
                        ),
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
                ));

                agregarGrafico(Graficos.barras(
                        "Ingresos de Turo por país · USD",
                        Consultas.consultar(
                                conexion,
                                Consultas.Funcion.FINANZAS_CATEGORIA,
                                filtros,
                                "pais"
                        ),
                        "categoria",
                        "ingresos_turo",
                        true,
                        null
                ));

                columnas(
                        "id_reserva|Reserva",
                        "fecha_reserva|Fecha de reserva",
                        "pais|País",
                        "marca|Marca",
                        "estado|Estado",
                        "ingresos_turo|Ingresos Turo (USD)",
                        "importe_anfitriones|Anfitriones (USD)",
                        "impuestos|Impuestos (USD)"
                );
            }

            case "Vehículos" -> {

                Map<String, Object> d = Consultas.consultar(
                        conexion,
                        Consultas.Funcion.RESUMEN_VEHICULOS,
                        filtros
                ).get(0);

                indicadores = new String[][]{
                        indicador(
                                "Inventario actual",
                                d.get("inventario_actual"),
                                "Inventario actual por marca"
                        ),
                        indicador(
                                "Vehículos reservados",
                                d.get("vehiculos_reservados"),
                                "Vehículos únicos"
                        ),
                        indicador(
                                "Marcas reservadas",
                                d.get("marcas_reservadas"),
                                "Marcas distintas"
                        ),
                        indicador(
                                "Vehículos activos",
                                d.get("vehiculos_activos"),
                                "Estado actual por marca"
                        ),
                        indicador(
                                "Vehículos retirados",
                                d.get("vehiculos_retirados"),
                                "Estado actual por marca"
                        ),
                        indicador(
                                "Modelos reservados",
                                d.get("modelos_reservados"),
                                "Modelos distintos"
                        )
                };

                agregarGrafico(Graficos.barras(
                        "Marcas más reservadas · Top 10",
                        PanelResumen.limitar(
                                Consultas.consultar(
                                        conexion,
                                        Consultas.Funcion.VEHICULOS_CATEGORIA,
                                        filtros,
                                        "marca"
                                ),
                                10
                        ),
                        "categoria",
                        "total_reservas",
                        true,
                        null
                ));

                agregarGrafico(Graficos.anillo(
                        "Estado actual del inventario",
                        Consultas.inventario(
                                conexion,
                                filtros.marca()
                        ),
                        "estado",
                        "total_vehiculos",
                        null
                ));

                columnas(
                        "id_reserva|Reserva",
                        "fecha_reserva|Fecha de reserva",
                        "marca|Marca",
                        "modelo|Modelo",
                        "pais|País",
                        "region|Región",
                        "ciudad|Ciudad",
                        "estado|Estado",
                        "ingresos_turo|Ingresos Turo (USD)"
                );
            }

            case "Usuarios" -> {

                Map<String, Object> d = Consultas.consultar(
                        conexion,
                        Consultas.Funcion.RESUMEN_USUARIOS,
                        filtros
                ).get(0);

                indicadores = new String[][]{
                        indicador(
                                "Viajeros únicos",
                                d.get("viajeros_distintos"),
                                "Viajeros con reservas"
                        ),
                        indicador(
                                "Anfitriones únicos",
                                d.get("anfitriones_distintos"),
                                "Anfitriones con reservas"
                        ),
                        indicador(
                                "Viajeros recurrentes",
                                d.get("viajeros_recurrentes"),
                                "Dos o más reservas"
                        ),
                        {
                                "Calificación promedio",
                                PanelResumen.unidad(
                                        d.get("calificacion_promedio"),
                                        " / 5"
                                ),
                                "Promedio ponderado"
                        },
                        indicador(
                                "Total de reseñas",
                                d.get("total_resenas"),
                                "Reseñas de viajes"
                        ),
                        indicador(
                                "Total de reclamos",
                                d.get("total_reclamos"),
                                "Reclamos asociados"
                        )
                };

                ChartPanel calificaciones = Graficos.lineas(
                        "Evolución de calificaciones",
                        Consultas.consultar(
                                conexion,
                                Consultas.Funcion.TENDENCIA_CALIFICACIONES,
                                filtros,
                                granularidad
                        ),
                        "periodo",
                        new String[]{"calificacion_promedio"},
                        new String[]{"Calificación promedio"}
                );

                calificaciones.getChart()
                        .getCategoryPlot()
                        .getRangeAxis()
                        .setRange(0, 5);

                agregarGrafico(calificaciones);

                agregarGrafico(Graficos.anillo(
                        "Reservas con y sin reclamos",
                        Consultas.consultar(
                                conexion,
                                Consultas.Funcion.USUARIOS_CATEGORIA,
                                filtros,
                                "reclamos"
                        ),
                        "categoria",
                        "total_reservas",
                        null
                ));

                columnas(
                        "id_reserva|Reserva",
                        "fecha_reserva|Fecha de reserva",
                        "viajero|Viajero",
                        "anfitrion|Anfitrión",
                        "pais|País",
                        "estado|Estado",
                        "total_resenas|Reseñas",
                        "total_reclamos|Reclamos"
                );
            }

            default -> {

                Map<String, Object> r = Consultas.consultar(
                        conexion,
                        Consultas.Funcion.RESUMEN_RESERVAS,
                        filtros
                ).get(0);

                Map<String, Object> f = Consultas.consultar(
                        conexion,
                        Consultas.Funcion.RESUMEN_FINANZAS,
                        filtros
                ).get(0);

                Map<String, Object> v = Consultas.consultar(
                        conexion,
                        Consultas.Funcion.RESUMEN_VEHICULOS,
                        filtros
                ).get(0);

                Map<String, Object> u = Consultas.consultar(
                        conexion,
                        Consultas.Funcion.RESUMEN_USUARIOS,
                        filtros
                ).get(0);

                indicadores = new String[][]{
                        indicador(
                                "Total de reservas",
                                r.get("total_reservas"),
                                "Demanda registrada"
                        ),
                        indicador(
                                "Viajes finalizados",
                                r.get("viajes_finalizados"),
                                "Reservas completadas"
                        ),
                        {
                                "Ingresos netos de Turo",
                                PanelResumen.moneda(
                                        f.get("ingresos_turo")
                                ),
                                "Importe neto en USD"
                        },
                        indicador(
                                "Vehículos reservados",
                                v.get("vehiculos_reservados"),
                                "Vehículos únicos"
                        ),
                        indicador(
                                "Viajeros únicos",
                                u.get("viajeros_distintos"),
                                "Viajeros con reservas"
                        ),
                        {
                                "Calificación promedio",
                                PanelResumen.unidad(
                                        u.get("calificacion_promedio"),
                                        " / 5"
                                ),
                                "Experiencia del cliente"
                        }
                };

                agregarGrafico(Graficos.lineas(
                        "Evolución de reservas",
                        Consultas.consultar(
                                conexion,
                                Consultas.Funcion.TENDENCIA_RESERVAS,
                                filtros,
                                granularidad
                        ),
                        "periodo",
                        new String[]{"total_reservas"},
                        new String[]{"Reservas"}
                ));

                agregarGrafico(Graficos.lineas(
                        "Evolución financiera · USD",
                        Consultas.consultar(
                                conexion,
                                Consultas.Funcion.TENDENCIA_FINANZAS,
                                filtros,
                                granularidad
                        ),
                        "periodo",
                        new String[]{"ingresos_turo"},
                        new String[]{"Ingresos Turo"}
                ));

                columnas(
                        "id_reserva|Reserva",
                        "fecha_reserva|Fecha de reserva",
                        "viajero|Viajero",
                        "marca|Marca",
                        "modelo|Modelo",
                        "pais|País",
                        "estado|Estado",
                        "ingresos_turo|Ingresos Turo (USD)"
                );
            }
        }

        JPanel tarjetas =
                PanelResumen.tarjetas(indicadores);

        tarjetas.setAlignmentX(Component.LEFT_ALIGNMENT);

        resumen.add(tarjetas, 0);

        resumen.add(Box.createVerticalStrut(14), 1);

        resumen.setMaximumSize(
                new Dimension(
                        Integer.MAX_VALUE,
                        resumen.getPreferredSize().height
                )
        );

        modelo.setColumnIdentifiers(encabezados);

        for (int i = 0; i < encabezados.length; i++) {

            tabla.getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(
                            Math.max(
                                    125,
                                    encabezados[i].length() * 8
                            )
                    );
        }

        columnaOrden = 0;
        ascendente = false;

        filtrarTabla();

        resumen.revalidate();
        resumen.repaint();

        exportar.setEnabled(true);
    }

    private String[][] indicadoresReservas()
            throws SQLException {

        Map<String, Object> d = Consultas.consultar(
                conexion,
                Consultas.Funcion.RESUMEN_RESERVAS,
                filtros
        ).get(0);

        return new String[][]{
                indicador(
                        "Total de reservas",
                        d.get("total_reservas"),
                        "Demanda registrada"
                ),
                indicador(
                        "Viajes finalizados",
                        d.get("viajes_finalizados"),
                        "Reservas completadas"
                ),
                {
                        "Tasa de cancelación",
                        PanelResumen.unidad(
                                d.get("tasa_cancelacion"), " %"
                        ),
                        "Proporción cancelada"
                },
                {
                        "Duración prevista promedio",
                        PanelResumen.unidad(
                                d.get("duracion_promedio"), " h"
                        ),
                        "Duración planificada"
                },
                {
                        "Anticipación promedio",
                        PanelResumen.unidad(
                                d.get("anticipacion_promedio"), " h"
                        ),
                        "Tiempo previo al inicio"
                },
                indicador(
                        "Extras cotizados",
                        d.get("total_extras"),
                        "Unidades de extras"
                )
        };
    }

    private String[][] indicadoresFinanzas()
            throws SQLException {

        Map<String, Object> d = Consultas.consultar(
                conexion,
                Consultas.Funcion.RESUMEN_FINANZAS,
                filtros
        ).get(0);

        return new String[][]{
                {
                        "Ingresos netos de Turo",
                        PanelResumen.moneda(
                                d.get("ingresos_turo")
                        ),
                        "Ingresos netos en USD"
                },
                {
                        "Importe de anfitriones",
                        PanelResumen.moneda(
                                d.get("importe_anfitriones")
                        ),
                        "Importe asignado en USD"
                },
                {
                        "Impuestos",
                        PanelResumen.moneda(
                                d.get("impuestos")
                        ),
                        "Impuestos netos"
                },
                {
                        "Ingreso medio por reserva",
                        PanelResumen.moneda(
                                d.get("ingreso_promedio")
                        ),
                        "Promedio por reserva"
                }
        };
    }

    private String[] indicador(
            String nombre,
            Object valor,
            String descripcion
    ) {

        return new String[]{
                nombre,
                PanelResumen.formato(valor, 0),
                descripcion
        };
    }

    private void columnas(String... definiciones) {

        claves = new String[definiciones.length];

        encabezados = new String[definiciones.length];

        for (int i = 0; i < definiciones.length; i++) {

            String[] partes =
                    definiciones[i].split("\\|", 2);

            claves[i] = partes[0];

            encabezados[i] = partes[1];
        }
    }

    private void agregarGrafico(ChartPanel grafico) {

        graficos.add(grafico.getChart());

        JPanel contenedor =
                PanelResumen.contenedorGrafico(grafico);

        contenedor.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        contenedor.setPreferredSize(
                new Dimension(900, 300)
        );

        contenedor.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 300)
        );

        resumen.add(contenedor);

        resumen.add(Box.createVerticalStrut(12));
    }

    private void filtrarTabla() {

        if (claves == null) {
            return;
        }

        String texto = buscar.getText()
                .trim()
                .toLowerCase(Locale.ROOT);

        visibles = new ArrayList<>();

        for (Map<String, Object> fila : registros) {

            boolean coincide = texto.isEmpty();

            for (String clave : claves) {

                Object valor = fila.get(clave);

                if (valor != null
                        && valor.toString()
                        .toLowerCase(Locale.ROOT)
                        .contains(texto)) {

                    coincide = true;
                    break;
                }
            }

            if (coincide) {
                visibles.add(fila);
            }
        }

        String claveOrden = claves[columnaOrden];

        Comparator<Map<String, Object>> comparador =
                (a, b) -> comparar(
                        a.get(claveOrden),
                        b.get(claveOrden)
                );

        if (!ascendente) {
            comparador = comparador.reversed();
        }

        visibles.sort(comparador);

        pagina = 0;

        mostrarPagina();
    }

    private int comparar(Object a, Object b) {

        if (a == null && b == null) {
            return 0;
        }

        if (a == null) {
            return 1;
        }

        if (b == null) {
            return -1;
        }

        if (a instanceof Number
                && b instanceof Number) {

            return new java.math.BigDecimal(
                    a.toString()
            ).compareTo(
                    new java.math.BigDecimal(b.toString())
            );
        }

        return a.toString()
                .compareToIgnoreCase(b.toString());
    }

    private void mostrarPagina() {

        modelo.setRowCount(0);

        int inicio = pagina * TAMANO_PAGINA;

        int fin = Math.min(
                inicio + TAMANO_PAGINA,
                visibles.size()
        );

        for (int i = inicio; i < fin; i++) {

            Map<String, Object> fila = visibles.get(i);

            Object[] datos = new Object[claves.length];

            for (int j = 0; j < claves.length; j++) {

                Object valor = fila.get(claves[j]);

                datos[j] = valor == null ? "—" : valor;
            }

            modelo.addRow(datos);
        }

        int totalPaginas = Math.max(
                1,
                (visibles.size() + TAMANO_PAGINA - 1)
                        / TAMANO_PAGINA
        );

        contador.setText(
                PanelResumen.formato(visibles.size(), 0)
                        + " registros  |  Página "
                        + (pagina + 1)
                        + " de "
                        + totalPaginas
        );
    }

    private void exportarPDF() {

        JFileChooser selector = new JFileChooser();

        selector.setDialogTitle("Guardar reporte PDF");

        selector.setFileFilter(
                new javax.swing.filechooser.FileNameExtensionFilter(
                        "Documento PDF", "pdf"
                )
        );

        selector.setSelectedFile(
                new File(
                        "TuroDW_"
                                + tipo.getSelectedItem()
                                + ".pdf"
                )
        );

        if (selector.showSaveDialog(this)
                != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File archivo = selector.getSelectedFile();

        if (!archivo.getName()
                .toLowerCase(Locale.ROOT)
                .endsWith(".pdf")) {

            archivo = new File(
                    archivo.getAbsolutePath() + ".pdf"
            );
        }

        if (archivo.exists()) {

            int respuesta = JOptionPane.showConfirmDialog(
                    this,
                    "El archivo ya existe. ¿Deseas reemplazarlo?",
                    "Guardar reporte",
                    JOptionPane.YES_NO_OPTION
            );

            if (respuesta != JOptionPane.YES_OPTION) {
                return;
            }
        }

        try {

            int modalidad = 0;

            if (!"Resumen ejecutivo".equals(tipo.getSelectedItem())) {

                String[] modalidades = {
                        "Reporte ejecutivo",
                        "Reporte detallado"
                };

                modalidad = JOptionPane.showOptionDialog(
                        this,
                        "Selecciona el contenido del PDF:",
                        "Modalidad de exportación",
                        JOptionPane.DEFAULT_OPTION,
                        JOptionPane.PLAIN_MESSAGE,
                        null,
                        modalidades,
                        modalidades[0]
                );

                if (modalidad < 0) {
                    return;
                }
            }

            ExportadorPDF.exportar(
                    archivo,
                    String.valueOf(tipo.getSelectedItem()),
                    filtros,
                    buscar.getText().trim(),
                    indicadores,
                    visibles,
                    claves,
                    encabezados,
                    graficos,
                    modalidad == 1
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Reporte generado correctamente.\n"
                            + archivo.getAbsolutePath(),
                    "Reporte PDF",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (Exception e) {
            mostrarError(e.getMessage());
        }
    }

    private void mostrarError(String mensaje) {

        JOptionPane.showMessageDialog(
                this,
                mensaje,
                "Reportes",
                JOptionPane.ERROR_MESSAGE
        );
    }

    private void agregar(JComponent componente) {

        componente.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        componente.setMaximumSize(
                new Dimension(
                        Integer.MAX_VALUE,
                        componente.getPreferredSize().height
                )
        );

        add(componente);

        add(Box.createVerticalStrut(14));
    }
}