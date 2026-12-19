# Decisiones de Enroque

Qué reglas sigue el sistema y por qué está hecho así. El proyecto está en desarrollo: este documento describe la primera versión completa, aunque algunas partes todavía no estén programadas.

## El problema

Cuando se acaban los cupos, el centro de estudiantes publica un formulario donde cada estudiante indica en qué comisión está y a cuál quiere pasar. Después alguien tiene que cruzar las respuestas a mano. Es lento, propenso a errores, y casi nadie detecta las cadenas: si A quiere la comisión de B, B la de C y C la de A, no hay ningún intercambio directo, pero los tres pueden cambiarse.

Enroque recibe los pedidos ya validados, encuentra las permutas directas y las cadenas, y le deja a un responsable la decisión final sobre cada intercambio.

## Quiénes la usan

- **Estudiante:** carga su pedido, puede pedir prioridad, ve su estado y ve la demanda de cada comisión en números.
- **Responsable** (centro de estudiantes o bedelía): abre y cierra la convocatoria, revisa las prioridades, corre el matcheo, aprueba o rechaza cada intercambio y exporta los aprobados.

## Reglas de negocio

**Convocatorias**

1. Hay una sola convocatoria abierta a la vez.
2. Una convocatoria pasa por tres estados: ABIERTA, CERRADA y RESUELTA. Solo se resuelve una convocatoria CERRADA.
3. Pasada la fecha de cierre no se crean ni cancelan pedidos, aunque el responsable todavía no la haya cerrado.

**Pedidos**

4. Un estudiante puede pedir cambios en varias materias, pero tiene un solo pedido activo por materia y convocatoria.
5. Las dos opciones son obligatorias y tienen que ser comisiones de la misma materia, distintas de la actual. La segunda puede repetir la primera; en ese caso cuenta una sola vez, como primera opción.
6. Solo se crean o cancelan pedidos con la convocatoria ABIERTA.

**Intercambios**

7. Cada pedido queda en un intercambio como máximo, y todos los pedidos de un intercambio son de la misma materia.
8. Cada estudiante entra a una comisión que pidió y deja libre la suya para otro. Los cupos de cada comisión no cambian.
9. Si el responsable rechaza un intercambio, se cae entero: sus pedidos vuelven a PENDIENTE y pueden entrar en una nueva corrida.
10. Solo se exportan los intercambios APROBADOS.

**Permisos y privacidad**

11. Solo un responsable abre, cierra, resuelve, aprueba, rechaza y exporta.
12. Un estudiante ve la demanda solo en números. Los nombres de las personas con las que se cambia los ve recién cuando el intercambio está APROBADO. El legajo nunca se muestra a otros estudiantes.

**Prioridades**

13. Al cargar el pedido, el estudiante elige un motivo. Todos los que pueden dar prioridad pesan igual:

    | Motivo | Comentario | Comprobante | ¿Puede tener prioridad? |
    | --- | --- | --- | --- |
    | TRABAJO | Opcional | Obligatorio | Sí |
    | DISTANCIA | Opcional | No | Sí, se verifica en el sistema de la facultad |
    | CUIDADO | Opcional | Opcional | Sí |
    | OTRO | Obligatorio | Opcional | Sí, según lo que explique |
    | NINGUNO | No | No | No |

14. Ningún motivo da prioridad en forma automática: un responsable la acepta o la rechaza con la convocatoria CERRADA, antes de resolver.
15. Sin prioridad aceptada, el pedido participa igual, como uno común.
16. El motivo, el comentario y el comprobante los ven solo su dueño y el responsable. El comentario y el comprobante se borran al resolver la convocatoria.

## Cómo funciona el matcheo

1. Se arma un grafo por materia. Cada pedido es un nodo, y hay una flecha de A a B si B está en una comisión que A quiere.
2. Un ciclo en ese grafo es un intercambio posible. Se buscan con búsqueda en profundidad (DFS), hasta un largo de 3.
3. Se eligen primero los ciclos más cortos, después los que tienen más pedidos con prioridad aceptada, después los que usan primeras opciones y, a igualdad, los de quienes pidieron antes.
4. Los pedidos asignados salen del grafo y se repite hasta que no queden ciclos.

**Ejemplo**

| Estudiante | Está en | 1ra opción | 2da opción |
| --- | --- | --- | --- |
| Ana | 1K1 | 1K3 | 1K3 |
| Bruno | 1K3 | 1K2 | 1K2 |
| Caro | 1K2 | 1K1 | 1K1 |
| Diego | 1K1 | 1K4 | 1K3 |

```mermaid
graph LR
    Ana --> Bruno
    Bruno --> Caro
    Caro --> Ana
    Diego --> Bruno
    Caro --> Diego
```

No hay ninguna permuta directa, pero sí dos cadenas posibles: Ana, Bruno y Caro, o Diego, Bruno y Caro. Las dos tienen el mismo largo y, si nadie tiene prioridad, gana la de Ana, porque todos obtienen su primera opción. Diego entraría con la segunda. El resultado es Ana a 1K3, Bruno a 1K2 y Caro a 1K1, y Diego queda sin match.

Si Diego tuviera una prioridad aceptada y Ana no, ganaría la cadena de Diego, porque la prioridad pesa más que la primera opción.

## Decisiones de producto

| Decisión | Alternativa | Por qué |
| --- | --- | --- |
| El matcheo corre al cerrar la convocatoria | Matchear cada vez que entra un pedido | Es más justo, encuentra más cadenas y es como ya funciona el formulario |
| Cadenas de hasta 3 personas | Solo de a 2, o de 4 o más | Las más largas son difíciles de coordinar, y si se rechaza una se cae para todos |
| La prioridad la acepta un responsable antes del matcheo | Darla en forma automática según el motivo | Evita que alguien declare un motivo falso para pasar primero, y que una cadena se caiga después por eso |
| La prioridad pesa más que las primeras opciones | Usarla solo para desempatar | Si fuera el último criterio, cambiaría el resultado en muy pocos casos |
| Se priorizan las cadenas cortas, las prioridades y las primeras opciones | Que se cambie la mayor cantidad de gente | Es más simple de explicar. Maximizar la cantidad queda para una segunda versión |
| Aprueba el responsable | Que confirme cada estudiante | Es quien tiene el permiso para hacer el cambio en autogestión |
| Antes de la aprobación, el estudiante ve cuántas personas quieren pasar a su comisión, sin nombres | Mostrar nombre y legajo de los posibles intercambios | Muestra que hay gente real del otro lado sin prometer un cambio que puede no darse, evita presiones entre estudiantes y cuida los datos personales |
| La app no controla superposiciones horarias | Pedirle a cada estudiante sus otras materias | El responsable ya lo verifica en autogestión, que tiene los datos reales |
| La app propone y exporta un CSV | Registrar el cambio en autogestión | El cambio oficial sigue en el sistema de la facultad, como hoy |

## Decisiones técnicas

| Decisión | Por qué |
| --- | --- |
| Monolito modular, con paquetes por dominio | Alcanza para el tamaño del proyecto y mantiene separadas las responsabilidades |
| El algoritmo de matcheo en una clase aislada | Se puede probar a fondo sin base de datos ni servidor |
| PostgreSQL con Docker Compose, y H2 para los tests | La base se levanta con un comando, y los tests corren sin Docker |
| Tablas creadas por Hibernate a partir de las entidades | Es lo más simple mientras el modelo cambia. Para un uso real convendría usar migraciones |
| Los comprobantes se guardan en PostgreSQL | Son pocos archivos, de hasta 5 MB y por poco tiempo. Así no hay que mantener otro servicio de almacenamiento |
| Un formato único para todos los errores | El frontend los maneja siempre igual: 400 datos inválidos, 403 sin permiso, 404 no existe, 409 regla rota |
| El reloj se inyecta en vez de pedir la hora directamente | Los tests pueden fijar la hora y probar la fecha de cierre |
| Login con Spring Security y JWT | El servidor no guarda sesiones. Hasta que esté programado, el estudiante se identifica con el header `X-Usuario-Id` y la API solo debe usarse en forma local |

## Modelo de datos

```mermaid
erDiagram
    MATERIA ||--o{ COMISION : tiene
    CONVOCATORIA ||--o{ PEDIDO : recibe
    USUARIO ||--o{ PEDIDO : carga
    COMISION ||--o{ PEDIDO : "actual y opciones"
    CONVOCATORIA ||--o{ INTERCAMBIO : genera
    MATERIA ||--o{ INTERCAMBIO : "es de"
    INTERCAMBIO |o--|{ PEDIDO : agrupa
    PEDIDO ||--o| COMPROBANTE : "puede tener"
```

- **Pedido:** PENDIENTE, ASIGNADO, SIN_MATCH o CANCELADO.
- **Prioridad de un pedido:** NO_PIDE, PENDIENTE, ACEPTADA o RECHAZADA.
- **Intercambio:** PROPUESTO, APROBADO o RECHAZADO. Agrupa 2 pedidos si es una permuta directa, o 3 si es una cadena.

## Estructura del backend

| Paquete | Qué contiene |
| --- | --- |
| `usuario` | Estudiantes y responsables |
| `catalogo` | Materias y comisiones |
| `convocatoria` | La ventana en la que se reciben pedidos |
| `pedido` | Los pedidos de cambio y sus reglas |
| `matcheo` | El algoritmo y los intercambios |
| `error` | Las excepciones y el formato único de errores |
| `config` | La configuración general y los datos de ejemplo |
