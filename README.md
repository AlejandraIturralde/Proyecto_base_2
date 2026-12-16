<div align="center">

# 📊 TuroDW

### Dashboard de análisis de alquiler de vehículos

Una aplicación de escritorio para explorar reservas, finanzas, vehículos y usuarios mediante indicadores y reportes.

**`Java` · `PostgreSQL` · `Maven` · `JFreeChart`**

[Presentación](#presentación) · [Galería](#galería) · [Instalación](#instalación) · [Aprendizajes](#aprendizajes)

</div>

---

## Presentación

Proyecto académico de **Bases de Datos II** que conecta una aplicación Java con PostgreSQL para consultar y visualizar información de alquiler de vehículos.

El dashboard organiza el análisis en cinco secciones: resumen general, finanzas, vehículos, usuarios y reportes.

| Materia | Periodo | Estado |
|:---:|:---:|:---:|
| Bases de Datos II | [Completar] | [Completar] |

### ¿Qué permite hacer?

| Área | Funcionalidad |
|---|---|
| 📊 **Resumen general** | Consultar indicadores de reservas, viajes y cancelaciones. |
| 💰 **Finanzas** | Analizar ingresos, impuestos e importes de anfitriones. |
| 🚗 **Vehículos** | Explorar inventario, marcas, modelos y vehículos reservados. |
| 👥 **Usuarios** | Consultar viajeros, anfitriones, recurrencia y calificaciones. |
| 🔎 **Filtros** | Delimitar la información por tiempo, ubicación, marca y estado. |
| 📄 **Reportes** | Consultar resúmenes y exportar información a PDF. |

## Galería

<div align="center">

### Los datos desde distintas perspectivas

Un recorrido por los paneles de análisis de TuroDW.

*Pulsa sobre cualquier captura para verla en tamaño completo.*

</div>

### 📊 Resumen general

<div align="center">

#### 01 · Una visión del negocio

Indicadores de reservas, viajes finalizados, cancelaciones, duración prevista y anticipación promedio.

<a href="screenshots/resumen-general.png">
  <img src="screenshots/resumen-general.png"
       alt="Resumen general del dashboard TuroDW"
       width="850">
</a>

</div>

<br>

### 💰 Finanzas y vehículos

<table>
  <tr>
    <th width="50%" align="center">02 · Análisis financiero</th>
    <th width="50%" align="center">03 · Inventario y demanda</th>
  </tr>
  <tr>
    <td align="center">
      <br>
      <a href="screenshots/finanzas.png">
        <img src="screenshots/finanzas.png"
             alt="Panel de finanzas de TuroDW"
             width="420">
      </a>
      <br><br>
      <strong>El valor detrás de cada viaje</strong>
      <br>
      <sub>Ingresos, importes de anfitriones, impuestos y promedios por reserva.</sub>
      <br><br>
    </td>
    <td align="center">
      <br>
      <a href="screenshots/vehiculos.png">
        <img src="screenshots/vehiculos.png"
             alt="Panel de análisis de vehículos"
             width="420">
      </a>
      <br><br>
      <strong>Inteligencia sobre ruedas</strong>
      <br>
      <sub>Inventario, vehículos reservados, marcas, modelos y estado de la flota.</sub>
      <br><br>
    </td>
  </tr>
</table>

### 👥 Usuarios y experiencia

<div align="center">

#### 04 · Las personas detrás de cada viaje

Indicadores de viajeros, anfitriones, recurrencia, calificaciones, reseñas y reclamos.

<a href="screenshots/usuarios.png">
  <img src="screenshots/usuarios.png"
       alt="Panel de usuarios y experiencia"
       width="850">
</a>

</div>

<br>

### 📄 Reportes

<div align="center">

#### 05 · De la consulta al reporte

Selección del tipo de reporte, consulta de indicadores y exportación a PDF.

<a href="screenshots/reportes.png">
  <img src="screenshots/reportes.png"
       alt="Panel de reportes y exportación a PDF"
       width="850">
</a>

</div>

---

## Filtros de análisis

Las pantallas permiten delimitar la información mediante:

- Periodicidad, año y periodo.
- Rango de fechas.
- País, región y ciudad.
- Marca del vehículo.
- Estado.

Los botones **Aplicar filtros** y **Restablecer** permiten actualizar la selección y volver a la configuración inicial.

## Tecnologías

| Tecnología | Uso en el proyecto |
|---|---|
| **Java 21** | Lógica de la aplicación. |
| **Swing** | Interfaz gráfica de escritorio. |
| **FlatLaf** | Apariencia visual de los componentes. |
| **PostgreSQL** | Almacenamiento y consulta de información. |
| **JDBC** | Conexión entre Java y PostgreSQL. |
| **JFreeChart** | Visualización de gráficos. |
| **OpenPDF** | Generación de archivos PDF. |
| **Maven** | Gestión de dependencias y compilación. |
| **Git y GitHub** | Control de versiones y publicación del código. |

## Instalación

### Requisitos

- JDK 21.
- IntelliJ IDEA u otro entorno compatible con Maven.
- PostgreSQL y pgAdmin.
- Respaldo `database/turo_final.backup`.

### 1. Clonar el repositorio

```bash
git clone https://github.com/AlejandraIturralde/Proyecto_base_2.git
cd Proyecto_base_2
```

### 2. Restaurar la base de datos

1. Abrir pgAdmin y conectarse al servidor PostgreSQL.
2. Hacer clic derecho en **Databases → Create → Database**.
3. Crear una base vacía llamada `turo_final`.
4. Hacer clic derecho sobre la base y seleccionar **Restore**.
5. Seleccionar `database/turo_final.backup`.
6. Elegir el formato **Custom**, si la ventana solicita el formato.
7. Ejecutar la restauración y revisar que termine sin errores.

El archivo `.backup` es un respaldo de PostgreSQL. Debe conservar su extensión.

### 3. Configurar la conexión

Abrir `src/Conexion.java` y ajustar:

- Servidor y puerto de PostgreSQL.
- Nombre de la base restaurada.
- Usuario local.
- Contraseña local.

Ejemplo de URL JDBC:

```text
jdbc:postgresql://localhost:5432/turo_final
```

### 4. Abrir y ejecutar la aplicación

1. Abrir el proyecto en IntelliJ IDEA seleccionando `pom.xml`.
2. Configurar el JDK 21.
3. Esperar a que Maven descargue las dependencias.
4. Conservar la carpeta `resources`, que contiene las imágenes.
5. Ejecutar `src/Main.java`.

Pentaho no es necesario para ejecutar la aplicación con la base de datos preparada.

## Uso

1. Abrir **Resumen general** para consultar los indicadores principales.
2. Seleccionar los filtros de análisis y pulsar **Aplicar filtros**.
3. Explorar los paneles **Finanzas**, **Vehículos** y **Usuarios**.
4. Utilizar **Restablecer** para limpiar la selección.
5. Entrar a **Reportes**, seleccionar el tipo y pulsar **Exportar PDF**.

## Organización del proyecto

| Carpeta o archivo | Responsabilidad |
|---|---|
| `src/Main.java` | Inicio de la aplicación. |
| `src/Conexion.java` | Conexión con PostgreSQL. |
| `src/Consultas.java` | Consultas de datos. |
| `src/VentanaPrincipal.java` | Ventana principal y navegación. |
| `src/PanelResumen.java` | Indicadores generales. |
| `src/PanelFinanzas.java` | Información financiera. |
| `src/PanelVehiculos.java` | Análisis de vehículos. |
| `src/PanelUsuarios.java` | Análisis de usuarios. |
| `src/PanelFiltros.java` | Controles de filtrado. |
| `src/PanelReportes.java` | Panel de reportes. |
| `src/Graficos.java` | Construcción de gráficos. |
| `src/ExportadorPDF.java` | Exportación a PDF. |
| `resources/` | Recursos gráficos. |
| `database/turo_final.backup` | Respaldo de PostgreSQL. |
| `screenshots/` | Capturas de la aplicación. |
| `pom.xml` | Configuración y dependencias Maven. |

## Métricas de Progreso

| Indicador | Valor |
|---|---|
| Commits totales | 17 |
| Issues cerrados / PRs fusionados | 0/0 |
| Cobertura de pruebas | No medida |
| Última actualización | 2026-12-13 |

## Aprendizajes

### Habilidades desarrolladas

Aprendí a integrar consultas de PostgreSQL con una aplicación Java y a presentar sus resultados mediante indicadores, gráficos y reportes.

### Qué funcionó bien

Organizar el dashboard en paneles permitió separar los distintos temas de análisis. Los filtros facilitaron explorar la información por fechas, ubicación, marca y estado.

### Qué se podría mejorar

Incorporaría pruebas para comprobar los cálculos de los indicadores y los resultados de las consultas. También documentaría con más detalle las definiciones de cada métrica y la configuración inicial.

### Conceptos aplicados

Consultas SQL, agregación de datos, conexión mediante JDBC, visualización de información y análisis mediante indicadores.

## Validación pendiente

Comprobar la restauración del respaldo y la ejecución completa de la aplicación en otra computadora.

## Equipo de trabajo

- [Alejandra Iturralde](https://github.com/AlejandraIturralde)
- [Jerissel Sanchez](https://github.com/jerisselsanchez)
- [Jeremy Sanchez](https://github.com/Jechez69)
- [Marcos Lopez](https://github.com/Marcuscode-pro)

---

<div align="center">

### TuroDW · Portafolio académico

[Perfil de GitHub](https://github.com/AlejandraIturralde) · [Ver portafolio](https://alejandraiturralde.github.io/)

</div>
