# Club de Running · Práctica 4 de Java: bases de datos

Autor: Jesús López Franco · 2.º DAM · IES El Majuelo · Curso 2026/27

## Descripción
Aplicación Swing (MVC) para un club de running. Cada **corredor** entra con su usuario y
contraseña y puede ver sus **carreras** una a una (y modificarlas, añadirlas o borrarlas)
o en un resumen con su foto, los km totales que lleva y una tabla con todas sus carreras.
La base de datos es PostgreSQL 17 y se ejecuta en un contenedor Docker.

## Esquema E/R
![Esquema E/R](docs/er.png)

Fuente del diagrama: `docs/er.dot` (Graphviz: `dot -Tpng docs/er.dot -o docs/er.png`).

Relación 1 → N: un corredor corre muchas carreras; cada carrera es de un corredor.

| Tabla | Campo | Tipo SQL | Tipo Java | Clave |
|---|---|---|---|---|
| corredor | corNumero | INTEGER | int | PK |
| corredor | corUsuario | VARCHAR(20) | String | UNIQUE |
| corredor | corContrasena | VARCHAR(100) | String | (hash salt:SHA-256) |
| corredor | corNombre | VARCHAR(50) | String | |
| corredor | corFoto | VARCHAR(50) | String | (fichero en `fotos/`) |
| corredor | corKmTotales | REAL | float | **campo calculado** = SUM(carrera.carDistancia) |
| carrera | carNumero | INTEGER | int | PK |
| carrera | carNombre | VARCHAR(60) | String | |
| carrera | carDistancia | REAL | float | |
| carrera | carFecha | DATE | LocalDate | |
| carrera | carTiempo | INTEGER | int | |
| carrera | corNumero | INTEGER | int | FK → corredor |

Script SQL: [`sql/01_club_running.sql`](sql/01_club_running.sql).

## Tecnologías
NetBeans 31 · JDK 21 · PostgreSQL 17 (Docker) · Librerías en `lib/`:
- `LGoodDatePicker-11.3.0.jar` (DatePicker)
- `postgresql.jar` (driver JDBC de PostgreSQL 42.7.15)

## Cómo ejecutarla
1. Arrancar la BD con Docker Compose (crea la BD y carga el script la primera vez):
   ```bash
   docker compose up -d
   docker compose logs -f        # esperar a "database system is ready to accept connections"
   ```
   O sin Compose, igual que en la guía de clase:
   ```bash
   docker pull postgres:17
   docker volume create club_running_datos
   docker run -d --name club_running_db --restart unless-stopped \
     -e POSTGRES_USER=admin -e POSTGRES_PASSWORD=admin1234 -e POSTGRES_DB=club_running \
     -p 5432:5432 -v club_running_datos:/var/lib/postgresql/data postgres:17
   docker exec -i club_running_db psql -U admin -d club_running < sql/01_club_running.sql
   ```
   Comprobarlo: `docker exec -it club_running_db psql -U admin -d club_running -c "SELECT * FROM corredor;"`
2. Copiar `db.properties.example` a `db.properties` y revisar los valores
   (si no existe `db.properties`, la aplicación usa los valores del `.example`).
3. Abrir el proyecto en NetBeans y comprobar que los dos `.jar` de `lib/` están en *Libraries*.
4. Ejecutar la clase principal `vista.Principal` (F6).

Parar la BD: `docker compose stop` · Borrarla con sus datos: `docker compose down -v`.

## Usuarios de prueba
| Usuario | Contraseña | Corredor |
|---|---|---|
| luis | 1234 | Luis Romero Gil (4 carreras) |
| ana | 1234 | Ana Morales Vega (3 carreras) |
| marta | 1234 | Marta Sánchez Ruiz (2 carreras) |
| pablo | 1234 | Pablo Ortega León (1 carrera, sin foto) |

## Estructura
- `modelo/`
  - `Corredor`: POJO de la tabla corredor (atributos, constructores y get/set).
  - `Carrera`: POJO de la tabla carrera.
- `vista/`
  - `Principal`: JFrame con el menú Validar / Visualizar / Acerca de y cambio de paneles.
  - `PanelInicio`: bienvenida.
  - `PanelEntrar`: login (usuario y contraseña).
  - `PanelDetalle`: carreras una a una sobre el ResultSet, DatePicker, Guardar, Nueva y Borrar.
  - `PanelResumen`: datos del corredor con foto y km totales, JTable de carreras, Calcular, filtro y CSV.
  - `DialogAcercaDe`: JDialog modal con autor, fecha y versión.
  - `Mensajes`: JOptionPane de advertencia, error e información.
- `controlador/`
  - `ConexionBD`: única clase estática; abre/cierra la conexión y da los Statement del detalle y del resumen. Lee `db.properties`.
  - `CarreraDetalleDAO`: ResultSet desplazable, sensible y actualizable; navegación, guardar, alta y baja. Implementa `AutoCloseable`.
  - `CarreraDAO`: Statement simple; devuelve `Collection<Carrera>` para el resumen.
  - `CorredorDAO`: PreparedStatement; valida el login, lee y actualiza corredores y recalcula los km totales.
  - `DAOException`: excepción propia de la capa de datos.
  - `Hash`: contraseñas con salt + SHA-256.
  - `ExportadorCSV`: exporta el resumen a CSV.

## Capturas
| Inicio | Login | Acerca de |
|---|---|---|
| ![Inicio](docs/inicio.png) | ![Login](docs/login.png) | ![Acerca de](docs/acercade.png) |

**Resumen** (datos del corredor con foto, campo calculado y JTable de carreras)

![Resumen](docs/resumen.png)

**Detalle** (navegación sobre el ResultSet y fecha con DatePicker)

![Detalle](docs/detalle.png)

## Decisiones de diseño
- **Imagen en disco:** la BD guarda solo el nombre del fichero (`corFoto`) y las fotos están en `fotos/`.
  Así la BD es más ligera, el script SQL se lee fácilmente y las fotos se ven en el repositorio.
  Si el fichero no existe se muestra `default.jpg`.
- **Contraseñas con hash:** se guarda `salt:SHA-256(salt + contraseña)` con un salt aleatorio por usuario,
  y la comparación se hace en tiempo constante. El login se consulta con `PreparedStatement`.
- **Conexión con el administrador:** la aplicación se conecta sola con el usuario `admin` de `db.properties`;
  el usuario solo escribe su usuario y contraseña de corredor.
- **ResultSet sensible:** se pide `TYPE_SCROLL_SENSITIVE` + `CONCUR_UPDATABLE`. PostgreSQL no admite cursores
  sensibles y el driver lo convierte en `TYPE_SCROLL_INSENSITIVE` (deja un aviso). Por eso, al mostrar cada
  carrera se hace `refreshRow()` para leer siempre los datos actuales de la fila.
- **Campo calculado:** `corKmTotales` se recalcula con el botón *Calcular* del Resumen (suma de
  `carDistancia`), que muestra el resultado en un `JOptionPane.INFORMATION_MESSAGE` y lo guarda en la BD.
- **Cierre de recursos:** todos los `Statement`/`ResultSet` se cierran con try-with-resources; el DAO del
  Detalle se cierra al cambiar de panel, al cerrar sesión y al salir.

## Estado
- [x] Paso 1 – BD (script SQL, E/R) y Docker
- [x] Paso 2 – Modelo (POJO Corredor y Carrera)
- [x] Paso 3 – Controlador: ConexionBD, DAOs y DAOException
- [x] Paso 4 – Vista: menú, login, detalle, resumen y Acerca de
- [x] Paso 5 – Pruebas contra PostgreSQL: login, navegación, guardar, alta, baja, calcular y resumen

Voluntarias realizadas:
- [x] Contraseñas con hash
- [x] Alta y baja de la tabla B (CRUD completo de carreras)
- [x] Filtro/búsqueda en el resumen
- [x] Exportar el resumen a CSV
- [x] Lectura de los parámetros de conexión de un `.properties`
