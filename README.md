# Chess Software

Proyecto de Ingeniería de Software II de la Universidad de Las Palmas de Gran Canaria. Dos jugadores pueden encontrarse mediante un código de sala, jugar al ajedrez desde una aplicación de escritorio y consultar el historial de la partida. El servidor valida las jugadas y guarda la partida para poder consultarla después de un reinicio.

## Inicio rápido en IntelliJ IDEA

- **JDK 27** y **Maven**. El [pom.xml](pom.xml) declara Javalin 7.3.0 para el servidor HTTP, Jackson Databind 2.23.0 para JSON y SLF4J Simple 2.0.20 para los registros del servidor.
- **Swing** y `java.net.http.HttpClient` forman parte del JDK. El cliente necesita un entorno gráfico.
- **Stockfish** es opcional. El modo entre dos personas funciona con el JDK y las dependencias de Maven.

1. Abre la raíz de `chess-software` en IntelliJ IDEA como proyecto Maven y selecciona **JDK 27** como SDK.
2. Desde la ventana **Maven → Lifecycle**, ejecuta `clean` y luego `package`. El comando equivalente desde la raíz es `mvn clean package`.
3. Ejecuta el `main` de [BackendMain](src/main/java/software/ulpgc/chess/backend/infrastructure/BackendMain.java) con la raíz del proyecto como directorio de trabajo.
4. Con el servidor en marcha, ejecuta el `main` de [FrontendMain](src/main/java/software/ulpgc/chess/frontend/infrastructure/FrontendMain.java). Se abrirá el cliente Swing conectado al servidor local.

### Jugar entre dos personas

Para probar ambas ventanas en un mismo equipo, duplica la configuración de `FrontendMain` en **Run → Edit Configurations**. En **VM options** usa `-Dchess.profile=blancas` en una configuración y `-Dchess.profile=negras` en la otra. Así cada cliente tendrá un identificador de jugador distinto.

1. Escribe tu nombre en la primera ventana y pulsa **Crear sala**. Jugarás con blancas.
2. Copia el código de seis caracteres que genera el servidor. En la segunda ventana, escribe otro nombre, pega el código en **Código para unirse** y pulsa **Unirse**. Ese jugador llevará las negras.
3. El tablero se habilita cuando están los dos jugadores. Selecciona una pieza y su destino. Ambos clientes muestran el turno y el historial algebraico.

### Jugar contra Stockfish

Instala el ejecutable compatible con tu sistema en el equipo que ejecuta el backend y ajusta la ruta indicada en [Configuración](#configuración). En el cliente, elige el color de tus piezas y la dificultad y pulsa **Crear partida con bot**.

## Arquitectura de sistemas

```mermaid
flowchart LR
    Cliente["Cliente Swing"] <-->|"HTTP y JSON · puerto 8080"| Servidor["Servidor Javalin"]
    Servidor <-->|"Guarda y recupera salas"| Datos["Archivos JSON en data/rooms"]
    Servidor <-->|"Protocolo UCI · modo bot"| Motor["Stockfish opcional"]
```

El frontend envía las acciones del jugador y consulta el estado de la sala cada segundo mientras está abierta. El backend coordina los turnos, valida las jugadas con el núcleo y guarda los cambios mediante el puerto `RoomRepository`.

## Núcleo de ajedrez

| Paquete | Clases y responsabilidades |
| --- | --- |
| [`core.model`](src/main/java/software/ulpgc/chess/core/model) | `Board` representa las piezas sobre el tablero. `Square`, `Piece`, `Color` y `Move` representan los datos de las jugadas. `GameStatus` y `GameEndReason` distinguen el estado y la causa del final. |
| [`core.domain`](src/main/java/software/ulpgc/chess/core/domain) | `Game` controla el turno, el historial y el resultado. `ChessRules` coordina `MovementRules`, `KingSafety`, `SpecialMoveRules` y `MaterialRules`. `BoardUpdater` aplica una jugada al tablero y `AlgebraicNotation` genera el historial visible. |

El núcleo comprueba turnos, movimientos, capturas y seguridad del rey. Admite enroque, captura al paso y promoción. La partida puede terminar por jaque mate, ahogado, falta de material, rendición o tablas por acuerdo.

## Arquitectura hexagonal del backend

| Componente | Implementación en el proyecto |
| --- | --- |
| [Entrada HTTP](src/main/java/software/ulpgc/chess/backend/infrastructure/adapters/http) | Los handlers de Javalin leen la petición y llaman a puertos de entrada como `CreateRoomUseCase` y `MakeMoveUseCase`. |
| [Casos de uso](src/main/java/software/ulpgc/chess/backend/architecture/usecases) | Los servicios coordinan la creación de salas, las jugadas, el cierre y los turnos del bot. `Room` y `User` modelan la sala y los jugadores. |
| [Puertos de salida](src/main/java/software/ulpgc/chess/backend/architecture/ports/out) | `RoomRepository` define cómo guardar y recuperar salas. `ChessEngine` permite pedir una jugada a un motor. |
| Adaptadores de salida | [`FileRoomRepository`](src/main/java/software/ulpgc/chess/backend/infrastructure/adapters/persistence/FileRoomRepository.java) guarda el estado y [`StockfishEngine`](src/main/java/software/ulpgc/chess/backend/infrastructure/adapters/engine/StockfishEngine.java) se comunica con el bot mediante UCI. |

`BackendMain` conecta las implementaciones. Ante una jugada, `MakeMoveService` carga la sala, `Room` verifica quién puede jugar y delega en `Game`. El servicio guarda la sala cuando la jugada se ha aplicado.

## Arquitectura hexagonal del frontend

| Componente | Implementación en el proyecto |
| --- | --- |
| [Interfaz Swing](src/main/java/software/ulpgc/chess/frontend/infrastructure/adapters/swing) | `SwingWorkspace` reúne el tablero y los controles. `RoomEntryController` y `GameController` convierten las acciones de la ventana en llamadas a `LobbyUseCase` y `GameUseCase`. |
| [Casos de uso](src/main/java/software/ulpgc/chess/frontend/architecture/usecases) | `LobbyService` gestiona la creación y la entrada a salas. `GameService` consulta y modifica la partida a través del puerto `ChessBackend`. |
| [Adaptador HTTP](src/main/java/software/ulpgc/chess/frontend/infrastructure/adapters/http) | `HttpChessBackend` implementa `ChessBackend` y traduce las operaciones a peticiones HTTP con JSON. |

`FrontendMain` conecta la interfaz, los casos de uso y el cliente HTTP. El tablero y el historial se actualizan con el `RoomState` construido a partir de la respuesta del servidor.

## Modelo de datos y persistencia

| Entidad | Datos principales |
| --- | --- |
| `User` | Identificador y nombre del jugador. El frontend usa `Player` para representarlo. |
| `Room` | Código de sala, jugador de blancas, jugador de negras y su `Game`. Las salas con bot guardan también el color del bot y la dificultad. |
| `Game` | Tablero, turno, lista ordenada de movimientos, estado, motivo de finalización y oferta de tablas pendiente. |
| `Move` | Casilla de origen, casilla de destino y pieza elegida en una promoción, si corresponde. |

`FileRoomRepository` guarda un `RoomSnapshot` por sala en `data/rooms/`. Primero escribe un archivo temporal y después sustituye el definitivo. Al volver a consultar el código, `Game.restore` reproduce las jugadas guardadas para reconstruir el tablero y el turno.

## Contrato HTTP

Las peticiones con cuerpo usan `Content-Type: application/json`. `Usuario` representa un objeto como `{"id":"jugadora-1","name":"Ana"}`. El archivo [room.http](room.http) incluye ejemplos ejecutables desde el cliente HTTP de IntelliJ.

| Ruta | Cuerpo | Respuesta de éxito |
| --- | --- | --- |
| `POST /rooms` | `Usuario` | `201` con `code` y cabecera `Location` |
| `POST /rooms/{code}/join` | `Usuario` | `204` |
| `GET /rooms/{code}` | — | `200` con el estado y el historial de la sala |
| `POST /rooms/{code}/moves` | `user` y `move` | `204` |
| `POST /rooms/{code}/resign` | `Usuario` | `204` |
| `POST /rooms/{code}/draw/offer` | `Usuario` | `204` |
| `POST /rooms/{code}/draw/accept` | `Usuario` | `204` |
| `POST /rooms/{code}/draw/reject` | `Usuario` | `204` |
| `POST /rooms/bot` | `user`, `playerColor` (`White` o `Black`) y `difficulty` (`Easy`, `Medium` o `Hard`) | `201` con `code` y cabecera `Location` |
| `POST /rooms/{code}/bot-turn` | — | `204` tras esperar o reintentar un turno pendiente del bot |

Ejemplo de una jugada enviada a `POST /rooms/{code}/moves`.

```json
{
  "user": { "id": "jugadora-1", "name": "Ana" },
  "move": { "from": "e2", "to": "e4", "promotion": null }
}
```

En una promoción, `promotion` identifica la pieza, por ejemplo `WhiteKnight`. La consulta de sala devuelve `whiteName`, `blackName`, `turn`, `pieces`, `moves`, `notation`, `ready`, `status`, `endReason`, `drawOfferedBy` y `botDifficulty`, junto al `code`.

El servidor responde `400` ante una jugada ilegal o datos inválidos, `404` ante una sala inexistente y `409` si el estado de la sala impide la acción, por ejemplo si ya está ocupada. Si el servidor deja de responder, el cliente muestra un aviso y vuelve a consultar el estado.

## Aportaciones

- **Rival opcional de Stockfish.** Se puede jugar sin esperar a otro usuario y elegir el color y la dificultad (**Fácil**, **Media** o **Difícil**). Las jugadas del motor pasan por las mismas reglas y quedan registradas en el historial.
- **Promoción sobre el tablero.** Al llevar un peón a la última fila, un menú junto a la casilla de destino permite elegir dama, caballo, torre o alfil, o cancelar la selección.
- **Diálogo de tablas.** El jugador que recibe la oferta puede aceptarla o rechazarla desde una ventana emergente.

## Capturas

### Tablero inicial en tema claro

![Tablero Swing con la posición inicial y el tema claro](images/imagen2.png)

### Sala creada y código para invitar al rival

![Sala creada en el tema oscuro, con el código visible y a la espera del segundo jugador](images/imagen1.png)

### Partida registrada y menú de promoción

![Partida contra el bot con historial algebraico y menú de promoción abierto](images/imagen3.png)

## Verificación

| Comprobación | Procedimiento y resultado |
| --- | --- |
| Compilación y partida entre dos clientes | `mvn clean package` completó la compilación. Se abrió una sala desde Swing, se incorporó el segundo cliente y ambos mostraron `e4` y `e5`. |
| Reglas del núcleo | Se comprobaron el bloqueo de una pieza clavada, el enroque, la captura al paso, el jaque mate, el ahogado y los casos de falta de material. |
| Historial y persistencia | Se registraron `e4`, `e5` y `Nf3` mediante HTTP. Después de reiniciar `BackendMain` con el mismo directorio de trabajo, `GET /rooms/{code}` recuperó los mismos jugadores, el tablero, el turno y las jugadas. |
| Errores | Una sala inexistente devolvió `404`. Crear una sala sin nombre o jugar `e2` a `e5` desde la posición inicial devolvió `400`. El movimiento inválido dejó la partida intacta. |
| Promoción y tablas | Se abrió el menú en Swing con blancas y negras. Se comprobaron la cancelación y las promociones a caballo y a dama en el historial. Con dos clientes, el rival recibió el diálogo de tablas y ambos vieron el resultado tras aceptar. |
| Doble de prueba | [`RoomCodeCheck`](src/test/java/RoomCodeCheck.java) ejecuta los servicios con un `ChessEngine` que devuelve una jugada fija y un `RoomRepository` que fuerza una colisión. Así se comprueba la generación de otro código sin cambiar los servicios. |

Las clases con `main` de `src/test/java` se ejecutan desde IntelliJ. `RoomCodeCheck` superó 99 comprobaciones. [`FrontendHttpCheck`](src/test/java/FrontendHttpCheck.java) superó 26 comprobaciones con el backend activo y Stockfish disponible. [`StockfishCheck`](src/test/java/StockfishCheck.java) comprueba el adaptador del motor y recibe la ruta del ejecutable como argumento.

Para repetir la comprobación de persistencia, ejecuta en `room.http` las peticiones de crear sala, unirse, jugar `e2-e4` y `e7-e5` y consultar la sala. Conserva el código, reinicia `BackendMain` y vuelve a ejecutar la consulta. El turno y el historial deben coincidir con la consulta anterior.

## Configuración

Las propiedades `-D` se escriben en **VM options** de la configuración de ejecución correspondiente.

| Opción | Aplicación | Valor predeterminado | Uso |
| --- | --- | --- | --- |
| Puerto HTTP | `BackendMain` | `8080` | Está fijado en el punto de entrada del servidor. |
| Directorio de datos | `BackendMain` | `data/rooms/` | Se crea en el directorio de trabajo. Contiene las partidas que se recuperan por código. |
| `-Dchess.server` | `FrontendMain` | `http://127.0.0.1:8080` | Cambia la dirección del servidor, por ejemplo `-Dchess.server=http://192.168.1.50:8080`. |
| `-Dchess.profile` | `FrontendMain` | `default` | Selecciona el perfil local en el que se conserva el identificador de jugador. |
| `-Dstockfish.path` | `BackendMain` | `tools/stockfish/stockfish.exe` | Indica la ruta del ejecutable. En Linux o macOS, por ejemplo, puede usarse `-Dstockfish.path=/ruta/a/stockfish`. |

## Límites conocidos

- Las tablas por repetición y la regla de los 50 movimientos quedan fuera del alcance.
- El almacenamiento local está pensado para un único proceso backend por directorio de datos.
- La sincronización se hace mediante consultas HTTP periódicas. Una jugada del rival aparece en el siguiente refresco.

## Organización del repositorio

| Ruta | Contenido |
| --- | --- |
| [`src/main/java/software/ulpgc/chess`](src/main/java/software/ulpgc/chess) | Núcleo compartido, servidor y cliente de escritorio. |
| [`src/main/resources`](src/main/resources) | Imágenes de las piezas que usa Swing. |
| [`src/test/java`](src/test/java) | Comprobaciones ejecutables con `main`. |
| [`images`](images) | Capturas de sala, tablero y partida. |
