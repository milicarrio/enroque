# Enroque

**Intercambio de comisiones entre estudiantes.**

Cuando se acaban los cupos, los estudiantes que quieren cambiar de comisión completan un formulario y alguien cruza las respuestas a mano. Es lento, y casi nadie detecta los cambios en cadena: si A quiere la comisión de B, B la de C y C la de A, los tres pueden cambiarse aunque no haya ningún intercambio directo.

Enroque recibe los pedidos, busca permutas directas y cadenas de hasta 3 personas, y un responsable del centro de estudiantes aprueba o rechaza cada intercambio.

El nombre viene del ajedrez: en el enroque, dos piezas se mueven en una sola jugada.

Las reglas de negocio, el algoritmo y el porqué de cada decisión están en [DECISIONES.md](DECISIONES.md).

## Estado

En desarrollo, por etapas:

- [x] **1. Base del backend:** catálogo, convocatorias y pedidos, con sus reglas.
- [ ] **2. Matcheo:** búsqueda de permutas y cadenas.
- [ ] **3. Seguridad y revisión:** login, prioridades, aprobación de intercambios y exportación.
- [ ] **4. Frontend.**
- [ ] **5. Cierre:** documentación completa y capturas.

Todavía no hay login: los endpoints de administración están abiertos y el estudiante se identifica con un header. Por ahora es solo para uso local.

## Stack

- **Backend:** Java 21, Spring Boot 3, Spring Data JPA, PostgreSQL.
- **Tests:** JUnit 5, Mockito y H2.
- **Frontend (etapa 4):** React con Vite y Tailwind.

## Cómo correrlo

Necesitás Java 21, Maven y Docker.

```bash
docker compose up -d --wait   # levanta PostgreSQL
cd backend
mvn spring-boot:run           # levanta la API en http://localhost:8080
```

La primera vez se cargan materias, comisiones y usuarios de ejemplo. Para probar que funciona, abrí <http://localhost:8080/api/materias>.

## Tests

No necesitan Docker:

```bash
cd backend
mvn test
```

## Uso de IA

Este proyecto lo desarrollo con Claude Code, un asistente de programación con IA, y lo uso también para aprender.

- **Yo** elegí el problema, que viví como estudiante, y tomo las decisiones: las reglas de negocio, las prioridades, el alcance y la arquitectura.
- **La IA** propone alternativas, escribe la mayor parte del código y de los tests, y me explica cada parte.
- **Nada se sube sin mi revisión:** trabajo en cambios chicos, que leo y apruebo uno por uno.
