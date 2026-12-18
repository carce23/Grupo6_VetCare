# VetCare

<img src="src/main/resources/static/images/vetcare-logo.png" alt="Logo de VetCare" width="150">

**Plataforma web de gestión veterinaria**

VetCare es un proyecto académico del Grupo 6 del curso Desarrollo de Aplicaciones Web y Patrones. Su propósito es centralizar la información de una clínica veterinaria y facilitar la administración de usuarios, mascotas, citas e historiales médicos.

La aplicación ofrece portales diferenciados para administradores, veterinarios y clientes, con autenticación mediante Spring Security y almacenamiento de información en MySQL.

## Funcionalidades

| Perfil | Funcionalidades |
| --- | --- |
| Administrador | Panel de control, gestión de usuarios y mascotas, consulta y gestión general de citas e historiales médicos. |
| Veterinario | Consulta de su agenda y sus pacientes, registro de diagnósticos, tratamientos y observaciones, y seguimiento de sus historiales médicos desde su portal. |
| Cliente | Consulta de sus propias mascotas, agendamiento y cancelación de citas pendientes de sus mascotas, y consulta de sus historiales médicos. |

El portal del cliente no permite crear, editar ni eliminar mascotas, ni modificar los historiales médicos.

### Flujo de atención

1. El administrador registra los usuarios y sus mascotas.
2. El cliente agenda una cita para una de sus mascotas con un veterinario activo.
3. El sistema valida la fecha, la hora y la disponibilidad del veterinario y de la mascota.
4. El veterinario registra la atención médica una vez que llega la fecha y hora de la cita.
5. El historial médico se guarda y, si la atención está asociada a una cita, su estado cambia a `ATENDIDA` en la misma transacción.
6. El cliente consulta posteriormente el historial de su mascota.

Las citas se registran inicialmente como `PENDIENTE` y pueden pasar a `CANCELADA` o `ATENDIDA`. Una cita cancelada conserva su registro en la base de datos.

## Tecnologías utilizadas

| Tecnología | Aplicación |
| --- | --- |
| Java 21 | Lenguaje de programación |
| Spring Boot | Configuración y ejecución de la aplicación |
| Spring Web MVC | Controladores y gestión de solicitudes web |
| Spring Data JPA e Hibernate | Persistencia y consultas |
| MySQL | Base de datos relacional |
| Spring Security y BCrypt | Autenticación, autorización y hash de contraseñas |
| Jakarta Validation | Validación de datos |
| Thymeleaf | Vistas HTML dinámicas |
| Bootstrap 5 y CSS | Diseño de la interfaz |
| Maven | Gestión de dependencias y compilación |
| Git y GitHub | Control de versiones y trabajo colaborativo |

## Arquitectura del proyecto

VetCare utiliza el patrón Modelo-Vista-Controlador (MVC), junto con capas de servicios y repositorios para separar las responsabilidades de la aplicación.

```text
database/
└── vetcare_db.sql       # Script de instalación manual

src/main/
├── java/com/veterinaria/
│   ├── config/          # Configuración de seguridad
│   ├── controller/      # Controladores web
│   ├── domain/          # Entidades JPA
│   ├── repository/      # Acceso a datos
│   └── service/         # Reglas de negocio
└── resources/
    ├── static/
    │   ├── css/         # Estilos de la aplicación
    │   ├── images/      # Recursos gráficos
    │   └── js/          # Scripts
    ├── templates/       # Vistas Thymeleaf y fragmentos
    ├── application.properties
    └── messages.properties
```

Los controladores reciben las solicitudes y preparan los datos de las vistas. Los servicios aplican las reglas de negocio y los repositorios realizan las operaciones de persistencia mediante JPA.

### Modelo de datos

| Entidad | Responsabilidad |
| --- | --- |
| `usuario` | Datos de las cuentas, roles y estado de acceso. |
| `mascota` | Información del paciente y su propietario. |
| `cita` | Fecha, hora, motivo, estado, mascota y veterinario asignado. |
| `historial_medico` | Fecha de atención, diagnóstico, tratamiento, observaciones, mascota y veterinario. |

Las citas y los historiales utilizan asociaciones JPA con las mascotas y los veterinarios. La atención de una cita se integra con el registro del historial mediante la lógica transaccional del servicio.

## Instalación y ejecución

### Requisitos

- JDK 21.
- Apache Maven.
- MySQL Server.
- Apache NetBeans u otro IDE compatible con Maven.
- Git, para clonar el repositorio.

### 1. Clonar el repositorio

```bash
git clone https://github.com/carce23/Grupo6_VetCare.git
cd Grupo6_VetCare
```

### 2. Preparar la base de datos

El script [database/vetcare_db.sql](database/vetcare_db.sql) incluye las cuatro tablas utilizadas por la aplicación, sus relaciones y registros ficticios de demostración.

Para una instalación local nueva, abrir MySQL Workbench, cargar el archivo SQL y ejecutarlo en un servidor MySQL. También puede importarse desde la raíz del proyecto mediante:

```bash
mysql -u tu_usuario_mysql -p < database/vetcare_db.sql
```

El script crea la base de datos `vetcare_db` si no existe. Los datos de ejemplo se insertan solamente cuando las cuatro tablas están vacías.

No ejecutar el script sobre una base de datos de trabajo existente. El archivo SQL se incluye como recurso de instalación manual y no se ejecuta automáticamente al iniciar Spring Boot.

### 3. Configurar la conexión

El archivo `src/main/resources/application.properties` contiene la configuración de conexión y el puerto del servidor:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/vetcare_db
spring.jpa.hibernate.ddl-auto=update
server.port=8081
```

Configurar las credenciales de la cuenta local de MySQL. Una opción es utilizar variables de entorno en Git Bash:

```bash
export SPRING_DATASOURCE_USERNAME=tu_usuario_mysql
read -rs -p "Contraseña de MySQL: " SPRING_DATASOURCE_PASSWORD
echo
export SPRING_DATASOURCE_PASSWORD
```

No publicar contraseñas, credenciales ni claves privadas en GitHub.

Hibernate actualiza el esquema de las entidades al iniciar la aplicación. El script SQL proporciona cuentas de ejemplo con contraseñas almacenadas mediante hashes BCrypt para verificar los tres perfiles en una instalación local nueva.

### 4. Ejecutar el proyecto

Desde la carpeta que contiene el archivo `pom.xml`:

```bash
mvn spring-boot:run
```

También se puede abrir el proyecto Maven en NetBeans y ejecutar **Run Project**.

### 5. Acceder a la aplicación

Abrir en el navegador:

[http://localhost:8081](http://localhost:8081)

Ingresar con una cuenta activa. El sistema redirige al portal correspondiente a su rol.

#### Cuentas de demostración

Si se importó el script en una base nueva, se pueden utilizar estas cuentas ficticias para revisar la aplicación:

| Rol | Correo | Contraseña de demostración |
| --- | --- | --- |
| ADMIN | ana.admin@ejemplo.com | `VetCareDemoAdmin2026!` |
| CLIENTE | carlos.cliente@ejemplo.com | `VetCareDemoCliente2026!` |
| VETERINARIO | laura.vet@ejemplo.com | `VetCareDemoVet2026!` |

Estas contraseñas son exclusivamente de demostración local, no son credenciales de MySQL ni cuentas reales. No usar estas cuentas en producción. En caso de utilizar una base de datos preexistente, iniciar sesión con las cuentas registradas en esa base.

## Validaciones y seguridad

- Inicio de sesión y control de acceso a las rutas mediante Spring Security.
- Almacenamiento de hashes de contraseñas mediante BCrypt.
- Identificación del cliente autenticado y comprobación de la pertenencia de sus mascotas y citas.
- Validación de fechas y horarios de citas y detección de conflictos con citas pendientes.
- Restricción del registro de atención a citas pendientes cuya fecha y hora ya hayan llegado.
- Registro del historial y actualización del estado de la cita dentro de una transacción.
- Centralización de mensajes de la aplicación en `messages.properties`.

Los portales presentan funciones diferenciadas por rol. En la configuración actual, determinadas rutas generales de gestión son compartidas por administradores y veterinarios. La aplicación está orientada a un entorno académico de desarrollo.

## Comprobaciones funcionales

Para verificar la aplicación en un entorno local con datos de demostración:

1. Iniciar sesión con los tres roles y comprobar sus portales.
2. Registrar, consultar y actualizar usuarios y mascotas desde el panel administrativo.
3. Agendar una cita como cliente y comprobar que solo se muestran sus mascotas.
4. Intentar agendar una cita en un horario ocupado o pasado.
5. Cancelar una cita pendiente.
6. Registrar la atención de una cita desde el portal veterinario.
7. Comprobar el estado de la cita y consultar el historial como cliente.
8. Verificar la persistencia de los registros en MySQL.

## Integrantes

**Grupo 6 — Desarrollo de Aplicaciones Web y Patrones**

- César Ignacio Arce Umaña
- Kayra Fiorella Lezcano Cascante

---

VetCare · Salud & amor animal
