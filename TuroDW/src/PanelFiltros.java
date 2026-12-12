import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.*;
import java.time.temporal.*;
import java.util.List;

public class PanelFiltros extends Tema.PanelRedondeado {

    private final Connection conexion;
    private final Runnable alAplicar;

    private final String TODOS = "Todos";

    private final JComboBox<String> periodicidad =
            new JComboBox<>(new String[]{
                    "Todo el historial", "Diario", "Semanal",
                    "Mensual", "Bimestral", "Trimestral",
                    "Cuatrimestral", "Semestral", "Anual",
                    "Personalizado"
            });

    private final JComboBox<String> anio = new JComboBox<>();
    private final JComboBox<String> periodo = new JComboBox<>();

    private final JComboBox<String> pais = new JComboBox<>();
    private final JComboBox<String> region = new JComboBox<>();
    private final JComboBox<String> ciudad = new JComboBox<>();
    private final JComboBox<String> marca = new JComboBox<>();
    private final JComboBox<String> estado = new JComboBox<>();

    private final JTextField desde = new JTextField();
    private final JTextField hasta = new JTextField();

    private boolean actualizando = false;

    private final String[] meses = {
            "Enero", "Febrero", "Marzo", "Abril",
            "Mayo", "Junio", "Julio", "Agosto",
            "Septiembre", "Octubre", "Noviembre", "Diciembre"
    };

    public PanelFiltros(
            Connection conexion,
            Runnable alAplicar
    ) throws SQLException {

        super(Tema.TARJETA, 22);

        this.conexion = conexion;
        this.alAplicar = alAplicar;

        setLayout(new BorderLayout(12, 12));

        setBorder(BorderFactory.createEmptyBorder(
                15, 18, 15, 18
        ));

        JPanel encabezado = new JPanel(new BorderLayout());

        encabezado.setOpaque(false);

        encabezado.add(
                Tema.etiqueta(
                        "Filtros de análisis",
                        16,
                        Tema.TEXTO,
                        Font.BOLD
                ),
                BorderLayout.WEST
        );

        JPanel acciones = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 8, 0)
        );

        acciones.setOpaque(false);

        JButton limpiar = Tema.boton(
                "Restablecer",
                Tema.SUPERFICIE,
                Tema.SECUNDARIO
        );

        JButton aplicar = Tema.boton(
                "Aplicar filtros",
                Tema.MORADO,
                Color.WHITE
        );

        acciones.add(limpiar);
        acciones.add(aplicar);

        encabezado.add(acciones, BorderLayout.EAST);

        add(encabezado, BorderLayout.NORTH);

        JPanel campos = new JPanel(new GridLayout(2, 5, 12, 10));

        campos.setOpaque(false);

        campos.add(campo("Periodicidad", periodicidad));
        campos.add(campo("Año", anio));
        campos.add(campo("Período", periodo));
        campos.add(campo("Desde (AAAA-MM-DD)", desde));
        campos.add(campo("Hasta (AAAA-MM-DD)", hasta));

        campos.add(campo("País", pais));
        campos.add(campo("Región", region));
        campos.add(campo("Ciudad", ciudad));
        campos.add(campo("Marca", marca));
        campos.add(campo("Estado", estado));

        add(campos, BorderLayout.CENTER);

        actualizando = true;

        cargar(anio, "anio", null, null, false);
        cargar(pais, "pais", null, null, true);
        cargar(region, "region", null, null, true);
        cargar(ciudad, "ciudad", null, null, true);
        cargar(marca, "marca", null, null, true);
        cargar(estado, "estado", null, null, true);

        if (anio.getItemCount() > 0) {
            anio.setSelectedIndex(anio.getItemCount() - 1);
        }

        actualizando = false;

        periodicidad.addActionListener(e -> actualizarPeriodos());
        anio.addActionListener(e -> actualizarPeriodos());
        periodo.addActionListener(e -> actualizarFechas());

        pais.addActionListener(e -> actualizarRegiones());
        region.addActionListener(e -> actualizarCiudades());

        aplicar.addActionListener(e -> aplicarFiltros());
        limpiar.addActionListener(e -> restablecer());

        actualizarPeriodos();
    }

    private JPanel campo(String titulo, JComponent componente) {

        JPanel panel = new JPanel(new BorderLayout(0, 5));

        panel.setOpaque(false);

        panel.add(
                Tema.etiqueta(
                        titulo,
                        11,
                        Tema.SECUNDARIO,
                        Font.PLAIN
                ),
                BorderLayout.NORTH
        );

        componente.setPreferredSize(new Dimension(100, 34));

        panel.add(componente, BorderLayout.CENTER);

        return panel;
    }

    private void cargar(
            JComboBox<String> combo,
            String tipo,
            String paisActual,
            String regionActual,
            boolean incluirTodos
    ) throws SQLException {

        List<String> datos = Consultas.opciones(
                conexion,
                tipo,
                paisActual,
                regionActual
        );

        combo.removeAllItems();

        if (incluirTodos) {
            combo.addItem(TODOS);
        }

        for (String dato : datos) {
            combo.addItem(dato);
        }
    }

    private String valor(JComboBox<String> combo) {

        Object seleccionado = combo.getSelectedItem();

        if (seleccionado == null
                || TODOS.equals(seleccionado)) {
            return null;
        }

        return seleccionado.toString();
    }

    private void actualizarRegiones() {

        if (actualizando) {
            return;
        }

        actualizando = true;

        try {

            cargar(region, "region", valor(pais), null, true);

            cargar(ciudad, "ciudad", valor(pais), null, true);

        } catch (SQLException e) {
            mostrarError(e.getMessage());
        } finally {
            actualizando = false;
        }
    }

    private void actualizarCiudades() {

        if (actualizando) {
            return;
        }

        actualizando = true;

        try {

            cargar(
                    ciudad,
                    "ciudad",
                    valor(pais),
                    valor(region),
                    true
            );

        } catch (SQLException e) {
            mostrarError(e.getMessage());
        } finally {
            actualizando = false;
        }
    }

    private int anioSeleccionado() {

        String seleccionado = valor(anio);

        return seleccionado == null
                ? LocalDate.now().getYear()
                : Integer.parseInt(seleccionado);
    }

    private void actualizarPeriodos() {

        if (actualizando) {
            return;
        }

        actualizando = true;

        String tipo = valor(periodicidad);

        periodo.removeAllItems();

        boolean libre = "Personalizado".equals(tipo);
        boolean diario = "Diario".equals(tipo);
        boolean historial = "Todo el historial".equals(tipo);

        anio.setEnabled(!libre && !diario && !historial);

        switch (tipo) {

            case "Semanal" -> {

                int semanas = LocalDate.of(
                        anioSeleccionado(), 12, 28
                ).get(IsoFields.WEEK_OF_WEEK_BASED_YEAR);

                for (int i = 1; i <= semanas; i++) {
                    periodo.addItem("Semana " + i);
                }
            }

            case "Mensual" -> {
                for (String mes : meses) {
                    periodo.addItem(mes);
                }
            }

            case "Bimestral" -> agregarPeriodos(2);

            case "Trimestral" -> agregarPeriodos(3);

            case "Cuatrimestral" -> agregarPeriodos(4);

            case "Semestral" -> agregarPeriodos(6);

            case "Anual" -> periodo.addItem("Año completo");

            default -> periodo.addItem("No aplica");
        }

        periodo.setEnabled(
                !libre && !diario && !historial
                        && periodo.getItemCount() > 1
        );

        actualizando = false;

        actualizarFechas();
    }

    private void agregarPeriodos(int cantidadMeses) {

        for (int i = 0; i < 12; i += cantidadMeses) {

            periodo.addItem(
                    meses[i] + " - "
                            + meses[i + cantidadMeses - 1]
            );
        }
    }

    private void actualizarFechas() {

        if (actualizando) {
            return;
        }

        String tipo = valor(periodicidad);

        desde.setEditable(false);
        hasta.setEditable(false);

        if ("Todo el historial".equals(tipo)) {

            desde.setText("");
            hasta.setText("");

            return;
        }

        if ("Personalizado".equals(tipo)) {

            desde.setEditable(true);
            hasta.setEditable(true);

            return;
        }

        if ("Diario".equals(tipo)) {

            desde.setEditable(true);

            desde.setText(LocalDate.now().toString());
            hasta.setText("");

            return;
        }

        int y = anioSeleccionado();
        int indice = Math.max(0, periodo.getSelectedIndex());

        LocalDate inicio;
        LocalDate fin;

        if ("Semanal".equals(tipo)) {

            inicio = LocalDate.of(y, 1, 4)
                    .with(TemporalAdjusters.previousOrSame(
                            DayOfWeek.MONDAY
                    ))
                    .plusWeeks(indice);

            fin = inicio.plusDays(6);

        } else {

            int cantidad = switch (tipo) {
                case "Bimestral" -> 2;
                case "Trimestral" -> 3;
                case "Cuatrimestral" -> 4;
                case "Semestral" -> 6;
                case "Anual" -> 12;
                default -> 1;
            };

            inicio = LocalDate.of(
                    y,
                    indice * cantidad + 1,
                    1
            );

            fin = inicio.plusMonths(cantidad).minusDays(1);
        }

        desde.setText(inicio.toString());
        hasta.setText(fin.toString());
    }

    public Consultas.Filtros obtenerFiltros() {

        LocalDate fechaInicial = null;
        LocalDate fechaFinal = null;

        String tipo = valor(periodicidad);

        try {

            if (!"Todo el historial".equals(tipo)) {

                fechaInicial = LocalDate.parse(
                        desde.getText().trim()
                );

                if ("Diario".equals(tipo)) {

                    fechaFinal = fechaInicial;
                    hasta.setText(fechaInicial.toString());

                } else {

                    fechaFinal = LocalDate.parse(
                            hasta.getText().trim()
                    );
                }
            }

        } catch (DateTimeException e) {

            throw new IllegalArgumentException(
                    "Ingresa fechas válidas en formato AAAA-MM-DD."
            );
        }

        if (fechaInicial != null
                && fechaFinal != null
                && fechaInicial.isAfter(fechaFinal)) {

            throw new IllegalArgumentException(
                    "La fecha inicial no puede superar la fecha final."
            );
        }

        return new Consultas.Filtros(
                fechaInicial,
                fechaFinal,
                valor(pais),
                valor(region),
                valor(ciudad),
                valor(marca),
                valor(estado)
        );
    }

    public void seleccionar(String tipo, String dato) {

        JComboBox<String> combo = switch (tipo) {
            case "pais" -> pais;
            case "region" -> region;
            case "ciudad" -> ciudad;
            case "marca" -> marca;
            case "estado" -> estado;
            default -> null;
        };

        if (combo != null) {

            for (int i = 0; i < combo.getItemCount(); i++) {

                if (dato.equals(combo.getItemAt(i))) {

                    combo.setSelectedIndex(i);

                    aplicarFiltros();

                    return;
                }
            }
        }
    }

    private void aplicarFiltros() {

        try {

            obtenerFiltros();

            alAplicar.run();

        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        }
    }

    private void restablecer() {

        actualizando = true;

        periodicidad.setSelectedIndex(0);
        pais.setSelectedIndex(0);
        marca.setSelectedIndex(0);
        estado.setSelectedIndex(0);

        actualizando = false;

        actualizarRegiones();
        actualizarPeriodos();
        aplicarFiltros();
    }

    private void mostrarError(String mensaje) {

        JOptionPane.showMessageDialog(
                this,
                mensaje,
                "Filtros",
                JOptionPane.WARNING_MESSAGE
        );
    }
}