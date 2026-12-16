# TuroDW — Dashboard de análisis de alquiler de vehículos

Materia: Bases de Datos II | Periodo: [2026-2] | Estado: [Completado]

Aplicación de escritorio desarrollada en Java para consultar y visualizar información de una base de datos PostgreSQL mediante indicadores, gráficos y reportes.

## Equipo de trabajo

- [Alejandra Iturralde](https://github.com/AlejandraIturralde)
- [Jerissel Sanchez](https://github.com/jerisselsanchez)
- [Marcos Lopez](https://github.com/Marcuscode-pro)
- [Jeremy Sanchez](https://github.com/Jechez69)

## Capturas / Demo

### Resumen general

Vista principal del dashboard con indicadores de reservas, viajes finalizados, cancelaciones y duración promedio.

<p align="center">
  <a href="docs/screenshots/resumen-general.png">
    <img src="docs/screenshots/resumen-general.png"
         alt="Dashboard de resumen general de TuroDW"
         width="850">
  </a>
</p>

<details>
<summary><strong>💰 Ver panel de finanzas</strong></summary>

Análisis de ingresos, importes de anfitriones, impuestos e ingreso medio por reserva.

![Panel de finanzas](docs/screenshots/finanzas.png)

</details>

<details>
<summary><strong>🚗 Ver panel de vehículos</strong></summary>

Indicadores del inventario, vehículos reservados, marcas y modelos.

![Panel de vehículos](docs/screenshots/vehiculos.png)

</details>

<details>
<summary><strong>👥 Ver panel de usuarios y experiencia</strong></summary>

Información sobre viajeros, anfitriones, recurrencia, calificaciones, reseñas y reclamos.

![Panel de usuarios y experiencia](docs/screenshots/usuarios.png)

</details>

<details>
<summary><strong>📄 Ver panel de reportes</strong></summary>

Selección del tipo de reporte, consulta de indicadores y opción de exportación a PDF.

![Panel de reportes](docs/screenshots/reportes.png)

</details>

Las pantallas incluyen filtros por periodicidad, año, rango de fechas, ubicación, marca y estado.

La aplicación se ejecuta localmente como programa de escritorio.

## Funcionalidad

El proyecto incluye módulos para:

- Resumen de indicadores.
- Visualización de gráficos.
- Consulta de información de vehículos.
- Consulta de información de usuarios.
- Análisis financiero.
- Filtrado de información.
- Generación de reportes y exportación a PDF.

## Tecnologías

- Java 21.
- Maven.
- PostgreSQL y JDBC.
- Swing y FlatLaf para la interfaz gráfica.
- JFreeChart para los gráficos.
- OpenPDF para la generación de PDF.
- Git y GitHub para el control de versiones.

## Ejecución

### Requisitos

- JDK 21.
- Maven, disponible directamente o mediante IntelliJ IDEA.
- PostgreSQL y pgAdmin.
- Respaldo `database/turo_final.backup`.

### 1. Clonar el repositorio

    git clone https://github.com/AlejandraIturralde/Proyecto_base_2.git
    cd Proyecto_base_2

### 2. Restaurar la base de datos

1. Abrir pgAdmin y conectarse al servidor PostgreSQL.
2. Hacer clic derecho en Databases → Create → Database.
3. Crear una base vacía llamada `turo_final`.
4. Hacer clic derecho sobre esa base y seleccionar Restore.
5. Seleccionar el archivo `database/turo_final.backup`.
6. Elegir el formato Custom, si la ventana solicita el formato.
7. Ejecutar la restauración y comprobar que termine sin errores.

El archivo `.backup` es un respaldo de PostgreSQL; no debe renombrarse como `.sql`.

### 3. Configurar la conexión

Abrir `src/Conexion.java` y configurar:

- Servidor y puerto de PostgreSQL.
- Nombre de la base restaurada: `turo_final`.
- Usuario local de PostgreSQL.
- Contraseña local de PostgreSQL.

Ejemplo de URL JDBC:

    jdbc:postgresql://localhost:5432/turo_final

Las credenciales deben corresponder al entorno de cada usuario.

### 4. Abrir y ejecutar la aplicación

1. Abrir el proyecto en IntelliJ IDEA seleccionando `pom.xml`.
2. Configurar el JDK 21.
3. Esperar a que Maven descargue las dependencias.
4. Conservar la carpeta `resources`, que contiene las imágenes.
5. Ejecutar `src/Main.java`.

Pentaho no es necesario para ejecutar la aplicación con la base de datos restaurada.

## Estructura del proyecto

    Proyecto_base_2/
    ├── database/
    │   └── turo_final.backup
    ├── resources/
    │   └── imagenes/
    ├── src/
    │   ├── Main.java
    │   ├── Conexion.java
    │   ├── Consultas.java
    │   ├── VentanaPrincipal.java
    │   ├── PanelResumen.java
    │   ├── PanelVehiculos.java
    │   ├── PanelUsuarios.java
    │   ├── PanelFinanzas.java
    │   ├── PanelFiltros.java
    │   ├── PanelReportes.java
    │   ├── Graficos.java
    │   └── ExportadorPDF.java
    ├── pom.xml
    └── README.md

## Métricas de Progreso

| Indicador | Valor |
|---|---|
| Commits totales | 13 |
| Issues cerrados / PRs fusionados | 0/0 |
| Cobertura de pruebas | No medida |
| Última actualización | 2026-12-15 |

## Reflexión y Aprendizajes

- **Habilidades desarrolladas:** Aprendí a integrar consultas de PostgreSQL con una aplicación Java y a presentar sus resultados mediante indicadores, gráficos y reportes.

- **Qué funcionó bien:** La organización del dashboard en paneles permitió separar la información de vehículos, usuarios y finanzas, facilitando su consulta.

- **Qué se podría mejorar:** Incorporaría pruebas para comprobar los resultados de las consultas y mejoraría la documentación de los indicadores y de la configuración inicial.

- **Conceptos clave aplicados de la materia:** Consultas SQL, agregación de datos, conexión mediante JDBC y organización de información para su análisis.


