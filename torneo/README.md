# Gestión de torneos de pádel

Aplicación web sencilla para gestionar torneos, sus partidos y las parejas que participan. La fase II añade repositorios Spring Data JPA, páginas Thymeleaf con Bootstrap, búsqueda, estadísticas y registro de operaciones en el log.

## Diagrama ER simplificado

```text
TORNEO 1 ───── 0..N PARTIDO
                    │
                    ├──── pareja1 ─── PAREJA
                    ├──── pareja2 ─── PAREJA
                    ├──── ganadora ── PAREJA
                    ├──── pista ───── PISTA
                    └──── árbitro ─── ARBITRO

TORNEO 1 ───── 0..N TORNEO_PATROCINADOR N..1 PATROCINADOR
TORNEO N..M SEDE
SEDE 1 ───── 0..N PISTA
PAREJA N..M JUGADOR
PAREJA 1 ───── 0..1 ENTRENADOR
```

El torneo es la entidad principal de esta fase y Partido es la entidad secundaria. Un partido puede quedar temporalmente sin torneo para permitir asociarlo o desasociarlo desde la aplicación.

## Requisitos

- JDK 17 o superior
- Maven Wrapper incluido en el proyecto

## Instalación y ejecución

Desde la carpeta `torneo`:

```powershell
.\mvnw.cmd spring-boot:run
```

Abre <http://localhost:8080>. La aplicación usa una base de datos H2 local en `data/torneo` y guarda las operaciones en `logs/torneo.log`. La consola de H2 está disponible en <http://localhost:8080/h2-console> con JDBC URL `jdbc:h2:file:./data/torneo`, usuario `sa` y contraseña vacía.

## Funcionalidades

- CRUD de torneos con listado paginado y detalle.
- CRUD de partidos, listado paginado y asociación/desasociación con torneos.
- CRUD básico de parejas para crear partidos desde la aplicación.
- Búsqueda avanzada de torneos y partidos.
- Estadísticas de torneos por categoría y torneo con mayor premio.
- Confirmación Bootstrap antes de borrar.
