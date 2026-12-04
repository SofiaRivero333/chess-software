package software.ulpgc.chess.backend.architecture.usecases;

import software.ulpgc.chess.backend.architecture.model.Room;
import software.ulpgc.chess.backend.architecture.ports.in.PlayBotTurnUseCase;
import software.ulpgc.chess.backend.architecture.ports.out.ChessEngine;
import software.ulpgc.chess.backend.architecture.ports.out.RoomRepository;
import software.ulpgc.chess.core.model.Move;
import software.ulpgc.chess.core.model.BotDifficulty;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public final class BotTurnService implements PlayBotTurnUseCase {

    private static final System.Logger LOGGER = System.getLogger(BotTurnService.class.getName());
    private final RoomRepository repository;
    private final ChessEngine engine;
    private final ConcurrentMap<String, CompletableFuture<Void>> pending = new ConcurrentHashMap<>();

    public BotTurnService(RoomRepository repository, ChessEngine engine) {
        this.repository = repository;
        this.engine = engine;
    }

    public void startIfNeeded(String roomCode) {
        playIfNeeded(roomCode).whenComplete((unused, error) -> {
            if (error != null) LOGGER.log(System.Logger.Level.ERROR,
                    "No se pudo completar el turno del bot en la sala " + roomCode, error);
        });
    }

    @Override
    public CompletableFuture<Void> playIfNeeded(String roomCode) {
        CompletableFuture<Void> result = new CompletableFuture<>();
        CompletableFuture<Void> current = pending.putIfAbsent(roomCode, result);
        if (current != null) return current.copy();

        CompletableFuture<Void> task;
        try {
            task = requestMove(roomCode);
        } catch (RuntimeException exception) {
            task = CompletableFuture.failedFuture(exception);
        }

        task.whenComplete((unused, error) -> {
            pending.remove(roomCode, result);
            if (error == null) result.complete(null);
            else result.completeExceptionally(error);
        });
        return result.copy();
    }

    private CompletableFuture<Void> requestMove(String roomCode) {
        List<Move> history;
        BotDifficulty difficulty;
        synchronized (repository) {
            Room room = repository.findByCode(roomCode).orElseThrow();
            if (!isBotTurn(room)) return CompletableFuture.completedFuture(null);
            history = room.moves();
            difficulty = room.botDifficulty();
        }

        return engine.chooseMove(history, difficulty)
                .thenAccept(move -> applyIfCurrent(roomCode, history, move));
    }

    private void applyIfCurrent(String roomCode, List<Move> history, Move move) {
        synchronized (repository) {
            Room room = repository.findByCode(roomCode).orElseThrow();
            if (!isBotTurn(room) || !room.moves().equals(history)) return;

            room.moveBot(move);
            repository.save(room);
        }
    }

    private boolean isBotTurn(Room room) {
        return room.botColor() != null
                && room.turn() == room.botColor()
                && !room.isFinished();
    }
}