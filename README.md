<div align="center">

# 🐾 Pet Home Boarding

### Sistema de alojamiento y cuidado de mascotas

Una aplicación de escritorio que conecta a propietarios y cuidadores para organizar la estancia de sus mascotas.

**`Java` · `Swing` · `PostgreSQL` · `JDBC`**

[Presentación](#presentación) · [Galería](#galería) · [Instalación](#instalación) · [aprendizajes](#aprendizajes)

</div>

---

## Presentación

Proyecto académico de **Bases de Datos I** para gestionar mascotas, alojamientos, reservas y pagos mediante una aplicación Java conectada a PostgreSQL.

El sistema dispone de tres perfiles de acceso:

| 🐾 Usuario | 🏡 Cuidador | 📊 Administrador |
|:---:|:---:|:---:|
| Explora alojamientos y gestiona las reservas de sus mascotas. | Administra alojamientos y atiende las reservas recibidas. | Supervisa la plataforma, los pagos y los reportes. |

| Materia | Periodo | Estado |
|:---:|:---:|:---:|
| Bases de Datos I | 2026-1 | Completado |

### ¿Qué permite hacer?

| Área | Funcionalidad |
|---|---|
| 👤 **Cuentas** | Registro, inicio de sesión y recuperación de contraseña. |
| 🐕 **Mascotas** | Gestión de mascotas e información de cuidado. |
| 🏡 **Alojamientos** | Consulta de características, precios y cuidadores. |
| 📅 **Reservas** | Solicitud y seguimiento de las estadías. |
| 💳 **Pagos** | Registro y seguimiento de pagos. |
| 🚗 **Transporte** | Gestión del transporte asociado a las reservas. |
| ⭐ **Reseñas** | Registro de valoraciones de las estadías. |
| 📊 **Administración** | Indicadores, consultas y reportes en PDF. |

## Galería

<div align="center">

### Una plataforma, tres experiencias

Recorrido por las pantallas del usuario, cuidador y administrador.

*Pulsa sobre cualquier captura para verla en tamaño completo.*

</div>

### 🐾 Experiencia del usuario

<table>
  <tr>
    <th width="50%" align="center">01 · Explorar un alojamiento</th>
    <th width="50%" align="center">02 · Solicitar una reserva</th>
  </tr>
  <tr>
    <td align="center">
      <br>
      <a href="screenshots/detalle-alojamiento.png">
        <img src="screenshots/detalle-alojamiento.png"
             alt="Detalle de un alojamiento para mascotas"
             width="420">
      </a>
      <br><br>
      <strong>Conocer antes de reservar</strong>
      <br>
      <sub>Características, precio, capacidad y datos del cuidador.</sub>
      <br><br>
    </td>
    <td align="center">
      <br>
      <a href="screenshots/crear-reserva.png">
        <img src="screenshots/crear-reserva.png"
             alt="Formulario y confirmación de una solicitud de reserva"
             width="420">
      </a>
      <br><br>
      <strong>Preparar la estancia</strong>
      <br>
      <sub>Selección de fechas e instrucciones para el cuidador.</sub>
      <br><br>
    </td>
  </tr>
</table>

### 📅 Seguimiento de las estadías

<table>
  <tr>
    <th width="50%" align="center">03 · Reservas del usuario</th>
    <th width="50%" align="center">04 · Reservas del cuidador</th>
  </tr>
  <tr>
    <td align="center">
      <br>
      <a href="screenshots/reservas-usuario.png">
        <img src="screenshots/reservas-usuario.png"
             alt="Seguimiento de reservas desde el perfil de usuario"
             width="420">
      </a>
      <br><br>
      <strong>Todo sobre la reserva</strong>
      <br>
      <sub>Estado de la estadía, pagos y preparación de la estancia.</sub>
      <br><br>
    </td>
    <td align="center">
      <br>
      <a href="screenshots/reservas-cuidador.png">
        <img src="screenshots/reservas-cuidador.png"
             alt="Gestión de reservas desde el perfil de cuidador"
             width="420">
      </a>
      <br><br>
      <strong>Organizar el cuidado</strong>
      <br>
      <sub>Consulta de reservas, importes y entrega de mascotas.</sub>
      <br><br>
    </td>
  </tr>
</table>

### 📊 Administración y análisis

<div align="center">

#### 05 · Dashboard general

Indicadores de ingresos, reservas, cuidadores, alojamientos y usuarios.

<a href="screenshots/dashboard-administrador.png">
  <img src="screenshots/dashboard-administrador.png"
       alt="Dashboard general del administrador"
       width="850">
</a>

</div>

<br>

<table>
  <tr>
    <th width="50%" align="center">06 · Evolución del negocio</th>
    <th width="50%" align="center">07 · Distribución de estados</th>
  </tr>
  <tr>
    <td align="center">
      <br>
      <a href="screenshots/graficos-ingresos.png">
        <img src="screenshots/graficos-ingresos.png"
             alt="Gráficos de ingresos y demanda de reservas"
             width="420">
      </a>
      <br><br>
      <strong>Ingresos y demanda</strong>
      <br>
      <sub>Visualización del comportamiento de la plataforma en el tiempo.</sub>
      <br><br>
    </td>
    <td align="center">
      <br>
      <a href="screenshots/estadisticas-reservas.png">
        <img src="screenshots/estadisticas-reservas.png"
             alt="Distribución de estados de reservas y solicitudes"
             width="420">
      </a>
      <br><br>
      <strong>Estado de las operaciones</strong>
      <br>
      <sub>Distribución de reservas y solicitudes de cuidadores.</sub>
      <br><br>
    </td>
  </tr>
</table>

<div align="center">

#### 08 · Reportes administrativos

Consulta por periodo, información detallada y exportación a PDF.

<a href="screenshots/reportes-administrativos.png">
  <img src="screenshots/reportes-administrativos.png"
       alt="Panel de generación de reportes administrativos"
       width="850">
</a>

</div>

---

## Tecnologías

| Tecnología | Uso en el proyecto |
|---|---|
| **Java** | Lógica de la aplicación. |
| **Swing y AWT** | Interfaz gráfica de escritorio. |
| **PostgreSQL** | Almacenamiento y gestión de información. |
| **JDBC** | Conexión entre Java y PostgreSQL. |
| **PL/pgSQL** | Funciones y triggers de la base de datos. |
| **IntelliJ IDEA** | Entorno de desarrollo. |
| **Git y GitHub** | Control de versiones y publicación del código. |

## Instalación

### Requisitos

- JDK configurado en el entorno de desarrollo. La configuración local revisada utiliza OpenJDK 26.
- PostgreSQL 18.
- pgAdmin o las herramientas de línea de comandos de PostgreSQL.
- IntelliJ IDEA u otro entorno compatible con Java.
- Controlador JDBC `postgresql-42.7.13.jar`.
- Archivo `database/hotel_mascotas.sql`.

### 1. Clonar el repositorio

```bash
git clone https://github.com/AlejandraIturralde/proyecto_base_1.git
cd proyecto_base_1
```

### 2. Preparar la base de datos

El archivo `database/hotel_mascotas.sql` contiene la estructura de la base de datos: tablas, funciones, secuencias, restricciones y triggers.

**El respaldo no incluye registros.** Para recorrer las funcionalidades será necesario registrar o preparar la información inicial requerida por el sistema.

Desde CMD, con las herramientas de PostgreSQL disponibles:

```cmd
createdb -U postgres hotel_mascotas
psql -U postgres -d hotel_mascotas -v ON_ERROR_STOP=1 -f "database\hotel_mascotas.sql"
```

La base de destino debe estar vacía.

### 3. Configurar la conexión

Abrir `src/conexion/ConexionBD.java` y ajustar la URL, el usuario y la contraseña según el entorno local.

Ejemplo de URL:

```text
jdbc:postgresql://localhost:5432/hotel_mascotas
```

### 4. Configurar y ejecutar Java

1. Abrir el proyecto en IntelliJ IDEA.
2. Seleccionar el JDK.
3. Marcar `src` como carpeta de código fuente.
4. Agregar `postgresql-42.7.13.jar` como dependencia del módulo.
5. Si la dependencia apunta a una ruta de otra computadora, seleccionar la ubicación local del archivo.
6. Ejecutar `src/principal/Main.java`.

## Uso

### Usuario

- Registrar una cuenta e iniciar sesión.
- Registrar las mascotas.
- Explorar los alojamientos y consultar sus características.
- Solicitar una reserva.
- Consultar el estado de la reserva y registrar los pagos correspondientes.

### Cuidador

- Administrar sus alojamientos.
- Atender las solicitudes recibidas.
- Consultar las reservas y la información de cuidado.
- Gestionar el seguimiento de las estadías.

### Administrador

- Consultar los indicadores generales.
- Revisar solicitudes y pagos.
- Supervisar usuarios, cuidadores y alojamientos.
- Generar reportes administrativos.

## Organización del proyecto

| Carpeta o archivo | Responsabilidad |
|---|---|
| `src/conexion/` | Conexión con PostgreSQL. |
| `src/dao/` | Acceso a datos y servicio de correo. |
| `src/modelo/` | Clases del modelo. |
| `src/principal/` | Punto de entrada de la aplicación. |
| `src/sesion/` | Gestión de la sesión. |
| `src/vista/` | Pantallas y generación de PDF. |
| `src/imagenes/` | Recursos gráficos. |
| `database/hotel_mascotas.sql` | Estructura de la base de datos. |
| `screenshots/` | Capturas de la aplicación. |

## Métricas de Progreso

| Indicador | Valor |
|---|---|
| Commits totales | 15 |
| Issues cerrados / PRs fusionados | 0/0 |
| Cobertura de pruebas | No medida |
| Última actualización | 2026-12-13 |

## Aprendizajes

### Habilidades desarrolladas

Aprendí a conectar una aplicación Java con PostgreSQL mediante JDBC y a gestionar información desde una interfaz gráfica. También reforcé el diseño de tablas y las relaciones entre entidades.

### Qué funcionó bien

Organizar la información en tablas relacionadas permitió conectar usuarios, mascotas, alojamientos y reservas. Las funciones y los triggers ayudaron a aplicar reglas y validar operaciones desde la base de datos.

### Qué se podría mejorar

Mejoraría la separación entre la interfaz gráfica y las consultas SQL. También incorporaría pruebas y datos ficticios iniciales para facilitar la ejecución del sistema en otra computadora.

### Conceptos aplicados

Modelo relacional, claves primarias y foráneas, restricciones de integridad, consultas SQL, funciones, triggers y transacciones.

### Aprendizaje sobre respaldos

Aprendí a diferenciar un respaldo completo de uno que contiene únicamente la estructura y a preparar una versión sin registros personales para compartir el proyecto.

## Validación pendiente

Comprobar la restauración del archivo SQL y la ejecución completa en una base de datos vacía.

## Equipo de trabajo

- [Alejandra Iturralde](https://github.com/AlejandraIturralde)

---

<div align="center">

### Pet Home Boarding · Portafolio académico

[Perfil de GitHub](https://github.com/AlejandraIturralde) · [Ver portafolio](https://alejandraiturralde.github.io/)

</div>
