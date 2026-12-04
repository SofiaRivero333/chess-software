package software.ulpgc.chess.frontend.architecture.usecases;

import software.ulpgc.chess.core.model.Color;
import software.ulpgc.chess.core.model.BotDifficulty;
import software.ulpgc.chess.frontend.architecture.model.Player;
import software.ulpgc.chess.frontend.architecture.model.RoomState;
import software.ulpgc.chess.frontend.architecture.ports.in.LobbyUseCase;
import software.ulpgc.chess.frontend.architecture.ports.out.ChessBackend;

import java.util.concurrent.CompletableFuture;

public final class LobbyService implements LobbyUseCase {

    private final ChessBackend backend;

    public LobbyService(ChessBackend backend) {
        this.backend = backend;
    }

    @Override
    public CompletableFuture<String> createRoom(Player player) {
        return backend.createRoom(player(player));
    }

    @Override
    public CompletableFuture<String> joinRoom(String code, Player player) {
        String roomCode = code(code);
        return backend.joinRoom(roomCode, player(player)).thenApply(result -> roomCode);
    }

    @Override
    public CompletableFuture<String> createBotRoom(Player player, Color playerColor, BotDifficulty difficulty) {
        if (playerColor == null) throw new IllegalArgumentException("Elige el color de tus piezas");
        if (difficulty == null) throw new IllegalArgumentException("Elige la dificultad del bot");
        return backend.createBotRoom(player(player), playerColor, difficulty);
    }

    @Override
    public CompletableFuture<RoomState> getRoom(String code) {
        return backend.getRoom(code(code));
    }

    private Player player(Player player) {
        if (player == null || player.name() == null || player.name().isBlank()) {
            throw new IllegalArgumentException("Introduce tu nombre");
        }
        if (player.id() == null || player.id().isBlank()) {
            throw new IllegalArgumentException("No se pudo identificar al jugador. Reinicia la aplicación.");
        }
        return new Player(player.id(), player.name().strip());
    }

    private String code(String code) {
        if (code == null || code.isBlank()) throw new IllegalArgumentException("Introduce el código de la sala");
        return code.strip();
    }
}