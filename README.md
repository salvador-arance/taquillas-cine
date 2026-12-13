# taquillas-cine

Simulación con hilos de la venta de entradas en las taquillas de un cine. Ejercicio 3 de la UT2 (Sincronización) de PSP.

## Cómo ejecutarlo

Requiere Java 21 y Maven.

```
mvn compile
java -cp target/classes org.cuatrovientos.dam.psp.taquillas_cine.v1.App
java -cp target/classes org.cuatrovientos.dam.psp.taquillas_cine.v2.App
```

Cada versión tiene su propio paquete (`v1` y `v2`) y su propia clase `App`. Una simulación dura unos 18 segundos reales (ver [Tiempo simulado](#tiempo-simulado)).

## Qué se simula

El cine tiene 200 asientos y las taquillas abren 30 minutos antes de la película. Vender una entrada cuesta entre 20 y 30 segundos y llegan entre 10 y 15 clientes por minuto.

| Versión | Colas |
|---|---|
| V1 | Una única cola infinita compartida por todas las taquillas. |
| V2 | Varias colas de aforo limitado (por defecto 4 colas de 10 personas). El cliente se pone en la cola con hueco que tenga menos gente y, si todas están llenas, se va. Cada taquilla decide a qué cola atiende: la que tenga más gente. |

La venta termina cuando empieza la película o cuando se agotan las entradas, lo que pase antes.

### Resultados

Al terminar se muestra:

- Cuántos clientes han llegado, cuántos han visto la película y cuántos se han quedado sin entrada (y por qué: seguían en la cola, no quedaban asientos o, en la V2, las colas estaban llenas).
- Cuántas entradas ha vendido cada taquilla.
- Cuánto se ha tardado en vender todas las entradas o, si no se han agotado, cuánto se tardaría al ritmo de la simulación.
- Una comprobación de que todos los clientes que llegaron están contados en algún sitio.

La V2 muestra además, cada minuto, cuánta gente hay en cada cola.

### ¿Cuántas taquillas hacen falta?

Con los valores por defecto:

| Taquillas | Resultado típico |
|---|---|
| 2 | Se venden unas 145 entradas y se tardaría unos 42 minutos en venderlas todas. |
| 3 | Se agotan en unos 28 minutos. Muy justo. |
| 4 | Se agotan en unos 21 minutos. |

Hacen falta 3 taquillas como mínimo y 4 para ir con margen.

## Configuración

Todos los parámetros están en la clase `Constantes` de cada versión.

| Constante | Por defecto | Qué es |
|---|---|---|
| `NUM_ASIENTOS` | 200 | Asientos del cine. |
| `NUM_TAQUILLAS` | 2 | Taquillas abiertas. |
| `MINUTOS_APERTURA` | 30 | Minutos que están abiertas las taquillas antes de la película. |
| `TIEMPO_MIN_VENTA_SEGUNDOS` / `TIEMPO_MAX_VENTA_SEGUNDOS` | 20 / 30 | Lo que cuesta vender una entrada. |
| `MIN_CLIENTES_POR_MINUTO` / `MAX_CLIENTES_POR_MINUTO` | 10 / 15 | Tasa de llegada de clientes. |
| `NUM_COLAS` (solo V2) | 4 | Número de colas. |
| `MAX_PERSONAS_POR_COLA` (solo V2) | 10 | Aforo de cada cola. |
| `MILISEGUNDOS_POR_SEGUNDO` | 10 | Milisegundos reales que dura un segundo simulado. |
| `ESPERA_COLA_VACIA_SEGUNDOS` | 1 | Lo que espera una taquilla antes de volver a mirar si la cola está vacía. |

### Tiempo simulado

Todos los tiempos se expresan en segundos simulados. Con `MILISEGUNDOS_POR_SEGUNDO = 10`, los 30 minutos de apertura duran unos 18 segundos reales.

## Diseño

- `App`: el hilo principal hace de encargado. Arranca los hilos, cierra las taquillas cuando llega la hora o se agotan las entradas, espera a que terminen con `join()` y muestra los resultados.
- `GeneradorClientes` (`Runnable`): crea los clientes y los mete en la cola.
- `Taquilla` (`Runnable`): saca clientes de la cola y les vende la entrada. Lleva la cuenta de sus propias ventas.
- `Cine`: los asientos libres, si las taquillas están abiertas y las estadísticas.
- `ColaTaquilla`: una cola de `Cliente` sobre un `ArrayList` (se entra con `add()` y se atiende con `remove(0)`).
- `ZonaColas` (solo V2): agrupa todas las colas y decide en cuál entra un cliente y de cuál saca la taquilla.
- `Reloj`: cuenta los segundos simulados desde el inicio.
- `Cliente`: identificador y momento de llegada.
- `Utilidades`: números aleatorios, esperas en segundos simulados y formato `mm:ss`.
- `Constantes`: todos los parámetros configurables.

## Sincronización

`Cine`, `ColaTaquilla` y `ZonaColas` son objetos compartidos que se pasan por referencia a todos los hilos.

- **No vender más asientos de los que hay.** `Cine.reservarAsiento()` es `synchronized` y comprueba y resta el asiento en un solo paso. La taquilla reserva **antes** de los 20-30 segundos de venta. Comprobar `quedanEntradas()` en el bucle no basta, porque otra taquilla puede llevarse el último asiento entre medias.
- **No atender dos veces al mismo cliente.** Todos los métodos de `ColaTaquilla` en la V1 son `synchronized`. Comprobar si está vacía y sacar al primero ocurre en el mismo método.
- **Elegir cola y entrar o salir de ella a la vez (V2).** El bloqueo está en `ZonaColas`, no en cada cola, porque las decisiones dependen de todas las colas a la vez. Por eso `ColaTaquilla` de la V2 no tiene `synchronized`: solo se usa desde `ZonaColas`.
- **Ver el cierre.** `isTaquillasAbiertas()` y `cerrarTaquillas()` son `synchronized` para que todos los hilos vean el cambio.
- **Contadores.** Los que solo se incrementan (clientes llegados, sin asiento, colas llenas) son `AtomicInteger`.
- **Deadlock.** No puede darse: ningún hilo tiene un cerrojo mientras espera otro. En la V2 todas las colas se protegen con un único cerrojo.
- **Inanición.** Como la taquilla atiende siempre la cola más larga, una cola corta podría esperar más, pero los clientes nuevos entran en la más corta y las colas se igualan.

## Decisiones propias

- **Cola elegida por el cliente.** El enunciado dice que el cliente puede entrar en cualquier cola libre. Se pone en la que tenga menos gente, que es lo que haría una persona real.
- **Cola elegida por la taquilla.** El enunciado deja que la taquilla decida. Atiende la cola con más gente.
- **Taquilla sin clientes.** No se queda bloqueada: si la cola está vacía, espera `ESPERA_COLA_VACIA_SEGUNDOS` y vuelve a mirar. Así siempre puede ver que el cine ha cerrado y terminar.
- **Venta en curso al cerrar.** Una venta que ha empezado antes del cierre se termina. Por eso puede aparecer alguna venta con hora `30:xx`.
- **Entradas agotadas.** Si se agotan antes de la película, se cierran las taquillas y dejan de llegar clientes.
