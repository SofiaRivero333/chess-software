import software.ulpgc.chess.backend.architecture.model.Room;
import software.ulpgc.chess.backend.architecture.model.User;
import software.ulpgc.chess.backend.architecture.ports.out.RoomRepository;
import software.ulpgc.chess.backend.architecture.usecases.BotTurnService;
import software.ulpgc.chess.backend.architecture.usecases.CreateBotRoomService;
import software.ulpgc.chess.backend.architecture.usecases.CreateRoomService;
import software.ulpgc.chess.backend.architecture.usecases.JoinRoomService;
import software.ulpgc.chess.backend.infrastructure.adapters.persistence.FileRoomRepository;
import software.ulpgc.chess.core.model.BotDifficulty;
import software.ulpgc.chess.core.model.Color;
import software.ulpgc.chess.core.model.Move;
import software.ulpgc.chess.core.model.Square;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public final class RoomCodeCheck {

    private static final User FIRST = new User("code-check-first", "Primer jugador");
    private static final User SECOND = new User("code-check-second", "Segundo jugador");
    private static int checks;

    public static void main(String[] args) throws Exception {
        Path directory = Files.createTempDirectory("chess-short-codes-");
        try {
            RoomRepository repository = new FileRoomRepository(directory);
            CreateRoomService humanRooms = new CreateRoomService(repository);
            CreateBotRoomService botRooms = botRooms(repository);
            HashSet<String> codes = new HashSet<>();
            String human = humanRooms.createRoom(FIRST);
            check(shortCode(human) && codes.add(human), "Código humano de seis caracteres");
            new JoinRoomService(repository).joinRoom(human, SECOND);
            check(new FileRoomRepository(directory).findByCode(human).orElseThrow().isReady(),
                    "Unión y recuperación mediante código corto");

            for (BotDifficulty difficulty : BotDifficulty.values()) {
                for (Color color : Color.values()) {
                    String code = botRooms.createBotRoom(FIRST, color, difficulty);
                    check(shortCode(code) && codes.add(code), "Código corto distinto para cada sala con bot");
                    Room loaded = new FileRoomRepository(directory).findByCode(code).orElseThrow();
                    check(loaded.botDifficulty() == difficulty && loaded.botColor() == color.opposite(),
                            "El código conserva dificultad y color");
                }
            }

            try (var executor = Executors.newFixedThreadPool(8)) {
                var jobs = new ArrayList<java.util.concurrent.Future<String>>();
                for (int i = 0; i < 40; i++) {
                    boolean bot = i % 2 == 0;
                    jobs.add(executor.submit(() -> bot
                            ? botRooms.createBotRoom(FIRST, Color.White, BotDifficulty.Medium)
                            : humanRooms.createRoom(FIRST)));
                }
                for (var job : jobs) {
                    String code = job.get(10, TimeUnit.SECONDS);
                    check(shortCode(code) && codes.add(code), "Creación simultánea sin códigos duplicados");
                    check(new FileRoomRepository(directory).findByCode(code).isPresent(), "Cada sala simultánea queda guardada");
                }
            }

            String previous = UUID.randomUUID().toString();
            repository.save(Room.create(previous, FIRST));
            new JoinRoomService(repository).joinRoom(previous, SECOND);
            check(new FileRoomRepository(directory).findByCode(previous).orElseThrow().isReady(),
                    "Las salas antiguas con UUID siguen funcionando");

            for (boolean bot : new boolean[]{false, true}) {
                CollisionRepository collisions = new CollisionRepository();
                String code = bot ? botRooms(collisions).createBotRoom(FIRST, Color.White, BotDifficulty.Easy)
                        : new CreateRoomService(collisions).createRoom(FIRST);
                check(!code.equals(collisions.conflict) && collisions.lookups >= 2, "Se regenera un código que ya existe");
                check(collisions.rooms.size() == 2 && collisions.rooms.get(collisions.conflict).white().equals(SECOND),
                        "La sala existente no se sobrescribe");
            }
            System.out.println("Comprobaciones de códigos cortos superadas: " + checks);
        } finally {
            try (var files = Files.walk(directory)) {
                for (Path file : files.sorted(Comparator.reverseOrder()).toList()) Files.delete(file);
            }
        }
    }

    private static CreateBotRoomService botRooms(RoomRepository repository) {
        BotTurnService turns = new BotTurnService(repository, (history, difficulty) ->
                CompletableFuture.completedFuture(new Move(Square.at("e2"), Square.at("e4"))));
        return new CreateBotRoomService(repository, turns);
    }

    private static boolean shortCode(String code) {
        return code.matches("[A-HJ-NP-Z2-9]{6}");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
        checks++;
    }

    private static final class CollisionRepository implements RoomRepository {
        private final Map<String, Room> rooms = new HashMap<>();
        private String conflict;
        private int lookups;

        @Override
        public Optional<Room> findByCode(String code) {
            if (!Thread.holdsLock(this)) throw new AssertionError("La reserva debe protegerse con el mismo repositorio");
            lookups++;
            if (conflict == null) {
                conflict = code;
                rooms.put(code, Room.create(code, SECOND));
            }
            return Optional.ofNullable(rooms.get(code));
        }

        @Override
        public void save(Room room) {
            if (!Thread.holdsLock(this)) throw new AssertionError("El guardado debe formar parte de la reserva");
            if (rooms.putIfAbsent(room.code(), room) != null) throw new AssertionError("Se sobrescribió otra sala");
        }
    }
}