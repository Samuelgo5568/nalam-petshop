# Nalam Pet Shop — Sistema de Gestión

Proyecto integrador: aplicación de escritorio en **Java 21 + Swing + MVC** conectada a **MySQL/MariaDB**.

## Decisiones del proyecto

| Tema | Decisión |
|---|---|
| Modelo de datos | 7 tablas: `rol`, `usuario`, `cliente`, `mascota`, `tipo_servicio`, `servicio_realizado`, `comprobante` |
| Rol Cliente | Se agregó `usuario.id_cliente` (opcional y único) para vincular la cuenta con su ficha de cliente |
| Datos del cliente | Se agregaron `identificacion` (única) y `apellidos` |
| Contraseñas | SHA-256 en hexadecimal, compatible con `SHA2(..., 256)` de MySQL |
| Comprobantes | Se muestran en pantalla y se exportan a PDF |
| Construcción | Paso a paso, empezando por la base de datos |

## Estado de los pasos

- [x] **Paso 1:** script de base de datos con estructura y datos de prueba.
- [x] **Paso 2:** proyecto Maven, conexión JDBC y modelos.
- [x] **Paso 3:** login, sesión y menú por roles.
- [x] **Paso 4:** CRUD de clientes.
- [x] **Paso 5:** CRUD de mascotas.
- [x] **Paso 6:** CRUD de tipos de servicio.
- [x] **Paso 7:** registro de servicios e historial.
- [x] **Paso 8:** comprobantes en pantalla y PDF.
- [x] **Paso 9:** consultas, historial y reportes.
- [x] **Paso 10:** gestión de usuarios y portal del cliente.
- [x] **Paso 11:** empaquetado, pruebas finales y documentación.

## Base de datos

Archivo: `database/nalam_petshop.sql`

- Base: `nalam_petshop`
- Host: `localhost`
- Puerto: `3306`
- Usuario XAMPP por defecto: `root`
- Contraseña XAMPP por defecto: vacía

> El script **elimina y vuelve a crear** la base `nalam_petshop`. No lo ejecutes si ya tienes información que quieras conservar.

### Cómo ejecutarlo

1. Abre el **Panel de Control de XAMPP** y pulsa **Start** en MySQL.
2. Elige una de estas opciones.

**Opción A — phpMyAdmin (recomendada para principiantes)**

1. En XAMPP pulsa **Start** también en Apache.
2. Abre `http://localhost/phpmyadmin`.
3. Pestaña **Importar** → **Seleccionar archivo**.
4. Elige `database\nalam_petshop.sql`.
5. Pulsa **Importar** (Continúa). El script crea la base y las tablas.

**Opción B — PowerShell**

```powershell
$mysql = 'C:\xampp\mysql\bin\mysql.exe'
$file  = 'C:\Users\Lenovo\Documents\NalamPetshop\database\nalam_petshop.sql'
Start-Process -FilePath $mysql -ArgumentList @('-u','root','--default-character-set=utf8mb4') -RedirectStandardInput $file -NoNewWindow -Wait
```

Si el usuario `root` tiene contraseña, cambia los argumentos por:

```powershell
-ArgumentList @('-u','root','-p','--default-character-set=utf8mb4')
```

**Opción C — Símbolo del sistema (cmd)**

```cmd
"C:\xampp\mysql\bin\mysql.exe" -u root --default-character-set=utf8mb4 < "C:\Users\Lenovo\Documents\NalamPetshop\database\nalam_petshop.sql"
```

> En PowerShell la redirección `<` no funciona; por eso se usa `Start-Process`.

## Proyecto Java

El proyecto usa **Java 21**, **Maven**, el driver **MySQL Connector/J 8.4.0** y **OpenPDF 1.3.30** para los comprobantes.

### Configuración de la conexión

Archivo: `src/main/resources/db.properties`

```properties
db.driver=com.mysql.cj.jdbc.Driver
db.url=jdbc:mysql://localhost:3306/nalam_petshop?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Bogota&characterEncoding=UTF-8
db.usuario=root
db.clave=
```

Si tu usuario `root` tiene contraseña, escríbela en `db.clave`.

### Compilar y ejecutar la aplicación

Con MySQL iniciado en XAMPP, desde la carpeta del proyecto:

```powershell
cd C:\Users\Lenovo\Documents\NalamPetshop
mvn compile
mvn exec:java
```

Se abre la **pantalla de inicio de sesión**. Usa cualquiera de los usuarios de prueba de la tabla siguiente.

### Pruebas de consola

Probar solo la conexión:

```powershell
mvn exec:java "-Dexec.mainClass=com.nalam.petshop.PruebaConexion"
```

Probar la autenticación de los seis usuarios:

```powershell
mvn exec:java "-Dexec.mainClass=com.nalam.petshop.PruebaLogin"
```

Resultado esperado de `PruebaLogin`:

```text
OK  admin@nalam.com          -> Administrador Nalam (rol: Administrador)
OK  recepcion@nalam.com      -> Recepcion Nalam (rol: Recepcionista)
OK  estilista@nalam.com      -> Carlos Estilista (rol: Estilista)
OK  servicios@nalam.com      -> Encargado de Servicios (rol: Encargado de Servicios)
OK  laura@nalam.com          -> Laura Gomez (rol: Cajero)
OK  cliente@nalam.com        -> Daniela Perez (rol: Cliente)
DENEGADO  admin@nalam.com    -> credenciales incorrectas
```

> En la consola de Windows algunos acentos pueden verse como `?`; en la interfaz Swing se muestran correctamente.

## Interfaz gráfica

La interfaz sigue el diseño de las capturas del documento:

- Tema verde petróleo.
- Barra lateral con el usuario y su rol.
- Tarjetas blancas con bordes suaves.
- Botones redondeados.
- Tablas con encabezado verde y texto blanco.
- Pantallas rediseñadas de login, menú principal, clientes, registro de servicios y comprobante.

## Capturas del sistema

Las capturas reales de la aplicación están en:

```text
capturas/
```

Se generan con la clase `com.nalam.petshop.CapturadorPantallas` y se guardan
en formato PNG a escala 2×.

## Empaquetado y ejecución

### Opción 1: JAR ejecutable

Con MySQL iniciado en XAMPP:

```powershell
cd C:\Users\Lenovo\Documents\NalamPetshop
mvn clean package
java -jar target\nalam-petshop.jar
```

El comando `mvn clean package` genera:

- `target\nalam-petshop.jar`: JAR ejecutable con todas las dependencias.
- `target\nalam-petshop-1.0.0.jar`: JAR original de Maven.

### Opción 2: script de Windows

Haz doble clic en:

```text
ejecutar.bat
```

Si el JAR no existe, el script ejecuta `mvn clean package` y luego abre la aplicación.

### Requisitos

- Java 21.
- Maven 3.9 o superior.
- MySQL/MariaDB de XAMPP iniciado.
- Base `nalam_petshop` importada.

## Módulo de clientes

Disponible para los roles **Administrador** y **Recepcionista** desde el menú lateral.

Permite:

- Listar todos los clientes.
- Buscar por identificación, nombre, apellidos, teléfono o correo.
- Registrar un cliente con identificación, nombres, apellidos, teléfono, dirección y correo.
- Actualizar los datos del cliente seleccionado en la tabla.
- Eliminar un cliente, siempre que no tenga mascotas asociadas.
- Validar identificación y correo únicos, campos obligatorios y formato del correo.

### Pruebas del módulo

Probar el CRUD directamente contra la base:

```powershell
mvn exec:java "-Dexec.mainClass=com.nalam.petshop.PruebaCliente"
```

Resultado esperado:

```text
Existe antes: false
Insertado id=5
Existe despues: true
Busqueda: 1 resultado(s)
Telefono actualizado: 3001112233
Eliminado. Existe ahora: false
Restriccion OK: no se puede eliminar un cliente con mascotas.
CRUD de clientes: OK
```

Probar la construcción de la vista Swing:

```powershell
mvn exec:java "-Dexec.mainClass=com.nalam.petshop.PruebaVistaCliente"
```

## Módulo de mascotas

Disponible para los roles **Administrador**, **Recepcionista** y **Estilista**.

Permite:

- Listar todas las mascotas con el nombre de su dueño.
- Filtrar las mascotas de un cliente específico.
- Buscar por nombre, especie, raza o datos del dueño.
- Registrar una mascota con cliente, nombre, especie, raza y edad.
- Actualizar los datos de la mascota seleccionada.
- Eliminar una mascota, siempre que no tenga servicios registrados.
- Abrir el módulo filtrado desde **Clientes** con el botón **Ver mascotas**.

### Pruebas del módulo

```powershell
mvn exec:java "-Dexec.mainClass=com.nalam.petshop.PruebaMascota"
mvn exec:java "-Dexec.mainClass=com.nalam.petshop.PruebaVistaMascota"
```

Resultado esperado de `PruebaMascota`:

```text
Insertada id=6
Busqueda: 1 resultado(s)
Dueño cargado: Daniela Pérez Montaño
Mascotas del cliente 1: 3
Edad actualizada: 3
Eliminada. Busqueda ahora: 0
Restriccion OK: no se puede eliminar una mascota con servicios.
CRUD de mascotas: OK
```

## Módulo de tipos de servicio

Disponible en el menú para **Administrador**, **Recepcionista**, **Encargado de Servicios** y **Cajero**.

- **Administrador** y **Encargado de Servicios**: pueden crear, actualizar y eliminar.
- **Recepcionista** y **Cajero**: solo consultan el catálogo.

Permite:

- Listar y buscar servicios por nombre o descripción.
- Registrar nombre, descripción y precio base.
- Actualizar nombre, descripción y precio.
- Eliminar un tipo de servicio, siempre que no tenga atenciones registradas.
- Validar nombre único, campos obligatorios y precio mayor o igual a cero.
- Mostrar el precio con formato de moneda colombiana.

### Pruebas del módulo

```powershell
mvn exec:java "-Dexec.mainClass=com.nalam.petshop.PruebaTipoServicio"
mvn exec:java "-Dexec.mainClass=com.nalam.petshop.PruebaVistaTipoServicio"
```

Resultado esperado de `PruebaTipoServicio`:

```text
Insertado id=6
Existe nombre: true
Busqueda: 1 resultado(s)
Precio cargado: 12345.50
Precio actualizado: 15000.00
Eliminado. Busqueda ahora: 0
Restriccion OK: no se puede eliminar un servicio con atenciones.
CRUD de tipos de servicio: OK
```

## Módulo de servicios realizados

Permite registrar atenciones y consultar el historial de cada mascota.

| Rol | Permisos |
|---|---|
| Administrador | Registrar, actualizar observaciones y eliminar |
| Recepcionista | Registrar y actualizar observaciones |
| Estilista | Registrar y actualizar observaciones |
| Cajero | Solo consultar |
| Encargado de Servicios | Solo consultar |

Funcionalidades:

- Seleccionar cliente y cargar automáticamente sus mascotas.
- Seleccionar mascota y consultar su historial.
- Seleccionar tipo de servicio y cargar automáticamente el precio base.
- Registrar la fecha y hora actual y el usuario de la sesión.
- Agregar observaciones.
- Seleccionar una atención para actualizar solo sus observaciones.
- Eliminar una atención, siempre que no tenga comprobante.
- Bloquear la edición para los roles de consulta.

### Pruebas del módulo

```powershell
mvn exec:java "-Dexec.mainClass=com.nalam.petshop.PruebaServicioRealizado"
mvn exec:java "-Dexec.mainClass=com.nalam.petshop.PruebaVistaServicioRealizado"
```

Resultado esperado de `PruebaServicioRealizado`:

```text
Insertado id=6
Mascota: Bruno
Dueño: Daniela Pérez Montaño
Servicio: Baño básico - $25000.00
Atendido por: Carlos Estilista
Atenciones de la mascota: 2
Observacion actualizada: Observacion actualizada
Eliminado. Atenciones ahora: 1
Restriccion OK: no se puede eliminar una atencion con comprobante.
Registro e historial de servicios: OK
```

## Módulo de comprobantes

| Rol | Permisos |
|---|---|
| Administrador | Generar, actualizar total y eliminar comprobantes |
| Recepcionista | Generar comprobantes |
| Cajero | Generar, actualizar total y eliminar comprobantes |

Funcionalidades:

- Listar las atenciones que aún no tienen comprobante.
- Seleccionar una atención y cargar automáticamente cliente, mascota, servicio, descripción, fecha y precio base.
- Ajustar el total para aplicar un descuento.
- Generar el comprobante y verlo en pantalla.
- Consultar y buscar comprobantes emitidos.
- Actualizar el total de un comprobante existente.
- Eliminar un comprobante, lo que libera la atención para volver a generarlo.
- Exportar el comprobante a **PDF** con OpenPDF.

### Pruebas del módulo

```powershell
mvn exec:java "-Dexec.mainClass=com.nalam.petshop.PruebaComprobante"
mvn exec:java "-Dexec.mainClass=com.nalam.petshop.PruebaVistaComprobante"
```

Resultado esperado de `PruebaComprobante`:

```text
Servicio temporal id=8
Pendiente antes: true
Comprobante id=6
Pendiente despues: false
Cliente: Daniela Pérez Montaño
Mascota: Bruno
Servicio: Baño básico
Total: 20000.00
Total actualizado: 18000.00
PDF generado: 1341 bytes
Pendiente tras eliminar comprobante: true
Comprobante y atencion de prueba eliminados.
Generacion de comprobantes: OK
```

El PDF de prueba se guarda en la carpeta temporal del sistema con el nombre `nalam_comprobante_prueba.pdf`.

## Módulo de consultas e historial

Disponible para Administrador, Recepcionista, Estilista, Encargado de Servicios y Cajero.

Permite:

- Consultar todo el historial o filtrar por cliente.
- Filtrar por una mascota específica.
- Ver cada atención con fecha, cliente, mascota, servicio, precio, comprobante, total pagado y usuario.
- Ver tarjetas con total de atenciones, comprobantes y valor facturado.
- Ver el resumen de atenciones y facturación por tipo de servicio.
- Exportar el reporte completo a PDF.

### Pruebas del módulo

```powershell
mvn exec:java "-Dexec.mainClass=com.nalam.petshop.PruebaConsulta"
mvn exec:java "-Dexec.mainClass=com.nalam.petshop.PruebaVistaConsulta"
```

Resultado de ejemplo:

```text
Historial total: 6
Historial cliente 1: 3
Historial mascota 1: 1
Tipos en resumen: 5
Atenciones: 6
Comprobantes: 6
Facturado: 177000.00
Facturado cliente 1: 100000.00
Reporte PDF: 2340 bytes
Consultas e historial: OK
```

> Los conteos dependen de los datos que existan en la base. El resultado anterior incluye una atención creada durante las pruebas manuales.

## Módulo de gestión de usuarios

Disponible **solo para el Administrador**.

Permite:

- Listar y buscar usuarios por nombre, correo, rol o cliente.
- Crear usuarios con nombre, correo y contraseña.
- Asignar cualquiera de los seis roles.
- Vincular una cuenta con rol **Cliente** a una ficha de cliente.
- Actualizar datos, rol y vínculo.
- Cambiar la contraseña: si el campo se deja vacío al editar, se conserva.
- Eliminar usuarios, siempre que no tengan servicios registrados.
- Impedir que el administrador elimine su propio usuario.
- Validar correo único, cliente vinculado único y contraseña mínima de 6 caracteres.

### Pruebas del módulo

```powershell
mvn exec:java "-Dexec.mainClass=com.nalam.petshop.PruebaUsuario"
mvn exec:java "-Dexec.mainClass=com.nalam.petshop.PruebaVistaUsuario"
```

Resultado esperado de `PruebaUsuario`:

```text
Usuario insertado id=7
Login inicial: true
Cliente vinculado: 2
Login con nueva clave: true
Rol actualizado: Cajero
Cliente tras cambio de rol: null
Usuario eliminado. Login ahora: false
Restriccion OK: no se puede eliminar un usuario con servicios.
Gestion de usuarios: OK
```

## Portal del cliente

Disponible cuando inicia sesión un usuario con rol **Cliente**.

Incluye cuatro pestañas:

1. **Mis datos**: identificación, nombres, apellidos, teléfono, dirección y correo.
2. **Mis mascotas**: nombre, especie, raza y edad.
3. **Mi historial**: fecha, mascota, servicio, precio, comprobante, total pagado y usuario que atendió.
4. **Mis comprobantes**: comprobantes emitidos a su nombre y exportación a PDF.

El acceso es de solo lectura y se filtra automáticamente por el `id_cliente` vinculado a la cuenta.

### Pruebas del portal

```powershell
mvn exec:java "-Dexec.mainClass=com.nalam.petshop.PruebaPortalCliente"
mvn exec:java "-Dexec.mainClass=com.nalam.petshop.PruebaVistaPortalCliente"
```

Resultado esperado de `PruebaPortalCliente`:

```text
Cliente autenticado: Daniela Pérez
id_cliente: 1
Datos del cliente: Daniela Pérez Montaño
Mascotas: 2
Atenciones: 3
Comprobantes: 3
Portal del cliente: OK
```

## Usuarios de prueba

| Rol | Correo | Contraseña |
|---|---|---|
| Administrador | `admin@nalam.com` | `Admin123` |
| Recepcionista | `recepcion@nalam.com` | `Recepcion123` |
| Estilista | `estilista@nalam.com` | `Estilista123` |
| Encargado de Servicios | `servicios@nalam.com` | `Servicios123` |
| Cajero | `laura@nalam.com` | `Caja2026` |
| Cliente (Daniela Pérez) | `cliente@nalam.com` | `Cliente123` |

## Estructura del repositorio

```text
NalamPetshop/
├── .gitignore
├── capturas/
│   ├── 01-login.png
│   ├── 02-menu-principal.png
│   ├── 03-clientes.png
│   ├── 04-mascotas.png
│   ├── 05-tipos-servicio.png
│   ├── 06-servicios.png
│   ├── 07-comprobantes.png
│   ├── 08-comprobante-detalle.png
│   ├── 09-consultas.png
│   ├── 10-usuarios.png
│   ├── 11-portal-cliente-datos.png
│   ├── 12-portal-cliente-mascotas.png
│   ├── 13-portal-cliente-historial.png
│   ├── 14-portal-cliente-comprobantes.png
│   └── README.md
├── database/
│   └── nalam_petshop.sql
├── ejecutar.bat
├── src/
│   └── main/
│       ├── java/com/nalam/petshop/
│       │   ├── Main.java
│       │   ├── PruebaConexion.java
│       │   ├── PruebaLogin.java
│       │   ├── PruebaCliente.java
│       │   ├── PruebaVistaCliente.java
│       │   ├── PruebaMascota.java
│       │   ├── PruebaVistaMascota.java
│       │   ├── PruebaTipoServicio.java
│       │   ├── PruebaVistaTipoServicio.java
│       │   ├── PruebaServicioRealizado.java
│       │   ├── PruebaVistaServicioRealizado.java
│       │   ├── PruebaComprobante.java
│       │   ├── PruebaVistaComprobante.java
│       │   ├── PruebaConsulta.java
│       │   ├── PruebaVistaConsulta.java
│       │   ├── PruebaUsuario.java
│       │   ├── PruebaVistaUsuario.java
│       │   ├── PruebaPortalCliente.java
│       │   ├── PruebaVistaPortalCliente.java
│       │   ├── PruebaVistaLoginMenu.java
│       │   ├── CapturadorPantallas.java
│       │   ├── controlador/
│       │   │   ├── LoginController.java
│       │   │   ├── MenuController.java
│       │   │   ├── ClienteController.java
│       │   │   ├── MascotaController.java
│       │   │   ├── TipoServicioController.java
│       │   │   ├── ServicioRealizadoController.java
│       │   │   ├── ComprobanteController.java
│       │   │   ├── ConsultaController.java
│       │   │   ├── UsuarioController.java
│       │   │   └── PortalClienteController.java
│       │   ├── dao/
│       │   │   ├── ConexionBD.java
│       │   │   ├── UsuarioDAO.java
│       │   │   ├── ClienteDAO.java
│       │   │   ├── MascotaDAO.java
│       │   │   ├── TipoServicioDAO.java
│       │   │   ├── ServicioRealizadoDAO.java
│       │   │   ├── ComprobanteDAO.java
│       │   │   └── ConsultaDAO.java
│       │   ├── modelo/
│       │   │   ├── Rol.java
│       │   │   ├── Usuario.java
│       │   │   ├── Cliente.java
│       │   │   ├── Mascota.java
│       │   │   ├── TipoServicio.java
│       │   │   ├── ServicioRealizado.java
│       │   │   ├── Comprobante.java
│       │   │   ├── RegistroHistorial.java
│       │   │   ├── ResumenServicio.java
│       │   │   └── TotalesConsulta.java
│       │   ├── util/
│       │   │   ├── PasswordUtil.java
│       │   │   ├── Sesion.java
│       │   │   ├── ComprobantePDF.java
│       │   │   └── ConsultaPDF.java
│       │   └── vista/
│       │       ├── BotonRedondeado.java
│       │       ├── CampoTextoPlaceholder.java
│       │       ├── PanelRedondeado.java
│       │       ├── UiTheme.java
│       │       ├── LoginView.java
│       │       ├── MenuView.java
│       │       ├── ClienteView.java
│       │       ├── MascotaView.java
│       │       ├── TipoServicioView.java
│       │       ├── ServicioRealizadoView.java
│       │       ├── ComprobanteView.java
│       │       ├── ConsultaView.java
│       │       ├── UsuarioView.java
│       │       └── PortalClienteView.java
│       └── resources/
│           └── db.properties
├── pom.xml
└── README.md
```

## Pruebas finales

Se ejecutaron las 19 pruebas del proyecto:

```text
PruebaConexion
PruebaLogin
PruebaCliente
PruebaMascota
PruebaTipoServicio
PruebaServicioRealizado
PruebaComprobante
PruebaConsulta
PruebaUsuario
PruebaPortalCliente
PruebaVistaCliente
PruebaVistaMascota
PruebaVistaTipoServicio
PruebaVistaServicioRealizado
PruebaVistaComprobante
PruebaVistaConsulta
PruebaVistaUsuario
PruebaVistaPortalCliente
PruebaVistaLoginMenu
```

Resultado:

```text
TODAS LAS PRUEBAS PASARON
```

También se validó que el JAR ejecutable inicia correctamente.

## Roles y accesos

| Rol | Acceso principal |
|---|---|
| Administrador | Todos los módulos, usuarios y reportes |
| Recepcionista | Clientes, mascotas, servicios y comprobantes |
| Estilista | Mascotas, servicios e historial |
| Encargado de Servicios | Catálogo, servicios e historial |
| Cajero | Servicios, comprobantes e historial |
| Cliente | Su información, mascotas, historial y comprobantes |

## Git y pull request

- Repositorio: `https://github.com/Samuelgo5568/nalam-petshop`
- Rama de trabajo: `feature/nalam-petshop`
- Historial: un commit por cada paso del proyecto.
- Pull request de la interfaz: https://github.com/Samuelgo5568/nalam-petshop/pull/2

Para clonar y ejecutar:

```powershell
git clone https://github.com/Samuelgo5568/nalam-petshop.git
cd nalam-petshop
mvn clean package
java -jar target\nalam-petshop.jar
```
