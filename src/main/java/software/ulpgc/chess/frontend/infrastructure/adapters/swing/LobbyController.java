package software.ulpgc.chess.frontend.infrastructure.adapters.swing;

import software.ulpgc.chess.frontend.architecture.model.Player;
import software.ulpgc.chess.frontend.architecture.ports.in.LobbyUseCase;
import software.ulpgc.chess.frontend.architecture.ports.out.BackendException;

import javax.swing.SwingUtilities;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.prefs.Preferences;

public final class LobbyController implements AutoCloseable {

    private final LobbyUseCase useCase;
    private final SwingLobby view;
    private final String playerId;
    private final Preferences preferences;
    private String roomCode;
    private boolean busy;
    private boolean closed;

    public LobbyController(LobbyUseCase useCase, SwingLobby view, String playerId, Preferences preferences) {
        this.useCase = useCase;
        this.view = view;
        this.playerId = playerId;
        this.preferences = preferences;
    }

    public void start() {
        view.bind(
                () -> enter(() -> useCase.createRoom(player())),
                () -> enter(() -> useCase.joinRoom(view.roomCode(), player())),
                () -> enter(() -> useCase.createBotRoom(player(), view.playerColor(), view.botDifficulty())),
                this::refresh,
                theme -> preferences.putBoolean("darkTheme", theme == LobbyTheme.Dark)
        );
    }

    private Player player() {
        return new Player(playerId, view.playerName());
    }

    private void enter(Supplier<CompletableFuture<String>> action) {
        if (busy || closed) return;
        busy(true);
        view.message("Conectando con la sala…");
        run(action, code -> {
            roomCode = code;
            view.roomCode(code);
            preferences.put("playerName", view.playerName().strip());
            loadRoom();
        });
    }

    private void refresh() {
        if (busy || closed || roomCode == null) return;
        busy(true);
        view.message("Consultando la sala…");
        loadRoom();
    }

    private void loadRoom() {
        run(() -> useCase.getRoom(roomCode), room -> {
            view.room(room);
            busy(false);
        });
    }

    private <T> void run(Supplier<CompletableFuture<T>> action, Consumer<T> success) {
        try {
            action.get().whenComplete((result, error) -> SwingUtilities.invokeLater(() -> {
                if (closed) return;
                if (error == null) success.accept(result);
                else failed(error);
            }));
        } catch (RuntimeException error) {
            failed(error);
        }
    }

    private void failed(Throwable error) {
        while (error instanceof CompletionException && error.getCause() != null) error = error.getCause();
        String message = error instanceof BackendException || error instanceof IllegalArgumentException
                ? error.getMessage() : "No se pudo completar la acción. Vuelve a consultar la sala.";
        view.message(message);
        busy(false);
    }

    private void busy(boolean value) {
        busy = value;
        view.busy(value);
    }

    @Override
    public void close() {
        closed = true;
    }
}