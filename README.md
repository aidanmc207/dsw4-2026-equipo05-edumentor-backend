# EduMentor Hub - Backend

API REST del proyecto EduMentor Hub, curso IF0009 Desarrollo de Software IV (UCR, II ciclo 2026), equipo 05.
Los tutores publican su disponibilidad, los estudiantes reservan sesiones de tutoría y al final las califican.

El frontend está en [dsw4-2026-equipo05-edumentor-frontend](https://github.com/aidanmc207/dsw4-2026-equipo05-edumentor-frontend).

## Requisitos

- JDK 21
- No hace falta instalar Maven: el repo trae el wrapper (`mvnw`), que lo descarga la primera vez.

## Cómo correrlo

Desde la carpeta del repo:

```bash
# Linux, macOS o Git Bash
./mvnw spring-boot:run

# PowerShell
.\mvnw.cmd spring-boot:run
```

La API queda en `http://localhost:8080`. El backend solo acepta conexiones desde la misma computadora (`server.address=127.0.0.1`), así que no se puede abrir desde otra máquina de la red.

### Junto con el frontend

1. Levantar este backend con `./mvnw spring-boot:run` y esperar a que diga `Started EdumentorBackendApplication`.
2. En otra terminal, en el repo del frontend: `npm install` (solo la primera vez) y `npm start`.
3. Abrir `http://localhost:4200`.

El frontend se tiene que levantar con `npm start` y no con `ng serve` directo: `npm start` carga el `proxy.conf.json` que manda las llamadas de `/api` al puerto 8080. Con `ng serve` solo, todas las llamadas a la API fallan.

Para correr las pruebas:

```bash
./mvnw test
```

## Usuarios de prueba

Se crean solos la primera vez que arranca el backend, si la tabla de usuarios está vacía. Todos tienen la misma contraseña: `Edumentor2026`.

| Correo | Nombre | Rol |
|---|---|---|
| coordinador@ucr.ac.cr | Laura Quesada | COORDINADOR |
| tutor@ucr.ac.cr | Mario Solano | TUTOR |
| tutora@ucr.ac.cr | Daniela Rojas | TUTOR |
| estudiante@ucr.ac.cr | Sofía Araya | ESTUDIANTE |

También se cargan 8 materias de ejemplo (IF1300, IF2000, IF3000, IF4100, IF0009, MA0320, MA1001 y FS0210).

Desde la API solo se pueden registrar estudiantes y tutores. El coordinador es el de la tabla.

Qué puede hacer cada rol:

- **Coordinador:** administra materias y usuarios, consulta todas las sesiones del sistema y puede ver los recursos y la evaluación de cualquier sesión.
- **Tutor:** registra sus bloques de disponibilidad, confirma o rechaza solicitudes, inicia la sesión a la hora pactada y la completa.
- **Estudiante:** reserva sesiones dentro de la disponibilidad del tutor, cancela con al menos 2 horas de anticipación y califica la sesión al final.

## Probar la API sin el frontend

1. Iniciar sesión:

   ```bash
   curl -X POST http://localhost:8080/api/auth/login \
     -H "Content-Type: application/json" \
     -d '{"email":"tutor@ucr.ac.cr","password":"Edumentor2026"}'
   ```

   La respuesta trae `token`, `rol` y `nombre`.

2. Mandar el token en las demás peticiones:

   ```bash
   curl http://localhost:8080/api/materias -H "Authorization: Bearer <token>"
   ```

Sin token la API responde 401, y si el rol no tiene permiso para esa ruta responde 403. Todos los errores vienen en formato ProblemDetails (RFC 7807), con `title`, `status`, `detail` e `instance`. El token dura 8 horas.

## Base de datos

Se usa H2 en modo archivo, así que los datos se mantienen entre reinicios. El archivo queda en `data/` (no se sube al repo).

- Consola: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:file:./data/edumentor`
- Usuario: `sa`, sin contraseña

Para empezar con la base limpia, se detiene el backend y se borra la carpeta `data/`. Al arrancar otra vez se vuelven a crear los usuarios y las materias de prueba.

## Clave del JWT

La clave para firmar los tokens se lee de la variable de entorno `JWT_SECRETO` (en base64). Si no está definida se usa una clave de desarrollo que viene en `application.properties`, así que para correrlo localmente no hay que configurar nada.

## Documentación

En la carpeta `docs/`:

- `openapi.yaml`: todos los endpoints con sus respuestas y errores.
- `ERD.md`: modelo entidad-relación.
- `UML-Proyecto-DS4-EQ5-2026_Actualizado.png`: diagrama de clases actualizado con recursos, evaluaciones y sesiones.
- `UML-Proyecto-DS4-EQ5-2026.png`: primera versión del diagrama de clases (semana 1).

## Estructura

Paquete base `cr.ac.ucr.edumentor`:

| Paquete | Contenido |
|---|---|
| `controller` | Controladores REST |
| `service` | Reglas de negocio: traslapes, cancelación con 2 horas, promedio del tutor |
| `repository` | Repositorios de Spring Data JPA |
| `entity` | Entidades JPA y enums |
| `dto` | Records de entrada y salida |
| `security` | Filtro y servicio del JWT |
| `config` | Seguridad y datos iniciales |
| `exception` | Manejo global de errores con ProblemDetails |

## Equipo

| Integrante | Módulo |
|---|---|
| Aidan | Usuarios, login y registro, seguridad con JWT |
| Andreé | Materias y disponibilidad de tutores |
| Javier | Sesiones: reserva, traslapes, estados y cancelación |
| Akil | Evaluaciones y recursos, manejo de errores, i18n |
