import java.sql.*;
import java.time.LocalDate;
import java.util.*;

public class Consultas {

    public record Filtros(
            LocalDate desde,
            LocalDate hasta,
            String pais,
            String region,
            String ciudad,
            String marca,
            String estado
    ) {
        public static Filtros todos() {
            return new Filtros(
                    null, null, null, null,
                    null, null, null
            );
        }
    }

    public enum Funcion {

        RESUMEN_RESERVAS(
                "SELECT * FROM dw.fn_resumen_reservas(?,?,?,?,?,?,?)"),

        RESERVAS_ESTADO(
                "SELECT * FROM dw.fn_reservas_por_estado(?,?,?,?,?,?,?)"),

        TENDENCIA_RESERVAS(
                "SELECT * FROM dw.fn_tendencia_reservas(?,?,?,?,?,?,?,?)"),

        GEOGRAFIA(
                "SELECT * FROM dw.fn_reservas_geografia(?,?,?,?,?,?,?,?)"),

        RESUMEN_FINANZAS(
                "SELECT * FROM dw.fn_resumen_finanzas(?,?,?,?,?,?,?)"),

        TENDENCIA_FINANZAS(
                "SELECT * FROM dw.fn_tendencia_finanzas(?,?,?,?,?,?,?,?)"),

        FINANZAS_CATEGORIA(
                "SELECT * FROM dw.fn_finanzas_categoria(?,?,?,?,?,?,?,?)"),

        RESUMEN_VEHICULOS(
                "SELECT * FROM dw.fn_resumen_vehiculos(?,?,?,?,?,?,?)"),

        VEHICULOS_CATEGORIA(
                "SELECT * FROM dw.fn_vehiculos_categoria(?,?,?,?,?,?,?,?)"),

        RESUMEN_USUARIOS(
                "SELECT * FROM dw.fn_resumen_usuarios(?,?,?,?,?,?,?)"),

        USUARIOS_CATEGORIA(
                "SELECT * FROM dw.fn_usuarios_categoria(?,?,?,?,?,?,?,?)"),

        TENDENCIA_CALIFICACIONES(
                "SELECT * FROM dw.fn_tendencia_calificaciones(?,?,?,?,?,?,?,?)"),

        REPORTE_DETALLADO(
                "SELECT * FROM dw.fn_reporte_detallado(?,?,?,?,?,?,?)");

        private final String sql;

        Funcion(String sql) {
            this.sql = sql;
        }
    }

    public static List<Map<String, Object>> consultar(
            Connection conexion,
            Funcion funcion,
            Filtros filtros,
            String... adicionales
    ) throws SQLException {

        List<Object> parametros = new ArrayList<>();

        parametros.add(filtros.desde());
        parametros.add(filtros.hasta());
        parametros.add(filtros.pais());
        parametros.add(filtros.region());
        parametros.add(filtros.ciudad());
        parametros.add(filtros.marca());
        parametros.add(filtros.estado());

        parametros.addAll(Arrays.asList(adicionales));

        return ejecutar(
                conexion,
                funcion.sql,
                parametros.toArray()
        );
    }

    public static List<Map<String, Object>> inventario(
            Connection conexion,
            String marca
    ) throws SQLException {

        return ejecutar(
                conexion,
                "SELECT * FROM dw.fn_inventario_estado(?)",
                marca
        );
    }

    public static List<String> opciones(
            Connection conexion,
            String tipo,
            String pais,
            String region
    ) throws SQLException {

        List<Map<String, Object>> resultados = ejecutar(
                conexion,
                "SELECT * FROM dw.fn_opciones_filtro(?,?,?)",
                tipo, pais, region
        );

        List<String> opciones = new ArrayList<>();

        for (Map<String, Object> fila : resultados) {
            opciones.add(fila.get("opcion").toString());
        }

        return opciones;
    }

    private static List<Map<String, Object>> ejecutar(
            Connection conexion,
            String sql,
            Object... parametros
    ) throws SQLException {

        List<Map<String, Object>> resultados = new ArrayList<>();

        try (PreparedStatement ps =
                     conexion.prepareStatement(sql)) {

            for (int i = 0; i < parametros.length; i++) {

                if (parametros[i] instanceof LocalDate fecha) {
                    ps.setDate(
                            i + 1,
                            java.sql.Date.valueOf(fecha)
                    );
                } else {
                    ps.setObject(i + 1, parametros[i]);
                }
            }

            try (ResultSet rs = ps.executeQuery()) {

                ResultSetMetaData metadata = rs.getMetaData();

                int columnas = metadata.getColumnCount();

                while (rs.next()) {

                    Map<String, Object> fila =
                            new LinkedHashMap<>();

                    for (int i = 1; i <= columnas; i++) {
                        fila.put(
                                metadata.getColumnLabel(i),
                                rs.getObject(i)
                        );
                    }

                    resultados.add(fila);
                }
            }
        }

        return resultados;
    }
}
